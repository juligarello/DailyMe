package core.model.stats;

import core.model.Task;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class ProgressCalculator {

    private final List<Task> activeTasks = new ArrayList<>();
    private final Map<Long, Set<LocalDate>> completions;
    private final LocalDate today;

    public ProgressCalculator(List<Task> tasks, Map<Long, Set<LocalDate>> completions, LocalDate today) {
        this.completions = completions;
        this.today = today;

        for(int i = tasks.size() - 1; i >= 0; i--) {
            if(tasks.get(i).isActive())
                activeTasks.add(tasks.get(i));
        }
    }

    public int activeCount() {
        return activeTasks.size();
    }

    public Optional<LocalDate> firstDay() {
        LocalDate first = null;
        for(Task task : activeTasks) {
            LocalDate start = startOf(task);
            if(first == null || start.isBefore(first))
                first = start;
        }

        return Optional.ofNullable(first);
    }

    public PeriodStatistics between(LocalDate from, LocalDate to) {
        LocalDate end = to.isAfter(today) ? today : to;
        List<TaskStatistics> result = new ArrayList<>();

        for(Task task : activeTasks) {
            LocalDate start = latest(from, startOf(task));
            if(start.isAfter(end))
                continue;

            result.add(new TaskStatistics(task, countCompletedDays(task, start, end), countDays(start, end)));
        }

        return new PeriodStatistics(List.copyOf(result));
    }

    private int countDays(LocalDate start, LocalDate end) {
        return (int) ChronoUnit.DAYS.between(start, end) + 1;
    }

    private int countCompletedDays(Task task, LocalDate start, LocalDate end) {
        int total = 0;
        for(LocalDate date : datesOf(task)) {
            if(!date.isBefore(start) && !date.isAfter(end))
                total++;
        }

        return total;
    }

    private LocalDate latest(LocalDate first, LocalDate second) {
        return first.isAfter(second) ? first : second;
    }

    private Set<LocalDate> datesOf(Task task) {
        return completions.getOrDefault(task.getId(), Set.of());
    }

    private LocalDate startOf(Task task) {
        LocalDate start = task.getCreatedAt() != null ? task.getCreatedAt().toLocalDate() : today;
        for(LocalDate date : datesOf(task)) {
            if(date.isBefore(start))
                start = date;
        }

        return start;
    }
}