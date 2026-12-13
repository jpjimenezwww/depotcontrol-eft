package cl.duoc.depotcontrol.model;

import java.time.LocalDate;

/**
 * Contenedor seco (dry) para carga general.
 * <p>
 * Costo de almacenaje: días × tarifa diaria según el tamaño (20 o 40).
 */
public class ContenedorDry extends Contenedor {

    public ContenedorDry(String codigo, int tamanoPies, LocalDate fechaIngreso, Propietario propietario) {
        super(codigo, tamanoPies, fechaIngreso, propietario);
    }

    @Override
    public double calcularCostoAlmacenaje(int dias) {
        validarDias(dias);
        return dias * getTarifaDiaria();
    }

    @Override
    public String getTipo() {
        return "Dry";
    }

    @Override
    public String getDetalle() {
        return "Carga seca";
    }
}
