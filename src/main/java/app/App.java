package app;

import java.util.Objects;

import app.view.MainView;
import infrastructure.config.DatabaseConnection;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Clase raíz de JavaFX. Construye la ventana principal
 * y la pantalla de inicio de DailyMe
 */
public class App extends Application {

    private static final int[] ICON_SIZES = {16, 32, 64, 128, 256};
    private static final String[] FONT_FILES = {
        "/fonts/MonaSans-Regular.ttf",
        "/fonts/MonaSans-Medium.ttf",
        "/fonts/MonaSans-SemiBold.ttf"
    };
    private static final String[] STYLESHEETS = {
        "css/app.css",
        "css/home.css",
        "css/calendar.css",
        "css/goal.css",
        "css/stats.css",
        "css/task.css",
        "css/scroll.css"
    };

    @Override
    public void start(Stage stage) {
        try {
            DatabaseConnection.initialize();
        } catch(RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            Platform.exit();

            return;
        }

        stage.initStyle(StageStyle.TRANSPARENT);
        loadIcons(stage);
        loadFonts();

        MainView view = new MainView(stage);
        Scene scene = new Scene(view.getRoot(), 1200, 750);

        scene.setFill(Color.TRANSPARENT);
        for(String stylesheet : STYLESHEETS) {
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/" + stylesheet)).toExternalForm());
        }

        stage.setScene(scene);
        stage.show();

        // Utilizado para motivos de desarrollo
        attachDevTools(scene);
    }

    private void attachDevTools(Scene scene) {
        try {
            Class.forName("app.dev.CssWatcher")
                    .getMethod("attachIfAvailable", Scene.class, String[].class)
                    .invoke(null, scene, STYLESHEETS);
        } catch(ClassNotFoundException e) {

        } catch(ReflectiveOperationException e) {
            e.printStackTrace();
        }
    }

    private void loadFonts() {
        for(String path : FONT_FILES) {
            Font.loadFont(getClass().getResourceAsStream(path), 14);
        }
    }

    private void loadIcons(Stage stage) {
        for(int size : ICON_SIZES) {
            String path = "/images/app-icon-" + size + ".png";
            stage.getIcons().add(new Image(getClass().getResource(path).toExternalForm()));
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}