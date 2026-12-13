package cl.duoc.depotcontrol.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * clase creada para cualquier contenedor que esta en patio del depot..
 * <p>
 * Es abstracta porque no existe un contenedorgenerico, siempre
 * es dry o reefer. IMPORTANTE QUE define los datos comunes y obliga a cada subtipo a calcular su
 * propio costo de almacenaje (polimorfismo).
 * <p>
 * Los dias en el patio no se guardan! se calculan desde la fecha de ingreso
 * hasta hoy (el día de ingreso cuenta como día 1).
 * <p>
 * El identificador vale 0 mientras el contenedor no se ha guardado.
 */
public abstract class Contenedor {

    // Código del contenedor: 4 letras (dueño + categoria) y 7 numeros, por ejemplo MSCU1234567
    private static final String FORMATO_CODIGO = "[A-Z]{4}\\d{7}";
    private static final double TARIFA_DIARIA_20 = 5000;
    private static final double TARIFA_DIARIA_40 = 8000;
    private static final int DIAS_MAXIMOS = 365;

    private int id;
    private String codigo;
    private int tamanoPies;
    private LocalDate fechaIngreso;
    private Propietario propietario;

    protected Contenedor(String codigo, int tamanoPies, LocalDate fechaIngreso, Propietario propietario) {
        setCodigo(codigo);
        setTamanoPies(tamanoPies);
        setFechaIngreso(fechaIngreso);
        setPropietario(propietario);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (!esCodigoValido(codigo)) {
            throw new IllegalArgumentException("El código debe tener 4 letras y 7 números, por ejemplo MSCU1234567.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public int getTamanoPies() {
        return tamanoPies;
    }

    public void setTamanoPies(int tamanoPies) {
        if (!esTamanoValido(tamanoPies)) {
            throw new IllegalArgumentException("El tamaño debe ser 20 o 40 pies.");
        }
        this.tamanoPies = tamanoPies;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    /**
     * La fecha es obligatoria y no puede ser futura!! el tope de un año atras lo
     * revisa el formulario al registrar, para que un contenedor que lleva más
     * de un año en el patio se siga pudiendo cargar desde la base.
     */
    public void setFechaIngreso(LocalDate fechaIngreso) {
        if (fechaIngreso == null || fechaIngreso.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatoria y no puede ser futura.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        if (propietario == null) {
            throw new IllegalArgumentException("El contenedor debe tener un propietario (naviera o cliente).");
        }
        this.propietario = propietario;
    }

    /**
     * Días que lleva en el patio, contando el día de ingreso como día 1.
     * Se calcula con la fecha de hoy, por eso no se guarda en la base de datos.
     */
    public int getDiasEnPatio() {
        return (int) ChronoUnit.DAYS.between(fechaIngreso, LocalDate.now()) + 1;
    }

    /** Tarifa por día según el tamaño: $5.000 para 20 pies y $8.000 para 40 pies. */
    public double getTarifaDiaria() {
        if (tamanoPies == 20) {
            return TARIFA_DIARIA_20;
        }
        return TARIFA_DIARIA_40;
    }


    // Comportamiento DE CADA SUBTIPO, CCADO UNO A SU MANERA

    /**
     * costo de almacenaje para una cantidad de dias (sirve PARA COTIZAR!!).
     */
    public abstract double calcularCostoAlmacenaje(int dias);

    /**
     * Sobrecarga: mismo nombre, sin parámetros. Cobra los días que el
     * contenedor lleva en el patio hasta hoy, usando la versión con días.
     */
    public double calcularCostoAlmacenaje() {
        return calcularCostoAlmacenaje(getDiasEnPatio());
    }

    /** Nombre del tipo: "Dry" o "Reefer". */
    public abstract String getTipo();

    /** Dato propio del subtipo, en una línea, para la tabla. */
    public abstract String getDetalle();

    /**
     * Revisa que los dias a cobrar o cotizar sean validos, la usan las subclases.
     * No tiene tope... un contenedor puede quedarse mas de un año en el patio.
     */

    protected void validarDias(int dias) {
        if (!esDiasValido(dias)) {
            throw new IllegalArgumentException("Los días a cobrar deben ser 1 o más.");
        }
    }

    // REGLAS PARA VALIDACIONES (las usa tambien el formulario) !!

    public static boolean esCodigoValido(String codigo) {
        return codigo != null && codigo.trim().toUpperCase().matches(FORMATO_CODIGO);
    }

    public static boolean esTamanoValido(int tamanoPies) {
        return tamanoPies == 20 || tamanoPies == 40;
    }

    public static boolean esDiasValido(int dias) {
        return dias >= 1;
    }

    /**
     * Regla del formulario, al registrar o editar, la fecha no puede ser futura
     * ni dar más de {@value #DIAS_MAXIMOS} días en el patio (hoy cuenta como día 1).
     */
    public static boolean esFechaIngresoValida(LocalDate fecha) {
        LocalDate hoy = LocalDate.now();
        return fecha != null && !fecha.isAfter(hoy) && !fecha.isBefore(hoy.minusDays(DIAS_MAXIMOS - 1L));
    }

    public static int getDiasMaximos() {
        return DIAS_MAXIMOS;
    }

    @Override
    public String toString() {
        return codigo + " · " + getTipo() + " " + tamanoPies + "'";
    }
}
