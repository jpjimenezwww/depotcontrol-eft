package cl.duoc.depotcontrol.controller;

import cl.duoc.depotcontrol.dao.PersistenciaException;
import cl.duoc.depotcontrol.model.Contenedor;
import cl.duoc.depotcontrol.model.ResumenDeposito;
import cl.duoc.depotcontrol.repository.ContenedorRepository;
import cl.duoc.depotcontrol.repository.PropietarioRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

/**
 * Controlador de la ventana principal: tabla de contenedores y resumen.
 * <p>
 * Para leer y guardar datos solo usa los Repository, no sabe cómo se guarda la
 * información en la base de datos.
 */
public class MainController {

    private static final String VISTA_FORMULARIO = "/cl/duoc/depotcontrol/view/contenedor-form-view.fxml";
    private static final NumberFormat FORMATO_NUMERO = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // --- Tabla ---
    @FXML private TableView<Contenedor> tablaContenedores;
    @FXML private TableColumn<Contenedor, String> colCodigo;
    @FXML private TableColumn<Contenedor, String> colTipo;
    @FXML private TableColumn<Contenedor, String> colTamano;
    @FXML private TableColumn<Contenedor, String> colPropietario;
    @FXML private TableColumn<Contenedor, String> colIngreso;
    @FXML private TableColumn<Contenedor, Number> colDias;
    @FXML private TableColumn<Contenedor, String> colDetalle;
    @FXML private TableColumn<Contenedor, Number> colTarifa;
    @FXML private TableColumn<Contenedor, Number> colCosto;

    // --- Botones, resumen y mensajes ---
    @FXML private Button btnNuevo;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;

    /** Colección observable: la tabla se actualiza sola cuando cambia. */
    private final ObservableList<Contenedor> contenedores = FXCollections.observableArrayList();

    private ContenedorRepository contenedorRepository;
    private PropietarioRepository propietarioRepository;

    /** Lo llama FXMLLoader al cargar la vista: configura el estado inicial de los componentes. */
    @FXML
    private void initialize() {
        configurarColumnas();
        tablaContenedores.setItems(contenedores);

        btnNuevo.setDisable(true);

        actualizarResumen();
    }

    /**
     * Recibe los repositorios desde App y carga los datos guardados.
     * Se llama una sola vez, después de cargar la vista.
     */
    public void iniciar(ContenedorRepository contenedorRepository, PropietarioRepository propietarioRepository) {
        this.contenedorRepository = contenedorRepository;
        this.propietarioRepository = propietarioRepository;
        cargarDesdeBaseDatos();
    }


    // Acciones de los botones


    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    /** Vuelve a consultar la base de datos (sirve para comprobar que los datos persisten). */
    @FXML
    private void onRecargar() {
        cargarDesdeBaseDatos();
    }


    // Navegación al formulario secundario


    /**
     * Abre el formulario en una ventana modal. Si recibe un contenedor, el
     * formulario se abre en modo edición, si recibe null, en modo registro.
     */
    private void abrirFormulario(Contenedor contenedorAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO));
            Parent raiz = loader.load();
            ContenedorFormController formulario = loader.getController();
            formulario.configurar(contenedorRepository, propietarioRepository, contenedorAEditar);

            Stage ventana = new Stage();
            ventana.setTitle(contenedorAEditar == null ? "Ingreso de contenedor" : "Editar contenedor");
            ventana.initOwner(tablaContenedores.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(new Scene(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();

            // El formulario ya se cerró: leemos lo que devolvió
            Contenedor guardado = formulario.getContenedorGuardado();
            if (guardado != null) {
                refrescarTabla();
                seleccionarEnTabla(guardado);
                String accion = contenedorAEditar == null ? "registrado" : "actualizado";
                mostrarExito("Contenedor " + guardado.getCodigo() + " " + accion + " correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario: " + e.getMessage());
        }
    }


    // Datos de la tabla


    private void cargarDesdeBaseDatos() {
        try {
            propietarioRepository.cargarTodos();
            contenedorRepository.cargarTodos();
            refrescarTabla();
            btnNuevo.setDisable(false);
            mostrarExito(contenedores.isEmpty()
                    ? "No hay contenedores en el depósito."
                    : contenedores.size() + " contenedor(es) cargado(s) desde la base de datos.");
        } catch (PersistenciaException e) {
            contenedores.clear();
            actualizarResumen();
            btnNuevo.setDisable(true);
            mostrarError(e.getMessage());
        }
    }

    /** Copia la colección del Repository en la lista observable y recalcula el resumen. */
    private void refrescarTabla() {
        contenedores.setAll(contenedorRepository.listar());
        actualizarResumen();
    }

    private void seleccionarEnTabla(Contenedor contenedor) {
        for (Contenedor fila : tablaContenedores.getItems()) {
            if (fila.getId() == contenedor.getId()) {
                tablaContenedores.getSelectionModel().select(fila);
                tablaContenedores.scrollTo(fila);
                return;
            }
        }
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getCodigo()));
        colTipo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTipo()));
        colTamano.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTamanoPies() + " pies"));
        colPropietario.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getPropietario().getDescripcion()));
        colIngreso.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getFechaIngreso().format(FORMATO_FECHA)));
        // Los días se calculan con la fecha de hoy cada vez que se muestra la tabla
        colDias.setCellValueFactory(celda -> new SimpleIntegerProperty(celda.getValue().getDiasEnPatio()));
        colDetalle.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getDetalle()));
        colTarifa.setCellValueFactory(celda -> new SimpleDoubleProperty(celda.getValue().getTarifaDiaria()));
        // Polimorfismo: el mismo llamado calcula distinto según sea Dry o Reefer
        colCosto.setCellValueFactory(celda -> new SimpleDoubleProperty(celda.getValue().calcularCostoAlmacenaje()));

        colTarifa.setCellFactory(columna -> crearCeldaPesos());
        colCosto.setCellFactory(columna -> crearCeldaPesos());
    }

    /** Celda que muestra un monto en pesos chilenos ($40.000). */
    private TableCell<Contenedor, Number> crearCeldaPesos() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : "$" + FORMATO_NUMERO.format(Math.round(valor.doubleValue())));
            }
        };
    }


    // Resumen y mensajes


    private void actualizarResumen() {
        ResumenDeposito resumen = new ResumenDeposito(contenedores);
        StringBuilder texto = new StringBuilder();
        for (Map.Entry<String, Integer> tipo : resumen.contarPorTipo().entrySet()) {
            texto.append(tipo.getKey()).append(": ").append(tipo.getValue()).append("   ");
        }
        texto.append("Total almacenaje: $").append(FORMATO_NUMERO.format(Math.round(resumen.calcularTotalAlmacenaje())));
        texto.append("   (energía reefer: $").append(FORMATO_NUMERO.format(Math.round(resumen.calcularTotalEnergia()))).append(")");
        lblResumen.setText(texto.toString());
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String claseEstilo) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-error");
        lblMensaje.getStyleClass().add(claseEstilo);
        lblMensaje.setText(mensaje);
    }
}
