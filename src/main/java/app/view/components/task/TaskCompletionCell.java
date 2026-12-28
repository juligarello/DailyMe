package app.view.components.task;

import app.view.components.Icons;

import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;

/**
 * Casilla de verificación de una task para un día puntual del mes.
 * El click propone el nuevo estado; quien la crea decide si confirmarlo (ver setDone).
 */
public class TaskCompletionCell extends StackPane {

    private boolean done;

    public TaskCompletionCell(boolean done, Consumer<Boolean> onToggle) {
        this.done = done;

        getStyleClass().add("task-completion-cell");
        setAlignment(Pos.CENTER);
        updateStyle();

        getChildren().add(Icons.of("icon-check"));

        setOnMouseClicked(e -> onToggle.accept(!this.done));
    }

    public void setDone(boolean done) {
        this.done = done;
        updateStyle();
    }

    private void updateStyle() {
        getStyleClass().remove("task-completion-cell-done");
        if(done)
            getStyleClass().add("task-completion-cell-done");
    }
}
