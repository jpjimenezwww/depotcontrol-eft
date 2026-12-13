package cl.duoc.depotcontrol.model;

/**
 * Naviera dueña de contenedores (CMA CGM, COSCO, HAPAG-LLOYD, MAERSK, MSC, OOCL).
 * Las navieras vienen cargadas desde el script de la base de datos (serian las colaboradoras de la empresa, se añaden mas a partir de convenios previos.
 */
public class Naviera extends Propietario {

    public Naviera(String nombre) {
        super(nombre);
    }

    @Override
    public String getTipo() {
        return "Naviera";
    }

    /** Texto que muestra la lista de navieras en el formulario. */
    @Override
    public String toString() {
        return getNombre();
    }
}
