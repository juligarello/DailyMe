package app.controller;

import app.concurrent.Background;
import core.model.Task;
import core.repository.TaskCompletionLogRepository;
import core.repository.TaskRepository;
import infrastructure.persistence.JdbcTaskCompletionLogRepository;
import infrastructure.persistence.JdbcTaskRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Conecta la sección de tasks con core/infrastructure. No conoce ningún Node de JavaFX:
 * solo pide y persiste datos, y entrega los resultados por callback (ya en el hilo de UI,
 * porque delega en Background).
 */
public class TaskController {

    private final TaskRepository taskRepository = new JdbcTaskRepository();
    private final TaskCompletionLogRepository completionRepository = new JdbcTaskCompletionLogRepository();

    public void loadTasks(Consumer<List<Task>> onSuccess, Consumer<Throwable> onError) {
        Background.supply(taskRepository::findAll, onSuccess, onError);
    }

    public void createTask(String name, Runnable onSuccess, Consumer<Throwable> onError) {
        Background.run(() -> {
            Task task = new Task();
            task.setName(name);
            task.setActive(true);
            taskRepository.insert(task);
        }, onSuccess, onError);
    }

    public void renameTask(Task task, String newName, Runnable onSuccess, Consumer<Throwable> onError) {
        Background.run(() -> {
            task.setName(newName);
            taskRepository.update(task);
        }, onSuccess, onError);
    }

    public void setActive(Task task, boolean active, Runnable onSuccess, Consumer<Throwable> onError) {
        Background.run(() -> {
            task.setActive(active);
            taskRepository.update(task);
        }, onSuccess, onError);
    }

    public void deleteTask(Task task, Runnable onSuccess, Consumer<Throwable> onError) {
        Background.run(() -> taskRepository.deleteById(task.getId()), onSuccess, onError);
    }

    public void loadCompletions(List<Task> tasks, LocalDate from, LocalDate to, Consumer<Map<Long, Set<LocalDate>>> onSuccess, Consumer<Throwable> onError) {
        Background.supply(() -> fetchCompletions(tasks, from, to), onSuccess, onError);
    }

    public void setCompletion(Long taskId, LocalDate date, boolean completed, Runnable onSuccess, Consumer<Throwable> onError) {
        Background.run(() -> {
            if(completed) {
                completionRepository.markCompleted(taskId, date);
            }   else    {
                completionRepository.unmarkCompleted(taskId, date);
            }
        }, onSuccess, onError);
    }

// ------------------------------------------------------------------------------------------------------------------------------------------------------

    private Map<Long, Set<LocalDate>> fetchCompletions(List<Task> tasks, LocalDate from, LocalDate to) {
        Map<Long, Set<LocalDate>> data = new HashMap<>();

        for(Task task : tasks) {
            Set<LocalDate> dates = completionRepository.findCompletionDates(task.getId()).stream()
                    .filter(date -> !date.isBefore(from) && !date.isAfter(to))
                    .collect(Collectors.toSet());

            data.put(task.getId(), dates);
        }

        return data;
    }
}
