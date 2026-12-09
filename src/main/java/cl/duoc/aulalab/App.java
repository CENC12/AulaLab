package cl.duoc.aulalab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class App extends Application {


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
