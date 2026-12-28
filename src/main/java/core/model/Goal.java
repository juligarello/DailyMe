package core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Goal {

    private Long id;
    private String title;
    private LocalDate startDate;
    private LocalDate deadline;
    private LocalDateTime createdAt;

    public Goal() {}

    public Goal(Long id, String title, LocalDate startDate, LocalDate deadline, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.startDate = startDate;
        this.deadline = deadline;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(deadline);
    }

    public long daysLeft(LocalDate date) {
        return ChronoUnit.DAYS.between(date, deadline);
    }

    public boolean equals(Object o) {
        if(this == o)
            return true;
        if(!(o instanceof Goal))
            return false;

        Goal goal = (Goal) o;
        return Objects.equals(id, goal.id);
    }

    public int hashCode() {
        return Objects.hash(id);
    }

    public String toString() {
        return "Goal {id=" + id + ", title='" + title + "', deadline=" + deadline + '}';
    }
}