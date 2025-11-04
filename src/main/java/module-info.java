module Networt01 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.base;

    opens lk.ijse to javafx.graphics, javafx.fxml;
    opens lk.ijse.Controller to javafx.graphics, javafx.fxml;
}
