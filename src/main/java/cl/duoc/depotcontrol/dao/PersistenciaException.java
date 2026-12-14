package cl.duoc.depotcontrol.dao;

/**
 * Excepción propia: indica que una operación de almacenamiento no pudo completarse.
 * <p>
 * Los DAO la lanzan para que los controladores no dependan de cómo se guarda la
 * información (SQLException, IOException, etc.). Los controladores la capturan
 * y muestran el mensaje al usuario.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
