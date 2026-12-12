package cl.duoc.depotcontrol.model;

import java.util.List;

/**
 * Cliente particulaR dueño del contenedor (por ejemplo, una exportadora con
 * contenedores propios). Se registra con RUT, nombre y telefono.
 */
public class Cliente extends Propietario {

    private static final String FORMATO_RUT = "\\d{7,8}-[0-9K]";
    private static final List<String> PARTICULAS = List.of("de", "del", "la", "las", "los", "y");

    private String rut;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        super(formatearNombre(nombre));
        setRut(rut);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    /** Guarda el RUT siempre con el mismo formato: con puntos, guion y K mayuscula (12.345.678-5). */
    public void setRut(String rut) {
        if (!esRutValido(rut)) {
            throw new IllegalArgumentException("El RUT debe tener números, guion y dígito verificador: " + rut);
        }
        this.rut = formatearRut(rut);
    }

    public String getTelefono() {
        return telefono;
    }

    /** El telefono es opcional: si viene vacio se guarda como texto vacio. */
    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            this.telefono = "";
            return;
        }
        if (!esTelefonoValido(telefono)) {
            throw new IllegalArgumentException("El teléfono debe tener entre 8 y 12 dígitos.");
        }
        this.telefono = telefono.replace(" ", "");
    }

    @Override
    public String getTipo() {
        return "Cliente";
    }

    // ----------------------------------------------------------------------
    // Reglas de validación y formato (las usa también el formulario)
    // ----------------------------------------------------------------------

    /**
     * Regla general del RUT: números, guion y digito verificador al final.
     * Acepta 12345678-5 o 12.345.678-5. No se valida el digito verificador,
     * para poder probar con RUT de ejemplo.
     */
    public static boolean esRutValido(String rut) {
        return rut != null && limpiarRut(rut).matches(FORMATO_RUT);
    }

    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && telefono.replace(" ", "").matches("\\+?\\d{8,12}");
    }

    private static String limpiarRut(String rut) {
        return rut.replace(".", "").replace(" ", "").toUpperCase();
    }

    /** Agrega los puntos de miles recorriendo el número de derecha a izquierda: 12345678-5 → 12.345.678-5. */
    private static String formatearRut(String rut) {
        String limpio = limpiarRut(rut);
        int posicionGuion = limpio.indexOf('-');
        String numero = limpio.substring(0, posicionGuion);
        String digito = limpio.substring(posicionGuion + 1);
        StringBuilder conPuntos = new StringBuilder();
        int cifras = 0;
        for (int i = numero.length() - 1; i >= 0; i--) {
            if (cifras == 3) {
                conPuntos.insert(0, '.');
                cifras = 0;
            }
            conPuntos.insert(0, numero.charAt(i));
            cifras++;
        }
        return conPuntos + "-" + digito;
    }

    /**
     * Mayúscula inicial en cada palabra: "aQUILES bailO" → "Aquiles Bailo".
     */
    private static String formatearNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return nombre;
        }
        String[] palabras = nombre.trim().toLowerCase().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < palabras.length; i++) {
            String palabra = palabras[i];
            if (i > 0) {
                resultado.append(' ');
            }
            if (i > 0 && PARTICULAS.contains(palabra)) {
                resultado.append(palabra);
            } else {
                resultado.append(Character.toUpperCase(palabra.charAt(0))).append(palabra.substring(1));
            }
        }
        return resultado.toString();
    }

    /** Texto que muestra la lista de clientes en el formulario. */
    @Override
    public String toString() {
        return getNombre() + " (" + rut + ")";
    }
}
