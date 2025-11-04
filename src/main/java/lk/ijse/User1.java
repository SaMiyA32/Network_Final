package lk.ijse;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class User1 extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/view/user1.fxml"))));
        stage.setTitle("User1 Chat");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
