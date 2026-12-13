package cl.duoc.depotcontrol.model;

import java.time.LocalDate;

/**
 * Contenedor refrigerado (reefer/RF) para carga congelada o refrigerada.
 * <p>
 * Costo de almacenaje: dias × tarifa diaria segun el tamaño, más $12.000 por
 * día de energia electrica.
 */
public class ContenedorReefer extends Contenedor implements Refrigerable {

    private static final double CARGO_ENERGIA_DIARIO = 12000;
    private static final double TEMPERATURA_MINIMA = -30;
    private static final double TEMPERATURA_MAXIMA = 30;

    private double temperatura;

    public ContenedorReefer(String codigo, int tamanoPies, LocalDate fechaIngreso, Propietario propietario,
                            double temperatura) {
        super(codigo, tamanoPies, fechaIngreso, propietario);
        setTemperatura(temperatura);
    }

    @Override
    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        if (!esTemperaturaValida(temperatura)) {
            throw new IllegalArgumentException("La temperatura debe estar entre " + (int) TEMPERATURA_MINIMA
                    + " y " + (int) TEMPERATURA_MAXIMA + " °C.");
        }
        this.temperatura = temperatura;
    }

    public static boolean esTemperaturaValida(double temperatura) {
        return temperatura >= TEMPERATURA_MINIMA && temperatura <= TEMPERATURA_MAXIMA;
    }

    @Override
    public double calcularCargoEnergia(int dias) {
        validarDias(dias);
        return dias * CARGO_ENERGIA_DIARIO;
    }

    /** Redefinición: además del almacenaje, suma la energía. */
    @Override
    public double calcularCostoAlmacenaje(int dias) {
        validarDias(dias);
        return dias * getTarifaDiaria() + calcularCargoEnergia(dias);
    }

    @Override
    public String getTipo() {
        return "Reefer";
    }

    @Override
    public String getDetalle() {
        return "Temperatura " + describirTemperatura();
    }
}
