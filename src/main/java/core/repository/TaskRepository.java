package core.repository;

import core.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    Task insert(Task task);

    void update(Task task);

    void deleteById(Long id);

    Optional<Task> findById(Long id);

    List<Task> findAll();

    List<Task> findByGoalId(Long goalId);
}