package core.model;

import java.time.LocalDate;
import java.util.Objects;

public class TaskCompletionLog {

    private Long id;
    private Long taskId;
    private LocalDate completedOn;

    public TaskCompletionLog() {}

    public TaskCompletionLog(Long id, Long taskId, LocalDate completedOn) {
        this.id = id;
        this.taskId = taskId;
        this.completedOn = completedOn;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public LocalDate getCompletedOn() {
        return completedOn;
    }

    public void setCompletedOn(LocalDate completedOn) {
        this.completedOn = completedOn;
    }

    public boolean equals(Object o) {
        if(this == o)
            return true;
        if(!(o instanceof TaskCompletionLog))
            return false;

        TaskCompletionLog that = (TaskCompletionLog) o;
        return Objects.equals(id, that.id);
    }

    public int hashCode() {
        return Objects.hash(id);
    }

    public String toString() {
        return "TaskCompletionLog {taskId=" + taskId + ", completedOn=" + completedOn + '}';
    }
}