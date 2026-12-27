package app.view.components.task;

import app.controller.TaskController;
import app.view.MainWindow;
import app.view.components.window.AlertUtil;
import core.model.Task;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.stage.Window;


/**
 * Seguimiento de 7 días (hoy y los 3 anteriores y posteriores): una fila por task activa.
 * No conoce el repositorio: toda la persistencia pasa por TaskController.
 */
public class TaskMonthGrid extends ScrollPane {

    private static final Locale LOCALE = Locale.ENGLISH;
    private static final int RANGE_DAYS = 3;
    private static final double ROW_HEIGHT = 64;
    private static final double NAME_WIDTH = 150;
    private static final double NAME_WIDTH_MAXIMIZED = 280;

    private final TaskController controller;

    private final Label monthLabel = new Label();
    private final Label emptyLabel = new Label();
    private final GridPane grid = new GridPane();
    private final ColumnConstraints nameColumn = new ColumnConstraints();
    private final VBox content = new VBox(16);
    private final Map<Long, Set<LocalDate>> completionsByTaskId = new HashMap<>();

    private List<Task> tasks = List.of();
    private LocalDate today = LocalDate.now();

    public TaskMonthGrid(TaskController controller) {
        this.controller = controller;

        getStyleClass().add("tasks-grid-scroll");
        setFitToWidth(true);
        setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        setMinWidth(0);

        resizeNameColumn();
        grid.getColumnConstraints().add(nameColumn);
        for(int i = 0; i < RANGE_DAYS * 2 + 1; i++) {
            ColumnConstraints day = new ColumnConstraints();
            day.setHgrow(Priority.ALWAYS);
            day.setHalignment(HPos.CENTER);
            day.setPrefWidth(64);
            grid.getColumnConstraints().add(day);
        }

        grid.getStyleClass().add("tasks-grid");
        monthLabel.getStyleClass().add("tasks-grid-month");
        emptyLabel.getStyleClass().add("tasks-grid-empty-label");
        setContent(content);

        sceneProperty().addListener((obs, old, scene) -> {
            if(scene != null && !today.equals(LocalDate.now()))
                setTasks(tasks);
        });

        MainWindow.maximizedProperty().addListener((obs, was, is) -> {
            resizeNameColumn();
            render();
        });

        render();
    }

    private void resizeNameColumn() {
        double width = MainWindow.isMaximized() ? NAME_WIDTH_MAXIMIZED : NAME_WIDTH;
        nameColumn.setMinWidth(width);
        nameColumn.setPrefWidth(width);
        nameColumn.setMaxWidth(width);
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        this.today = LocalDate.now();

        controller.loadCompletions(tasks, today.minusDays(RANGE_DAYS), today.plusDays(RANGE_DAYS),
                data -> {
                    completionsByTaskId.clear();
                    completionsByTaskId.putAll(data);
                    render();
                },
                e -> AlertUtil.showError(ownerWindow(), "The history could not be loaded", e));
    }

    private void render() {
        List<Task> activeTasks = tasks.stream().filter(Task::isActive).toList();

        if(activeTasks.isEmpty()) {
            emptyLabel.setText(tasks.isEmpty() ? "You haven't added any tasks yet" : "You have no active tasks yet");
            content.getChildren().setAll(emptyLabel);
            return;
        }

        grid.getChildren().clear();
        grid.getRowConstraints().clear();
        monthLabel.setText(today.getMonth().getDisplayName(TextStyle.FULL, LOCALE) + " " + today.getYear());

        grid.getRowConstraints().add(new RowConstraints(44));
        for(int offset = -RANGE_DAYS; offset <= RANGE_DAYS; offset++) {
            grid.add(dayHeader(today.plusDays(offset)), offset + RANGE_DAYS + 1, 0);
        }

        int row = 1;
        for(Task task : activeTasks) {
            grid.getRowConstraints().add(new RowConstraints(ROW_HEIGHT));

            Label name = new Label(task.getName());
            name.getStyleClass().add("tasks-grid-task-name");
            grid.add(name, 0, row);

            Set<LocalDate> done = completionsByTaskId.getOrDefault(task.getId(), Set.of());
            for(int offset = -RANGE_DAYS; offset <= RANGE_DAYS; offset++) {
                LocalDate date = today.plusDays(offset);
                grid.add(dayCell(task, date, done.contains(date)), offset + RANGE_DAYS + 1, row);
            }
            row++;
        }

        content.getChildren().setAll(monthLabel, grid);
    }

    private Label dayHeader(LocalDate date) {
        Label label = new Label(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, LOCALE) + (MainWindow.isMaximized() ? " " : "\n") + date.getDayOfMonth());
        label.getStyleClass().add("tasks-grid-day-header");
        label.setAlignment(Pos.CENTER);

        if(date.equals(today))
            label.getStyleClass().add("tasks-grid-day-header-today");

        return label;
    }

    private TaskCompletionCell dayCell(Task task, LocalDate date, boolean done) {
        TaskCompletionCell[] holder = new TaskCompletionCell[1];
        TaskCompletionCell cell = new TaskCompletionCell(done, value -> toggleCompletion(task, date, value, holder[0]));
        holder[0] = cell;

        if(ChronoUnit.DAYS.between(today, date) == 0)
            cell.getStyleClass().add("task-completion-cell-today");

        cell.setDisable(date.isAfter(today));

        return cell;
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
