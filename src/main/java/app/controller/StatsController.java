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
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Entrega a la sección de stats los datos que necesita, en una sola ida al hilo de fondo
 */
public class StatsController {

    private final TaskRepository taskRepository = new JdbcTaskRepository();
    private final GoalRepository goalRepository = new JdbcGoalRepository();
    private final TaskCompletionLogRepository completionRepository = new JdbcTaskCompletionLogRepository();

    public void load(Consumer<StatsData> onSuccess, Consumer<Throwable> onError) {
        Background.supply(() -> new StatsData(
                taskRepository.findAll(),
                completionRepository.findAllByTask(),
                goalRepository.findAll().stream().collect(Collectors.toMap(Goal::getId, Goal::getTitle))
        ), onSuccess, onError);
    }

    public record StatsData(List<Task> tasks, Map<Long, Set<LocalDate>> completions, Map<Long, String> goalTitles) {}
}
