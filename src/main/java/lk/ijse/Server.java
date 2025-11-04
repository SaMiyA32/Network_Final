package lk.ijse;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Server extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/view/server.fxml"))));
        stage.setTitle("Server Chat");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
