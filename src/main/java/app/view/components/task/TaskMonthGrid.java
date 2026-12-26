package app.view.components.task;

import app.controller.TaskController;
import app.view.components.window.AlertUtil;
import core.model.Task;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Grilla mensual de cumplimiento de tasks (vista tipo planilla).
 *
 * No conoce el repositorio: toda la persistencia pasa por TaskController. render() nunca
 * accede a datos, así que es seguro llamarlo tanto desde el hilo de UI como desde un
 * callback del controlador.
 */
public class TaskMonthGrid extends ScrollPane {

    private static final Locale LOCALE = Locale.ENGLISH;

    private final TaskController controller;

    private final GridPane grid = new GridPane();
    private final Label emptyLabel = new Label("You haven't added any tasks yet");
    private final VBox content = new VBox();

    private final YearMonth displayedMonth = YearMonth.now();
    private final Map<Long, Set<LocalDate>> completionsByTaskId = new HashMap<>();

    private List<Task> tasks = List.of();

    public TaskMonthGrid(TaskController controller) {
        this.controller = controller;

        getStyleClass().add("tasks-grid-scroll");
        setFitToHeight(true);
        setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        grid.getStyleClass().add("tasks-grid");
        emptyLabel.getStyleClass().add("tasks-grid-empty-label");

        content.getChildren().add(grid);
        setContent(content);

        render();
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;

        if(tasks.isEmpty()) {
            completionsByTaskId.clear();
            render();
            return;
        }

        controller.loadCompletions(tasks, displayedMonth,
                data -> {
                    completionsByTaskId.clear();
                    completionsByTaskId.putAll(data);
                    render();
                },
                e -> {
                    e.printStackTrace();
                    completionsByTaskId.clear();
                    render();
                });
    }

    private void render() {
        grid.getChildren().clear();
        content.getChildren().setAll(tasks.isEmpty() ? emptyLabel : grid);

        if(tasks.isEmpty())
            return;

        LocalDate today = LocalDate.now();
        int daysInMonth = displayedMonth.lengthOfMonth();

        Label corner = new Label(displayedMonth.getMonth().getDisplayName(TextStyle.FULL, LOCALE));
        corner.getStyleClass().add("tasks-grid-corner");
        grid.add(corner, 0, 0);

        for(int day = 1; day <= daysInMonth; day++) {
            LocalDate date = displayedMonth.atDay(day);

            Label dayLabel = new Label(String.valueOf(day));
            dayLabel.getStyleClass().add("tasks-grid-day-header");
            if(date.equals(today))
                dayLabel.getStyleClass().add("tasks-grid-day-header-today");
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setAlignment(Pos.CENTER);

            grid.add(dayLabel, day, 0);
        }

        for(int row = 0; row < tasks.size(); row++) {
            Task task = tasks.get(row);

            Label nameLabel = new Label(task.getName());
            nameLabel.getStyleClass().add("tasks-grid-task-name");
            grid.add(nameLabel, 0, row + 1);

            Set<LocalDate> completedDates = completionsByTaskId.getOrDefault(task.getId(), Set.of());

            for(int day = 1; day <= daysInMonth; day++) {
                LocalDate date = displayedMonth.atDay(day);
                boolean done = completedDates.contains(date);

                TaskCompletionCell[] cellHolder = new TaskCompletionCell[1];
                TaskCompletionCell cell = new TaskCompletionCell(done, newValue -> toggleCompletion(task, date, newValue, cellHolder[0]));
                cellHolder[0] = cell;

                grid.add(cell, day, row + 1);
            }
        }
    }

    private void toggleCompletion(Task task, LocalDate date, boolean completed, TaskCompletionCell cell) {
        controller.setCompletion(task.getId(), date, completed,
                () -> {
                    Set<LocalDate> dates = completionsByTaskId.computeIfAbsent(task.getId(), id -> new HashSet<>());
                    if(completed) {
                        dates.add(date);
                    }   else    {
                        dates.remove(date);
                    }

                    cell.setDone(completed);
                },
                e -> AlertUtil.showError(ownerWindow(), "The task could not be updated", e));
    }

    private Window ownerWindow() {
        return getScene() != null ? getScene().getWindow() : null;
    }
}
