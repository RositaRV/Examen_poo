package app;

import controller.MainController;
import dao.OrganizadorMySQLDAO;
import dao.ReservaMySQLDAO;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.ReservaRepository;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        ReservaRepository repositorio = new ReservaRepository(new ReservaMySQLDAO(), new OrganizadorMySQLDAO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/main-view.fxml"));
        Parent raiz = loader.load();
        MainController controlador = loader.getController();

        stage.setTitle("LuzEscena | Reservas de iluminación para eventos");
        stage.setScene(new Scene(raiz));
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.show();

        controlador.setRepositorio(repositorio);
    }

    public static void main(String[] args) {
        launch(args);
    }
}