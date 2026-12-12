package cl.duoc.depotcontrol;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Clase de inicio de JavaFX. solo abre ventana para verificar que Maven, Javafx y el modulo están bien configurados.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label mensaje = new Label("DepotControl · proyecto en construcción");
        stage.setTitle("DepotControl · Depósito de contenedores");
        stage.setScene(new Scene(new StackPane(mensaje), 600, 300));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
