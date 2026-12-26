package app.view.components.task;

import app.controller.TaskController;

import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Sección de tasks: grilla mensual de cumplimiento a la izquierda,
 * barra lateral de alta/edición/baja a la derecha
 */
public class TasksView extends BorderPane {

    private final TaskController controller = new TaskController();

    private final TaskMonthGrid monthGrid = new TaskMonthGrid(controller);
    private final TaskSidePanel sidePanel = new TaskSidePanel(controller, monthGrid::setTasks);

    public TasksView() {
        getStyleClass().add("tasks-view");
        setPadding(new Insets(25));

        HBox.setHgrow(monthGrid, Priority.ALWAYS);
        HBox body = new HBox(16, monthGrid, sidePanel);

        setCenter(body);
    }
}
