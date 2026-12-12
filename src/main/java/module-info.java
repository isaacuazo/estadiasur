module cl.estadiasur.estadiasur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.estadiasur.estadiasur to javafx.fxml;
    //opens cl.estadiasur.estadiasur.controller to javafx.fxml;
    //opens cl.estadiasur.estadiasur.model to javafx.base;

    exports cl.estadiasur.estadiasur;
}