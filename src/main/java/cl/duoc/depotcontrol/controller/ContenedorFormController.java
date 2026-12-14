package cl.duoc.depotcontrol.controller;

import cl.duoc.depotcontrol.dao.DatoDuplicadoException;
import cl.duoc.depotcontrol.dao.PersistenciaException;
import cl.duoc.depotcontrol.model.Cliente;
import cl.duoc.depotcontrol.model.Contenedor;
import cl.duoc.depotcontrol.model.ContenedorDry;
import cl.duoc.depotcontrol.model.ContenedorReefer;
import cl.duoc.depotcontrol.model.Naviera;
import cl.duoc.depotcontrol.model.Propietario;
import cl.duoc.depotcontrol.repository.ContenedorRepository;
import cl.duoc.depotcontrol.repository.PropietarioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador del formulario de contenedor (ventana secundaria).
 * <p>
 * Recibe desde la ventana principal los repositorios y, si es una edición, el
 * contenedor a modificar. El propietario se elige en dos pasos: primero
 * "Naviera" o "Cliente" y luego de la lista correspondiente. Valida los datos,
 * guarda mediante el Repository y deja el resultado en
 * {@link #getContenedorGuardado()} para que la ventana principal lo lea.
 */
public class ContenedorFormController {

    private static final String TIPO_DRY = "Dry";
    private static final String TIPO_REEFER = "Reefer";
    private static final String DUENO_NAVIERA = "Naviera";
    private static final String DUENO_CLIENTE = "Cliente";
    private static final String VISTA_CLIENTE = "/cl/duoc/depotcontrol/view/cliente-form-view.fxml";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Integer> cmbTamano;
    @FXML private DatePicker dpFechaIngreso;
    @FXML private ComboBox<String> cmbTipoPropietario;
    @FXML private ComboBox<Propietario> cmbPropietario;
    @FXML private Button btnNuevoCliente;
    @FXML private VBox panelReefer;
    @FXML private TextField txtTemperatura;
    @FXML private Label lblErrores;
    @FXML private Button btnGuardar;

    private ContenedorRepository contenedorRepository;
    private PropietarioRepository propietarioRepository;
    /** Contenedor que llegó para editar, null si se esta registrando uno nuevo. */
    private Contenedor contenedorEnEdicion;
    /** Resultado para la ventana principal, queda en null si el usuario cancela. */
    private Contenedor contenedorGuardado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_DRY, TIPO_REEFER));
        cmbTipo.valueProperty().addListener((observable, anterior, actual) -> mostrarCamposDelTipo());
        cmbTamano.setItems(FXCollections.observableArrayList(20, 40));

        // Al cambiar "Naviera" / "Cliente" se muestra solo la lista que corresponde
        cmbTipoPropietario.setItems(FXCollections.observableArrayList(DUENO_NAVIERA, DUENO_CLIENTE));
        cmbTipoPropietario.valueProperty().addListener((observable, anterior, actual) -> mostrarPropietarios());

        // Calendario con formato chileno (dd-mm-yyyy) y hoy por defecto, no deja elegir días futuros
        dpFechaIngreso.setConverter(crearConversorFecha());
        dpFechaIngreso.setValue(LocalDate.now());
        dpFechaIngreso.setDayCellFactory(calendario -> new DateCell() {
            @Override
            public void updateItem(LocalDate fecha, boolean vacio) {
                super.updateItem(fecha, vacio);
                setDisable(vacio || fecha.isAfter(LocalDate.now()));
            }
        });

        // El código se escribe siempre en mayúsculas y con 11 caracteres como máximo
        txtCodigo.setTextFormatter(new TextFormatter<String>(cambio -> {
            cambio.setText(cambio.getText().toUpperCase());
            return cambio.getControlNewText().length() <= 11 ? cambio : null;
        }));

        ocultarErrores();
        mostrarCamposDelTipo();
        mostrarPropietarios();
    }

    /**
     * Recibe los datos desde la ventana principal.
     *
     * @param contenedorAEditar contenedor a modificar, o null para registrar uno nuevo
     */
    public void configurar(ContenedorRepository contenedorRepository, PropietarioRepository propietarioRepository,
                           Contenedor contenedorAEditar) {
        this.contenedorRepository = contenedorRepository;
        this.propietarioRepository = propietarioRepository;
        this.contenedorEnEdicion = contenedorAEditar;
        mostrarPropietarios();

        if (contenedorAEditar == null) {
            lblTitulo.setText("Ingreso de contenedor");
            btnGuardar.setText("Registrar ingreso");
        } else {
            lblTitulo.setText("Editar contenedor " + contenedorAEditar.getCodigo());
            btnGuardar.setText("Guardar cambios");
            cargarDatos(contenedorAEditar);
        }
    }

    /** Lo lee la ventana principal después de que el formulario se cierra. */
    public Contenedor getContenedorGuardado() {
        return contenedorGuardado;
    }


    // Acciones de los botones

    @FXML
    private void onGuardar() {
        List<String> errores = validarFormulario();
        if (!errores.isEmpty()) {
            mostrarErrores(errores);
            return;
        }
        try {
            Contenedor contenedor = construirContenedor();
            if (contenedorEnEdicion == null) {
                contenedorRepository.guardar(contenedor);
            } else {
                contenedor.setId(contenedorEnEdicion.getId());
                contenedorRepository.actualizar(contenedor);
            }
            contenedorGuardado = contenedor;
            cerrarVentana();
        } catch (DatoDuplicadoException e) {
            mostrarErrores(List.of(e.getMessage() + " Revisa el código."));
            txtCodigo.requestFocus();
        } catch (PersistenciaException e) {
            mostrarErrores(List.of("No se pudo guardar: " + e.getMessage()));
        } catch (IllegalArgumentException e) {
            mostrarErrores(List.of(e.getMessage()));
        }
    }

    @FXML
    private void onCancelar() {
        contenedorGuardado = null;
        cerrarVentana();
    }

    /** Abre el formulario de cliente y, si se guardó, lo deja seleccionado. */
    @FXML
    private void onNuevoCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_CLIENTE));
            Parent raiz = loader.load();
            ClienteFormController formulario = loader.getController();
            formulario.configurar(propietarioRepository);

            Stage ventana = new Stage();
            ventana.setTitle("Nuevo cliente");
            ventana.initOwner(btnGuardar.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(new Scene(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();

            Cliente nuevo = formulario.getClienteGuardado();
            if (nuevo != null) {
                mostrarPropietarios();
                seleccionarPropietario(nuevo);
            }
        } catch (IOException e) {
            mostrarErrores(List.of("No fue posible abrir el formulario de cliente: " + e.getMessage()));
        }
    }


    // Validación: revisa todos los campos y junta los mensajes


    private List<String> validarFormulario() {
        List<String> errores = new ArrayList<>();
        if (cmbTipo.getValue() == null) {
            errores.add("Tipo: selecciona Dry o Reefer.");
        }
        if (!Contenedor.esCodigoValido(txtCodigo.getText())) {
            errores.add("Código: usa 4 letras y 7 números (ej: MSCU1234567).");
        }
        if (cmbTamano.getValue() == null) {
            errores.add("Tamaño: selecciona 20 o 40 pies.");
        }
        LocalDate fecha = leerFecha();
        if (!Contenedor.esFechaIngresoValida(fecha)) {
            errores.add("Fecha de ingreso: elige una fecha de hoy hacia atrás, de máximo "
                    + Contenedor.getDiasMaximos() + " días (ej: 05-12-2026).");
        }
        if (cmbTipoPropietario.getValue() == null) {
            errores.add("Propietario: indica si es una naviera o un cliente.");
        } else if (cmbPropietario.getValue() == null) {
            errores.add(DUENO_NAVIERA.equals(cmbTipoPropietario.getValue())
                    ? "Naviera: selecciona una naviera de la lista."
                    : "Cliente: selecciona un cliente o crea uno con «Nuevo cliente».");
        }
        if (TIPO_REEFER.equals(cmbTipo.getValue())) {
            Double temperatura = leerDecimal(txtTemperatura.getText());
            if (temperatura == null || !ContenedorReefer.esTemperaturaValida(temperatura)) {
                errores.add("Temperatura: ingresa un número entre -30 y 30 °C (ej: -18 o 4,5).");
            }
        }
        return errores;
    }

    /**
     * Lee la fecha del calendario. Si el usuario la escribió a mano, se toma el
     * texto del campo, devuelve null si no tiene el formato dd-mm-yyyy.
     */
    private LocalDate leerFecha() {
        String texto = dpFechaIngreso.getEditor().getText().trim();
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Muestra y lee las fechas del calendario como dd-mm-yyyy. */
    private StringConverter<LocalDate> crearConversorFecha() {
        return new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : fecha.format(FORMATO_FECHA);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texto.trim(), FORMATO_FECHA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        };
    }

    /** Convierte el texto a decimal aceptando coma o punto, devuelve null si no es un número. */
    private Double leerDecimal(String texto) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Crea el ContenedorDry o el ContenedorReefer con los datos ya validados. */
    private Contenedor construirContenedor() {
        String codigo = txtCodigo.getText();
        int tamano = cmbTamano.getValue();
        LocalDate fechaIngreso = leerFecha();
        Propietario propietario = cmbPropietario.getValue();

        if (TIPO_REEFER.equals(cmbTipo.getValue())) {
            return new ContenedorReefer(codigo, tamano, fechaIngreso, propietario,
                    leerDecimal(txtTemperatura.getText()));
        }
        return new ContenedorDry(codigo, tamano, fechaIngreso, propietario);
    }


    // Estado de los componentes


    /** El campo de temperatura solo aparece si el tipo es Reefer. */
    private void mostrarCamposDelTipo() {
        boolean esReefer = TIPO_REEFER.equals(cmbTipo.getValue());
        panelReefer.setVisible(esReefer);
        panelReefer.setManaged(esReefer);
        ajustarVentana();
    }

    /**
     * Llena la lista de propietarios según lo elegido en "Naviera" / "Cliente".
     * El botón «Nuevo cliente» solo se habilita cuando se eligió Cliente.
     */
    private void mostrarPropietarios() {
        String tipoDueno = cmbTipoPropietario.getValue();
        btnNuevoCliente.setDisable(!DUENO_CLIENTE.equals(tipoDueno) || propietarioRepository == null);
        cmbPropietario.setDisable(tipoDueno == null);
        cmbPropietario.setPromptText(tipoDueno == null ? "Primero elige el tipo" : "Seleccione");
        List<Propietario> opciones = new ArrayList<>();
        if (tipoDueno != null && propietarioRepository != null) {
            for (Propietario propietario : propietarioRepository.listar()) {
                boolean esNaviera = propietario instanceof Naviera;
                if (esNaviera == DUENO_NAVIERA.equals(tipoDueno)) {
                    opciones.add(propietario);
                }
            }
        }
        cmbPropietario.setItems(FXCollections.observableArrayList(opciones));
    }

    /** Llena el formulario con los datos del contenedor que se va a editar. */
    private void cargarDatos(Contenedor contenedor) {
        cmbTipo.setValue(contenedor.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(contenedor.getCodigo());
        txtCodigo.setDisable(true);
        cmbTamano.setValue(contenedor.getTamanoPies());
        dpFechaIngreso.setValue(contenedor.getFechaIngreso());
        cmbTipoPropietario.setValue(contenedor.getPropietario().getTipo());
        seleccionarPropietario(contenedor.getPropietario());
        if (contenedor instanceof ContenedorReefer reefer) {
            txtTemperatura.setText(String.valueOf(reefer.getTemperatura()).replace('.', ','));
        }
    }

    /** Busca en la lista el propietario con el mismo id y lo selecciona. */
    private void seleccionarPropietario(Propietario propietario) {
        for (Propietario opcion : cmbPropietario.getItems()) {
            if (opcion.getId() == propietario.getId()) {
                cmbPropietario.setValue(opcion);
                return;
            }
        }
    }

    private void mostrarErrores(List<String> errores) {
        lblErrores.setText("Corrige lo siguiente:\n• " + String.join("\n• ", errores));
        lblErrores.setVisible(true);
        lblErrores.setManaged(true);
        ajustarVentana();
    }

    private void ocultarErrores() {
        lblErrores.setText("");
        lblErrores.setVisible(false);
        lblErrores.setManaged(false);
    }

    /** Ajusta el alto de la ventana cuando aparecen o desaparecen campos. */
    private void ajustarVentana() {
        if (lblTitulo.getScene() != null && lblTitulo.getScene().getWindow() != null) {
            lblTitulo.getScene().getWindow().sizeToScene();
        }
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnGuardar.getScene().getWindow();
        ventana.close();
    }
}
