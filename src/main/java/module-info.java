module DistribuidoraPanSur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.distribuidorapansur to javafx.fxml;
    opens com.example.distribuidorapansur.Controlador to javafx.fxml;
    opens com.example.distribuidorapansur.Model to javafx.base;

    exports com.example.distribuidorapansur;
}