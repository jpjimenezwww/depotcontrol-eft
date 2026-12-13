package cl.duoc.depotcontrol.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Reporte del depósito calculado a partir de la colección de contenedores.
 */
public class ResumenDeposito {

    private final List<Contenedor> contenedores;

    public ResumenDeposito(List<Contenedor> contenedores) {
        this.contenedores = new ArrayList<>(contenedores);
    }

    /** Cantidad de contenedores de cada tipo, ordenada por nombre del tipo. */
    public Map<String, Integer> contarPorTipo() {
        Map<String, Integer> cantidades = new TreeMap<>();
        for (Contenedor contenedor : contenedores) {
            cantidades.merge(contenedor.getTipo(), 1, Integer::sum);
        }
        return cantidades;
    }

    /** Suma polimorfica: cada contenedor calcula su costo según su tipo real. */
    public double calcularTotalAlmacenaje() {
        double total = 0;
        for (Contenedor contenedor : contenedores) {
            total += contenedor.calcularCostoAlmacenaje();
        }
        return total;
    }

    /** Suma solo la energia de los contenedores que implementan Refrigerable. */
    public double calcularTotalEnergia() {
        double total = 0;
        for (Contenedor contenedor : contenedores) {
            if (contenedor instanceof Refrigerable refrigerable) {
                total += refrigerable.calcularCargoEnergia(contenedor.getDiasEnPatio());
            }
        }
        return total;
    }

    public int getCantidadContenedores() {
        return contenedores.size();
    }
}
