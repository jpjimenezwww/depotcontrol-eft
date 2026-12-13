package cl.duoc.depotcontrol.model;

import java.util.Locale;

/**
 * Contrato de los contenedores que necesitan frío (CONTAINER REEFER).
 * <p>
 * ContenedorReefer tiene una temperatura programada y, mientras
 * esta en el patio, usa energía electrica que el depot cobra por día.
 */
public interface Refrigerable {

    /** Temperatura programada en grados Celsius. */
    double getTemperatura();

    /** Cargo por la energía que consume en esa cantidad de días. */
    double calcularCargoEnergia(int dias);

    /** metodo por defecto: lo hereda toda clase que implemente la interfaz. */
    default String describirTemperatura() {
        return String.format(Locale.forLanguageTag("es-CL"), "%.1f °C", getTemperatura());
    }
}
