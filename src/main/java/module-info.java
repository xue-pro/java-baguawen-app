module com.baguawen {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires java.sql;
    requires com.google.gson;

    opens com.baguawen to javafx.fxml;
    opens com.baguawen.controller to javafx.fxml;
    opens com.baguawen.model to javafx.base, com.google.gson;

    exports com.baguawen;
}
