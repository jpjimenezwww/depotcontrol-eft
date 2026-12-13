package cl.duoc.depotcontrol.model;

/**
 * Dueño de un contenedor: puede ser una naviera o un cliente particular.
 * <p>
 * Es abstracta porque toodo propietario es siempre uno de los dos. Cada
 * contenedor guarda una referencia a su propietario (colaboración entre objetos).
 */
public abstract class Propietario {

    private static final int LARGO_MAXIMO_NOMBRE = 80;

    private int id;
    private final String nombre;

    protected Propietario(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del propietario no puede estar vacio.");
        }
        if (nombre.trim().length() > LARGO_MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre no puede superar " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    /** "Naviera" o "Cliente". */
    public abstract String getTipo();

    /** Texto para la tabla: nombre y tipo, por ejemplo "MSC (naviera)". */
    public String getDescripcion() {
        return nombre + " (" + getTipo().toLowerCase() + ")";
    }
}
