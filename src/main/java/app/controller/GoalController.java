package app.controller;

import app.concurrent.Background;
import core.model.Goal;
import core.model.Task;
import core.repository.GoalRepository;
import core.repository.TaskRepository;
import infrastructure.persistence.JdbcGoalRepository;
import infrastructure.persistence.JdbcTaskRepository;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Conecta la sección de goals con core/infrastructure. No conoce ningún Node de JavaFX,
 * ni la forma del formulario que los produce (recibe/entrega tipos de core.model).
 */
public class GoalController {

    private final GoalRepository goalRepository = new JdbcGoalRepository();
    private final TaskRepository taskRepository = new JdbcTaskRepository();

    public void loadGoals(Consumer<List<Goal>> onSuccess, Consumer<Throwable> onError) {
        Background.supply(goalRepository::findAll, onSuccess, onError);
    }

    public void loadAllTasks(Consumer<List<Task>> onSuccess, Consumer<Throwable> onError) {
        Background.supply(taskRepository::findAll, onSuccess, onError);
    }

    /**
     * Todo lo que GoalFormDialog necesita para editar un goal existente (lista completa de
     * tasks + cuáles ya están vinculadas), resuelto en una sola ida a la base.
     */
    public void loadGoalEditData(Long goalId, Consumer<GoalEditData> onSuccess, Consumer<Throwable> onError) {
        Background.supply(() -> {
            List<Task> allTasks = taskRepository.findAll();
            Set<Long> linkedTaskIds = taskRepository.findByGoalId(goalId).stream().map(Task::getId).collect(Collectors.toSet());

            return new GoalEditData(allTasks, linkedTaskIds);
        }, onSuccess, onError);
    }

    public void createGoal(GoalFormResult result, Runnable onSuccess, Consumer<Throwable> onError) {
        Background.run(() -> {
            Goal goal = new Goal();
            goal.setTitle(result.title());
            goal.setStartDate(result.startDate());
            goal.setDeadline(result.deadline());
            goal = goalRepository.insert(goal);

            applyTaskLinks(goal.getId(), Set.of(), result.selectedTaskIds());
        }, onSuccess, onError);
    }

    public void updateGoal(Goal goal, GoalFormResult result, Set<Long> previouslyLinkedTaskIds, Runnable onSuccess, Consumer<Throwable> onError) {
        Background.run(() -> {
            goal.setTitle(result.title());
            goal.setStartDate(result.startDate());
            goal.setDeadline(result.deadline());
            goalRepository.update(goal);

            applyTaskLinks(goal.getId(), previouslyLinkedTaskIds, result.selectedTaskIds());
        }, onSuccess, onError);
    }

    public void deleteGoal(Goal goal, Runnable onSuccess, Consumer<Throwable> onError) {
        Background.run(() -> goalRepository.deleteById(goal.getId()), onSuccess, onError);
    }

// ------------------------------------------------------------------------------------------------------------------------------------------------------

    private void applyTaskLinks(Long goalId, Set<Long> previouslyLinked, Set<Long> nowSelected) {
        for(Long taskId : previouslyLinked) {
            if(!nowSelected.contains(taskId))
                setTaskGoal(taskId, null);
        }
        for(Long taskId : nowSelected) {
            if(!previouslyLinked.contains(taskId))
                setTaskGoal(taskId, goalId);
        }
    }

    private void setTaskGoal(Long taskId, Long goalId) {
        taskRepository.findById(taskId).ifPresent(task -> {
            task.setGoalId(goalId);
            taskRepository.update(task);
        });
    }

    public record GoalEditData(List<Task> allTasks, Set<Long> linkedTaskIds) {}
}
