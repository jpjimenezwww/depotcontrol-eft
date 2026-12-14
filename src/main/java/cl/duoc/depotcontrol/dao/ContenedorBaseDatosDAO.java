package cl.duoc.depotcontrol.dao;

import cl.duoc.depotcontrol.conexion.ConexionBD;
import cl.duoc.depotcontrol.model.Contenedor;
import cl.duoc.depotcontrol.model.ContenedorDry;
import cl.duoc.depotcontrol.model.ContenedorReefer;
import cl.duoc.depotcontrol.model.Propietario;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación de {@link ContenedorDAO} que trabaja con la base de datos depotcontrol.
 * <p>
 * Los datos comunes van en la tabla contenedor y la temperatura de los reefer en
 * contenedor_reefer. Cada contenedor referencia a su propietario (naviera o
 * cliente). Insertar y actualizar un reefer tocan dos tablas, por eso se usa
 * una transacción // se guardan las dos filas o ninguna!!
 */
public class ContenedorBaseDatosDAO implements ContenedorDAO {

    // Valores de la columna contenedor.tipo (sql/depotcontrol.sql)
    private static final String TIPO_DRY = "DRY";
    private static final String TIPO_REEFER = "REEFER";

    /** Código de error de MySQL para un valor UNIQUE repetido. */
    private static final int ERROR_DUPLICADO = 1062;

    private static final String SQL_OBTENER_TODOS = """
            SELECT c.id_contenedor, c.tipo AS tipo_contenedor, c.codigo, c.tamano_pies, c.fecha_ingreso,
                   p.id_propietario, p.tipo, p.nombre, cl.rut, cl.telefono,
                   r.temperatura
            FROM contenedor c
            JOIN propietario p ON p.id_propietario = c.id_propietario
            LEFT JOIN cliente cl ON cl.id_propietario = p.id_propietario
            LEFT JOIN contenedor_reefer r ON r.id_contenedor = c.id_contenedor
            ORDER BY c.codigo
            """;

    private static final String SQL_INSERTAR_CONTENEDOR = """
            INSERT INTO contenedor (tipo, id_propietario, codigo, tamano_pies, fecha_ingreso)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String SQL_INSERTAR_REEFER = """
            INSERT INTO contenedor_reefer (id_contenedor, temperatura)
            VALUES (?, ?)
            """;

    private static final String SQL_ACTUALIZAR_CONTENEDOR = """
            UPDATE contenedor
            SET id_propietario = ?, codigo = ?, tamano_pies = ?, fecha_ingreso = ?
            WHERE id_contenedor = ? AND tipo = ?
            """;

    private static final String SQL_ACTUALIZAR_REEFER = """
            UPDATE contenedor_reefer
            SET temperatura = ?
            WHERE id_contenedor = ?
            """;

    // La fila de contenedor_reefer se borra sola por el ON DELETE CASCADE
    private static final String SQL_ELIMINAR = """
            DELETE FROM contenedor
            WHERE id_contenedor = ?
            """;

    @Override
    public List<Contenedor> obtenerTodos() {
        List<Contenedor> contenedores = new ArrayList<>();
        // Si dos contenedores son del mismo propietario, comparten el mismo objeto Propietario
        Map<Integer, Propietario> propietariosLeidos = new HashMap<>();
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_OBTENER_TODOS);
                 ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    contenedores.add(crearContenedor(resultado, propietariosLeidos));
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener los contenedores desde la base de datos.", e);
        } finally {
            ConexionBD.cerrarConexion(conexion);
        }
        return contenedores;
    }

    @Override
    public void insertar(Contenedor contenedor) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);
            int idGenerado = insertarDatosComunes(conexion, contenedor);
            if (contenedor instanceof ContenedorReefer reefer) {
                insertarTemperatura(conexion, reefer, idGenerado);
            }
            conexion.commit();
            contenedor.setId(idGenerado);
        } catch (SQLIntegrityConstraintViolationException e) {
            deshacerCambios(conexion);
            throw traducirViolacion(e, contenedor, "registrar");
        } catch (SQLException e) {
            deshacerCambios(conexion);
            throw new PersistenciaException("No fue posible registrar el contenedor en la base de datos.", e);
        } catch (PersistenciaException e) {
            deshacerCambios(conexion);
            throw e;
        } finally {
            ConexionBD.cerrarConexion(conexion);
        }
    }

    @Override
    public void actualizar(Contenedor contenedor) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);
            int filasComunes = actualizarDatosComunes(conexion, contenedor);
            int filasReefer = 1;
            if (contenedor instanceof ContenedorReefer reefer) {
                filasReefer = actualizarTemperatura(conexion, reefer);
            }
            // Si alguna tabla no encontró la fila, el contenedor no existe // EN ESTE CASO no se guarda nada
            if (filasComunes != 1 || filasReefer != 1) {
                throw new PersistenciaException("No existe en la base de datos un contenedor " + contenedor.getTipo()
                        + " con código " + contenedor.getCodigo() + ".");
            }
            conexion.commit();
        } catch (SQLIntegrityConstraintViolationException e) {
            deshacerCambios(conexion);
            throw traducirViolacion(e, contenedor, "actualizar");
        } catch (SQLException e) {
            deshacerCambios(conexion);
            throw new PersistenciaException("No fue posible actualizar el contenedor en la base de datos.", e);
        } catch (PersistenciaException e) {
            deshacerCambios(conexion);
            throw e;
        } finally {
            ConexionBD.cerrarConexion(conexion);
        }
    }

    @Override
    public void eliminar(int id) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
                sentencia.setInt(1, id);
                int filasEliminadas = sentencia.executeUpdate();
                if (filasEliminadas != 1) {
                    throw new PersistenciaException("El contenedor ya no existe en la base de datos.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la salida del contenedor en la base de datos.", e);
        } finally {
            ConexionBD.cerrarConexion(conexion);
        }
    }


    // Metodos auxiliares


    /** Convierte la fila actual en un ContenedorDry o un ContenedorReefer, con su propietario. */
    private Contenedor crearContenedor(ResultSet fila, Map<Integer, Propietario> propietariosLeidos) throws SQLException {
        Propietario propietario = obtenerPropietario(fila, propietariosLeidos);
        String tipo = fila.getString("tipo_contenedor");
        String codigo = fila.getString("codigo");
        int tamanoPies = fila.getInt("tamano_pies");
        // DATE de MySQL → LocalDate de Java
        LocalDate fechaIngreso = fila.getDate("fecha_ingreso").toLocalDate();

        Contenedor contenedor;
        if (TIPO_DRY.equals(tipo)) {
            contenedor = new ContenedorDry(codigo, tamanoPies, fechaIngreso, propietario);
        } else if (TIPO_REEFER.equals(tipo)) {
            contenedor = new ContenedorReefer(codigo, tamanoPies, fechaIngreso, propietario, fila.getDouble("temperatura"));
        } else {
            throw new SQLException("Tipo de contenedor desconocido: " + tipo);
        }
        contenedor.setId(fila.getInt("id_contenedor"));
        return contenedor;
    }

    /** Reutiliza el propietario si ya se leyó en una fila anterior, si no, lo crea. */
    private Propietario obtenerPropietario(ResultSet fila, Map<Integer, Propietario> propietariosLeidos) throws SQLException {
        int idPropietario = fila.getInt("id_propietario");
        Propietario propietario = propietariosLeidos.get(idPropietario);
        if (propietario == null) {
            propietario = PropietarioBaseDatosDAO.crearPropietario(fila);
            propietariosLeidos.put(idPropietario, propietario);
        }
        return propietario;
    }

    /** Guarda la fila en contenedor y devuelve el id que generó la base. */
    private int insertarDatosComunes(Connection conexion, Contenedor contenedor) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_CONTENEDOR,
                Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, obtenerTipo(contenedor));
            sentencia.setInt(2, contenedor.getPropietario().getId());
            sentencia.setString(3, contenedor.getCodigo());
            sentencia.setInt(4, contenedor.getTamanoPies());
            sentencia.setDate(5, Date.valueOf(contenedor.getFechaIngreso()));
            verificarUnaFila(sentencia.executeUpdate(), "contenedor");
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new SQLException("La base de datos no generó el id del contenedor.");
    }

    private void insertarTemperatura(Connection conexion, ContenedorReefer reefer, int idContenedor) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_REEFER)) {
            sentencia.setInt(1, idContenedor);
            sentencia.setDouble(2, reefer.getTemperatura());
            verificarUnaFila(sentencia.executeUpdate(), "contenedor_reefer");
        }
    }

    private int actualizarDatosComunes(Connection conexion, Contenedor contenedor) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_CONTENEDOR)) {
            sentencia.setInt(1, contenedor.getPropietario().getId());
            sentencia.setString(2, contenedor.getCodigo());
            sentencia.setInt(3, contenedor.getTamanoPies());
            sentencia.setDate(4, Date.valueOf(contenedor.getFechaIngreso()));
            sentencia.setInt(5, contenedor.getId());
            sentencia.setString(6, obtenerTipo(contenedor));
            return sentencia.executeUpdate();
        }
    }

    private int actualizarTemperatura(Connection conexion, ContenedorReefer reefer) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_REEFER)) {
            sentencia.setDouble(1, reefer.getTemperatura());
            sentencia.setInt(2, reefer.getId());
            return sentencia.executeUpdate();
        }
    }

    /** Una inserción correcta afecta exactamente una fila. */
    private void verificarUnaFila(int filasAfectadas, String tabla) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("Se esperaba insertar 1 fila en " + tabla + " y se insertaron " + filasAfectadas + ".");
        }
    }

    /** Convierte una violación de restricción de la base en un mensaje claro para el usuario. */
    private PersistenciaException traducirViolacion(SQLIntegrityConstraintViolationException e,
                                                    Contenedor contenedor, String operacion) {
        if (e.getErrorCode() == ERROR_DUPLICADO) {
            return new DatoDuplicadoException("Ya existe un contenedor con el código " + contenedor.getCodigo() + ".", e);
        }
        return new PersistenciaException("No fue posible " + operacion
                + " el contenedor: el propietario seleccionado no existe en la base de datos.", e);
    }

    private String obtenerTipo(Contenedor contenedor) {
        if (contenedor instanceof ContenedorReefer) {
            return TIPO_REEFER;
        }
        return TIPO_DRY;
    }

    /** Deshace lo hecho en la transacción actual. */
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
