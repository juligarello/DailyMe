package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Clase raíz de JavaFX. Construye la ventana principal (Stage)
 * y la primera escena visible de DailyMe.
 */
public class App extends Application {

    private static final String APP_TITLE = "DailyMe";
    private static final double WINDOW_WIDTH = 900;
    private static final double WINDOW_HEIGHT = 600;

    @Override
    public void start(Stage primaryStage) {
        Label placeholder = new Label("DailyMe – seguimiento diario de tareas y metas");
        placeholder.getStyleClass().add("placeholder-title");

        StackPane root = new StackPane(placeholder);
        root.getStyleClass().add("root-pane");

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(
                getClass().getResource("/css/app.css").toExternalForm()
        );

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(700);
        primaryStage.setMinHeight(480);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
