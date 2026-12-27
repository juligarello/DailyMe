package app.view.components.task;

import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Casilla de verificación de una task para un día puntual del mes.
 * El click propone el nuevo estado; quien la crea decide si confirmarlo (ver setDone).
 */
class TaskCompletionCell extends StackPane {

    private boolean done;

    TaskCompletionCell(boolean done, Consumer<Boolean> onToggle) {
        this.done = done;

        getStyleClass().add("task-completion-cell");
        setAlignment(Pos.CENTER);
        updateStyle();

        Region tick = new Region();
        tick.getStyleClass().add("task-completion-tick");
        getChildren().add(tick);

        setOnMouseClicked(e -> onToggle.accept(!this.done));
    }

    void setDone(boolean done) {
        this.done = done;
        updateStyle();
    }

    private void updateStyle() {
        getStyleClass().remove("task-completion-cell-done");
        if(done)
            getStyleClass().add("task-completion-cell-done");
    }
}
