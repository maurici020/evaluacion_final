module com.example.condorfc {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.condorfc to javafx.fxml;
    opens com.example.condorfc.controller to javafx.fxml;
    opens com.example.condorfc.model to javafx.base;

    exports com.example.condorfc;
    exports com.example.condorfc.utils;
}