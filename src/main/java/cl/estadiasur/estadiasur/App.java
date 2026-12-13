package cl.estadiasur.estadiasur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {
    private static final String VISTA_PRINCIPAL = "/cl/estadiasur/estadiasur/view/principal.fxml";
    private static final String ESTILOS = "/cl/estadiasur/estadiasur/css/estilos.css";

    @Override
    public void start(Stage stage) throws Exception {
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        Parent raiz = FXMLLoader.load(vista);
        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(App.class.getResource(ESTILOS).toExternalForm());
        stage.setTitle("EstadiaSur");
        stage.setScene(escena);
        stage.show();
    }
}