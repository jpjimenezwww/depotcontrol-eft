package cl.duoc.depotcontrol;

import cl.duoc.depotcontrol.dao.ContenedorBaseDatosDAO;
import cl.duoc.depotcontrol.dao.PersistenciaException;
import cl.duoc.depotcontrol.dao.PropietarioBaseDatosDAO;
import cl.duoc.depotcontrol.model.Contenedor;
import cl.duoc.depotcontrol.model.Propietario;
import cl.duoc.depotcontrol.model.ResumenDeposito;
import cl.duoc.depotcontrol.repository.ContenedorRepository;
import cl.duoc.depotcontrol.repository.PropietarioRepository;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * inicio de Javafx. Mientras no existe la interfaz gráfica, sirve para
 * comprobar que la capa de datos funciona: carga los propietarios y los
 * contenedores desde MySQL y muestra un resumen en la ventana.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        // unico lugar donde se elige la implementación de los DAO: aquí, MySQL.
        ContenedorRepository contenedorRepository = new ContenedorRepository(new ContenedorBaseDatosDAO());
        PropietarioRepository propietarioRepository = new PropietarioRepository(new PropietarioBaseDatosDAO());

        String texto;
        try {
            List<Propietario> propietarios = propietarioRepository.cargarTodos();
            List<Contenedor> contenedores = contenedorRepository.cargarTodos();
            ResumenDeposito resumen = new ResumenDeposito(contenedores);
            NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
            texto = "Conexión correcta con la base de datos\n\n"
                    + propietarios.size() + " propietarios y " + contenedores.size() + " contenedores cargados\n"
                    + "Por tipo: " + resumen.contarPorTipo() + "\n"
                    + "Total almacenaje: $" + formato.format(Math.round(resumen.calcularTotalAlmacenaje()));
        } catch (PersistenciaException e) {
            texto = "Error: " + e.getMessage();
        }

        Label mensaje = new Label(texto);
        mensaje.setWrapText(true);
        stage.setTitle("DepotControl · Prueba de la base de datos");
        stage.setScene(new Scene(new StackPane(mensaje), 600, 300));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
