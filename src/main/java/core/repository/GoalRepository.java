package core.repository;

import core.model.Goal;

import java.util.List;
import java.util.Optional;

public interface GoalRepository {

    Goal insert(Goal goal);

    void update(Goal goal);

    void deleteById(Long id);

    Optional<Goal> findById(Long id);

    List<Goal> findAll();
}