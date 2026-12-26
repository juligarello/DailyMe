package core.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Task {

    private Long id;
    private String name;
    private Long goalId;
    private boolean active;
    private LocalDateTime createdAt;

    public Task() {}

    public Task(Long id, String name, Long goalId, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.goalId = goalId;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId(Long goalId) {
        this.goalId = goalId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean equals(Object o) {
        if(this == o)
            return true;
        if(!(o instanceof Task))
            return false;

        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    public int hashCode() {
        return Objects.hash(id);
    }

    public String toString() {
        return "Task {id=" + id + ", name='" + name + "', active=" + active + '}';
    }
}