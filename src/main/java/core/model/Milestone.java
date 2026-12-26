package core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Milestone {

    private Long id;
    private String title;
    private String description;
    private LocalDate eventDate;
    private LocalDateTime createdAt;

    public Milestone() {}

    public Milestone(Long id, String title, String description, LocalDate eventDate, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.eventDate = eventDate;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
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
        if(!(o instanceof Milestone))
            return false;

        Milestone milestone = (Milestone) o;
        return Objects.equals(id, milestone.id);
    }

    public int hashCode() {
        return Objects.hash(id);
    }

    public String toString() {
        return "Milestone {id=" + id + ", title='" + title + "', eventDate=" + eventDate + '}';
    }
}