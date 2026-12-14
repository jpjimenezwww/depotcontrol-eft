package cl.duoc.depotcontrol.dao;

import cl.duoc.depotcontrol.conexion.ConexionBD;
import cl.duoc.depotcontrol.model.Cliente;
import cl.duoc.depotcontrol.model.Naviera;
import cl.duoc.depotcontrol.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link PropietarioDAO} con MySQL.
 * <p>
 * Los datos comunes van en la tabla propietario y el RUT&telefono de los
 * clientes en la tabla cliente. OJO QUe registrar un cliente toca las dos tablas, por
 * eso usa una transacción.
 */
public class PropietarioBaseDatosDAO implements PropietarioDAO {

    // Valores de la columna propietario.tipo (sql/depotcontrol.sql)
    static final String TIPO_NAVIERA = "NAVIERA";
    static final String TIPO_CLIENTE = "CLIENTE";

    /** Codigo de error de MySQL para un valor UNIQUE repetido. */
    private static final int ERROR_DUPLICADO = 1062;

    private static final String SQL_OBTENER_TODOS = """
            SELECT p.id_propietario, p.tipo, p.nombre, c.rut, c.telefono
            FROM propietario p
            LEFT JOIN cliente c ON c.id_propietario = p.id_propietario
            ORDER BY p.tipo DESC, p.nombre
            """;

    private static final String SQL_INSERTAR_PROPIETARIO = """
            INSERT INTO propietario (tipo, nombre)
            VALUES (?, ?)
            """;

    private static final String SQL_INSERTAR_CLIENTE = """
            INSERT INTO cliente (id_propietario, rut, telefono)
            VALUES (?, ?, ?)
            """;

    @Override
    public List<Propietario> obtenerTodos() {
        List<Propietario> propietarios = new ArrayList<>();
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_OBTENER_TODOS);
                 ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    propietarios.add(crearPropietario(resultado));
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener los propietarios desde la base de datos.", e);
        } finally {
            ConexionBD.cerrarConexion(conexion);
        }
        return propietarios;
    }

    @Override
    public void insertarCliente(Cliente cliente) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);
            int idGenerado = insertarPropietario(conexion, cliente);
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_CLIENTE)) {
                sentencia.setInt(1, idGenerado);
                sentencia.setString(2, cliente.getRut());
                if (cliente.getTelefono().isEmpty()) {
                    sentencia.setNull(3, Types.VARCHAR);
                } else {
                    sentencia.setString(3, cliente.getTelefono());
                }
                if (sentencia.executeUpdate() != 1) {
                    throw new SQLException("La base de datos no confirmó la inserción del cliente.");
                }
            }
            conexion.commit();
            cliente.setId(idGenerado);
        } catch (SQLIntegrityConstraintViolationException e) {
            deshacerCambios(conexion);
            if (e.getErrorCode() == ERROR_DUPLICADO) {
                throw new DatoDuplicadoException("Ya existe un cliente con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("No fue posible registrar el cliente: datos rechazados por la base.", e);
        } catch (SQLException e) {
            deshacerCambios(conexion);
            throw new PersistenciaException("No fue posible registrar el cliente en la base de datos.", e);
        } catch (PersistenciaException e) {
            deshacerCambios(conexion);
            throw e;
        } finally {
            ConexionBD.cerrarConexion(conexion);
        }
    }

    /** Convierte la fila actual en una Naviera o un Cliente según la columna tipo. */
    static Propietario crearPropietario(ResultSet fila) throws SQLException {
        Propietario propietario;
        if (TIPO_CLIENTE.equals(fila.getString("tipo"))) {
            propietario = new Cliente(fila.getString("rut"), fila.getString("nombre"), fila.getString("telefono"));
        } else {
            propietario = new Naviera(fila.getString("nombre"));
        }
        propietario.setId(fila.getInt("id_propietario"));
        return propietario;
    }

    /** Guarda la fila en propietario y devuelve el id que generó la base. */
    private int insertarPropietario(Connection conexion, Cliente cliente) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_PROPIETARIO,
                Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, TIPO_CLIENTE);
            sentencia.setString(2, cliente.getNombre());
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("La base de datos no confirmó la inserción del propietario.");
            }
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new SQLException("La base de datos no generó el id del propietario.");
    }

    private void deshacerCambios(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.rollback();
        } catch (SQLException e) {
            // al cerrar la conexión igual se pierden los cambios sin commit
        }
    }
}
