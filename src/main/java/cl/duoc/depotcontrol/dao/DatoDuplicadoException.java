package cl.duoc.depotcontrol.dao;

/**
 * Caso especifico de {@link PersistenciaException}: se intentó guardar un dato
 * que debe ser unico y ya existe (EJEMPLO un codigo de contenedor repetido).
 * <p>
 * Al ser una subclase, el formulario puede capturarla por separado y mostrar
 * un mensaje que indique exactamente qué corregir.
 */
public class DatoDuplicadoException extends PersistenciaException {

    public DatoDuplicadoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
