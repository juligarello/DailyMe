package app.view.components.home;

import app.controller.TaskController;
import app.view.components.task.TaskCompletionCell;
import app.view.components.window.AlertUtil;
import core.model.Task;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Izquierda del inicio: marcado simple de las tasks activas de hoy
 */
class TodayTasksPanel extends VBox {

    private final TaskController controller = new TaskController();
    private final Label counter = new Label();
    private final VBox list = new VBox(8);

    private int done;
    private int total;

    TodayTasksPanel() {
        getStyleClass().add("home-side");

        Label heading = new Label("Today");
        heading.getStyleClass().add("home-title");
        counter.getStyleClass().add("home-muted");

        ScrollPane scroll = new ScrollPane(list);
        scroll.getStyleClass().add("home-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(heading, counter, scroll);
    }

    void show(List<Task> tasks, Map<Long, Set<LocalDate>> completions, LocalDate today) {
        list.getChildren().clear();
        total = tasks.size();
        done = 0;

        for(Task task : tasks) {
            boolean completed = completions.getOrDefault(task.getId(), Set.of()).contains(today);
            if(completed)
                done++;
            list.getChildren().add(row(task, today, completed));
        }

        updateCounter();
    }

    private HBox row(Task task, LocalDate today, boolean completed) {
        TaskCompletionCell[] holder = new TaskCompletionCell[1];
        holder[0] = new TaskCompletionCell(completed, value -> toggle(task, today, value, holder[0]));

        Label name = new Label(task.getName());
        name.getStyleClass().add("home-item-name");
        name.setWrapText(true);

        HBox row = new HBox(12, holder[0], name);
        row.getStyleClass().add("home-item");
        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private void toggle(Task task, LocalDate today, boolean completed, TaskCompletionCell cell) {
        controller.setCompletion(task.getId(), today, completed,
                () -> {
                    cell.setDone(completed);
                    done += completed ? 1 : -1;
                    updateCounter();
                },
                e -> AlertUtil.showError(getScene() != null ? getScene().getWindow() : null, "The task could not be updated", e));
    }

    private void updateCounter() {
        counter.setText(total == 0 ? "No active tasks yet" : done + " of " + total + " done");
    }
}
