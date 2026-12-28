package app.view.components.home;

import app.controller.HomeController;
import app.view.components.window.AlertUtil;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.time.LocalDate;

/**
 * Pantalla de inicio: tasks de hoy, rachas y próximas goals
 */
public class HomeView extends HBox {

    private final HomeController controller = new HomeController();
    private final TodayTasksPanel todayTasks = new TodayTasksPanel();
    private final UpcomingGoalsPanel upcomingGoals = new UpcomingGoalsPanel();

    public HomeView() {
        getStyleClass().add("home-view");

        StreakPanel streak = new StreakPanel();
        HBox.setHgrow(streak, Priority.ALWAYS);
        getChildren().addAll(todayTasks, streak, upcomingGoals);

        sceneProperty().addListener((obs, old, scene) -> {
            if(scene != null)
                reload();
        });
    }

    private void reload() {
        LocalDate today = LocalDate.now();
        controller.load(today,
                data -> {
                    todayTasks.show(data.activeTasks(), data.completions(), today);
                    upcomingGoals.show(data.goals(), today);
                },
                e -> AlertUtil.showError(getScene() != null ? getScene().getWindow() : null, "The home screen could not be loaded", e));
    }
}
