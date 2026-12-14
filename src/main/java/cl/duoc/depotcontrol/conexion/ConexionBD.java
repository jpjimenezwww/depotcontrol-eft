package cl.duoc.depotcontrol.conexion;

import cl.duoc.depotcontrol.dao.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * unica clase que sabe como conectarse a la base de datos.
 * <p>
 * Los datos de conexión se leen del archivo db.properties (src/main/resources),
 * que NO!! se sube al repositorio porque contiene credenciales. En el repositorio
 * queda db.properties.example como plantilla (EN CASO QUE A FUTURO SE TENGAN QUE CAmbiar)..
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "/db.properties";
    private static final String OPCIONES_URL = "?serverTimezone=America/Santiago&allowPublicKeyRetrieval=true&useSSL=false";

    private static String url;
    private static String usuario;
    private static String contrasena;

    private ConexionBD() {
    }

    /**
     * Abre una conexión nueva. Quien la pide debe cerrarla con {@link #cerrarConexion(Connection)}.
     *
     * @throws PersistenciaException si falta la configuración o el servidor no responde
     */
    public static Connection obtenerConexion() {
        cargarConfiguracion();
        try {
            return DriverManager.getConnection(url, usuario, contrasena);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos. "
                    + "Revisa que MySQL esté iniciado en XAMPP y que exista la base depotcontrol.", e);
        }
    }

    /** Cierra la conexión si alcanzó a abrirse. */
    public static void cerrarConexion(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException e) {
            // si no se puede cerrar no hay nada más que hacer: la conexión se descarta
        }
    }

    /** Lee db.properties una sola vez y arma la URL de conexión. */
    private static void cargarConfiguracion() {
        if (url != null) {
            return;
        }
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada == null) {
                throw new PersistenciaException("No se encontró db.properties en src/main/resources. "
                        + "Copia db.properties.example con ese nombre y revisa tus datos de conexión.");
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new PersistenciaException("No fue posible leer el archivo db.properties.", e);
        }
        String servidor = leerPropiedad(propiedades, "db.servidor");
        String puerto = leerPropiedad(propiedades, "db.puerto");
        String baseDeDatos = leerPropiedad(propiedades, "db.nombre");
        usuario = leerPropiedad(propiedades, "db.usuario");
        contrasena = leerPropiedad(propiedades, "db.contrasena");
        url = "jdbc:mysql://" + servidor + ":" + puerto + "/" + baseDeDatos + OPCIONES_URL;
    }

    private static String leerPropiedad(Properties propiedades, String clave) {
        String valor = propiedades.getProperty(clave);
        if (valor == null) {
            throw new PersistenciaException("Falta la propiedad " + clave + " en db.properties.");
        }
        return valor.trim();
    }
}
