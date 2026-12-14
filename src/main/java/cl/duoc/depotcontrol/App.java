package cl.duoc.depotcontrol;

import cl.duoc.depotcontrol.controller.MainController;
import cl.duoc.depotcontrol.dao.ContenedorBaseDatosDAO;
import cl.duoc.depotcontrol.dao.PropietarioBaseDatosDAO;
import cl.duoc.depotcontrol.repository.ContenedorRepository;
import cl.duoc.depotcontrol.repository.PropietarioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Clase de inicio de Javafx: arma las piezas de la aplicación y muestra la ventana principal.
 */
public class App extends Application {

    private static final String VISTA_PRINCIPAL = "/cl/duoc/depotcontrol/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws IOException {
        // unico lugar donde se elige la implementación de los DAO: aquí, MySQL.
        // El Repository y los controladores solo conocen las interfaces.
        ContenedorRepository contenedorRepository = new ContenedorRepository(new ContenedorBaseDatosDAO());
        PropietarioRepository propietarioRepository = new PropietarioRepository(new PropietarioBaseDatosDAO());

        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        FXMLLoader loader = new FXMLLoader(vista);
        Parent raiz = loader.load();

        // Transferencia de datos hacia el controlador: le entregamos los repositorios
        MainController controlador = loader.getController();
        controlador.iniciar(contenedorRepository, propietarioRepository);

        stage.setTitle("DepotControl · Depósito de contenedores");
        stage.setScene(new Scene(raiz));
        stage.setMinWidth(1040);
        stage.setMinHeight(540);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
