package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.geometry.Rectangle2D;

/**
 * Clase raíz de JavaFX. Construye la ventana principal (Stage)
 * y la primera escena visible de DailyMe.
 */
public class App extends Application {

    private static final String APP_TITLE = "DailyMe";
    private static final double WINDOW_WIDTH = 1280;
    private static final double WINDOW_HEIGHT = 1080;

    @Override
    public void start(Stage primaryStage) {

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();

        Label placeholder = new Label("DailyMe – seguimiento diario de tareas y metas");
        placeholder.getStyleClass().add("placeholder-title");

        StackPane root = new StackPane(placeholder);
        root.getStyleClass().add("root-pane");

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());


        primaryStage.setScene(scene);
        primaryStage.setTitle(APP_TITLE);        
        primaryStage.setWidth(screen.getWidth() * 0.50);
        primaryStage.setHeight(screen.getHeight() * 0.75);
        primaryStage.centerOnScreen();

        primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/icons/app-icon.jpg")));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
