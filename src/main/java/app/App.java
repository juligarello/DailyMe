package app;

import app.dev.CssWatcher;
import app.view.MainView;

import java.util.Objects;
import javafx.application.Application;
import javafx.scene.Scene;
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
        "css/calendar.css"
    };

    @Override
    public void start(Stage stage) {
        stage.initStyle(StageStyle.TRANSPARENT);
        loadIcons(stage);
        loadFonts();

        MainView view = new MainView(stage);
        Scene scene = new Scene(view.getRoot(), 1200, 750);

        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/app.css")).toExternalForm());

        stage.setScene(scene);
        stage.show();

        // Utilizado para motivos de desarrollo
        for(String stylesheet : STYLESHEETS) {
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/" + stylesheet)).toExternalForm());
        }
        CssWatcher.attachIfAvailable(scene, STYLESHEETS);
    }

    private void loadFonts() {
        for(String path : FONT_FILES) {
            Font.loadFont(getClass().getResourceAsStream(path), 14);
        }
    }

    private void loadIcons(Stage stage) {
        for (int size : ICON_SIZES) {
            String path = "/images/app-icon-" + size + ".png";
            stage.getIcons().add(new Image(getClass().getResource(path).toExternalForm()));
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}