package cl.duoc.depotcontrol.controller;

import cl.duoc.depotcontrol.dao.DatoDuplicadoException;
import cl.duoc.depotcontrol.dao.PersistenciaException;
import cl.duoc.depotcontrol.model.Cliente;
import cl.duoc.depotcontrol.repository.PropietarioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador del formulario de cliente. Se abre desde el formulario de contenedor
 * y le devuelve el cliente creado mediante {@link #getClienteGuardado()}.
 */
public class ClienteFormController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblErrores;
    @FXML private Button btnGuardar;

    private PropietarioRepository propietarioRepository;
    private Cliente clienteGuardado;

    @FXML
    private void initialize() {
        lblErrores.setVisible(false);
        lblErrores.setManaged(false);
    }

    public void configurar(PropietarioRepository propietarioRepository) {
        this.propietarioRepository = propietarioRepository;
    }

    public Cliente getClienteGuardado() {
        return clienteGuardado;
    }

    @FXML
    private void onGuardar() {
        List<String> errores = new ArrayList<>();
        if (!Cliente.esRutValido(txtRut.getText())) {
            errores.add("RUT: escribe el número, un guion y el dígito verificador (ej: 12345678-5).");
        }
        if (txtNombre.getText().isBlank()) {
            errores.add("Nombre: no puede estar vacío.");
        }
        String telefono = txtTelefono.getText();
        if (!telefono.isBlank() && !Cliente.esTelefonoValido(telefono)) {
            errores.add("Teléfono: es opcional, pero si lo ingresas debe tener entre 8 y 12 dígitos.");
        }
        if (!errores.isEmpty()) {
            mostrarErrores(errores);
            return;
        }
        try {
            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), telefono);
            propietarioRepository.guardarCliente(cliente);
            clienteGuardado = cliente;
            cerrarVentana();
        } catch (DatoDuplicadoException e) {
            mostrarErrores(List.of(e.getMessage()));
            txtRut.requestFocus();
        } catch (PersistenciaException e) {
            mostrarErrores(List.of("No se pudo guardar: " + e.getMessage()));
        } catch (IllegalArgumentException e) {
            mostrarErrores(List.of(e.getMessage()));
        }
    }

    @FXML
    private void onCancelar() {
        clienteGuardado = null;
        cerrarVentana();
    }

    private void mostrarErrores(List<String> errores) {
        lblErrores.setText("Corrige lo siguiente:\n• " + String.join("\n• ", errores));
        lblErrores.setVisible(true);
        lblErrores.setManaged(true);
        lblErrores.getScene().getWindow().sizeToScene();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnGuardar.getScene().getWindow();
        ventana.close();
    }
}
