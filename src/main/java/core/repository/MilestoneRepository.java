package core.repository;

import core.model.Milestone;

import java.util.List;
import java.util.Optional;

public interface MilestoneRepository {

    Milestone insert(Milestone milestone);

    void update(Milestone milestone);

    void deleteById(Long id);

    Optional<Milestone> findById(Long id);

    List<Milestone> findAll();

    List<Milestone> findUpcoming();
}