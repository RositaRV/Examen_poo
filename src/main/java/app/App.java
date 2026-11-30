package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;


public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label mensaje = new Label("LuzEscena: JavaFX funcionando correctamente");
        StackPane raiz = new StackPane(mensaje);
        Scene escena = new Scene(raiz, 520, 200);
        stage.setTitle("LuzEscena | Prueba de configuración");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}