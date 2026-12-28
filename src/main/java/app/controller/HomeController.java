package app.controller;

import app.concurrent.Background;
import core.model.Goal;
import core.model.Task;
import core.repository.GoalRepository;
import core.repository.TaskCompletionLogRepository;
import core.repository.TaskRepository;
import infrastructure.persistence.JdbcGoalRepository;
import infrastructure.persistence.JdbcTaskCompletionLogRepository;
import infrastructure.persistence.JdbcTaskRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Entrega a la pantalla de inicio las tasks de hoy y las próximas goals
 */
public class HomeController {

    private static final int GOAL_LIMIT = 5;

    private final TaskRepository taskRepository = new JdbcTaskRepository();
    private final GoalRepository goalRepository = new JdbcGoalRepository();
    private final TaskCompletionLogRepository completionRepository = new JdbcTaskCompletionLogRepository();

    public void load(LocalDate today, Consumer<HomeData> onSuccess, Consumer<Throwable> onError) {
        Background.supply(() -> fetch(today), onSuccess, onError);
    }

    public static List<Goal> upcomingGoals(List<Goal> goals, LocalDate today) {
        List<Goal> upcoming = new ArrayList<>();
        for(Goal goal : goals) {
            if(goal.isActiveOn(today) && upcoming.size() < GOAL_LIMIT)
                upcoming.add(goal);
        }

        return upcoming;
    }

    private HomeData fetch(LocalDate today) {
        List<Task> activeTasks = new ArrayList<>();
        for(Task task : taskRepository.findAll()) {
            if(task.isActive())
                activeTasks.add(task);
        }

        return new HomeData(activeTasks, completionRepository.findAllByTask(), upcomingGoals(goalRepository.findAll(), today));
    }

    public record HomeData(List<Task> activeTasks, Map<Long, Set<LocalDate>> completions, List<Goal> goals) {}
}
