package cl.duoc.aulalab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml y aplica la hoja de estilos.
 */
public class App extends Application {

    /** @return ruta de la hoja de estilos CSS propia de AulaLab (RF7). */
    public static String hojaEstilos() {
        return App.class.getResource("css/aulalab.css").toExternalForm();
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(hojaEstilos());
        stage.setTitle("AulaLab — Talleres científicos");
        stage.setScene(scene);
        stage.show();
    }
}
