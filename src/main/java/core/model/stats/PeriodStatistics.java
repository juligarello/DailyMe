package core.model.stats;

import java.util.List;

public record PeriodStatistics(List<TaskStatistics> tasks) {

    public int completedDays() {
        int total = 0;
        for(TaskStatistics statistics : tasks) {
            total += statistics.completedDays();
        }

        return total;
    }

    public int possibleDays() {
        int total = 0;
        for(TaskStatistics statistics : tasks) {
            total += statistics.possibleDays();
        }

        return total;
    }

    public double percentage() {
        return TaskStatistics.calculatePercentage(completedDays(), possibleDays());
    }

    public double pendingPercentage() {
        return 100 - percentage();
    }

    public double contributionOf(TaskStatistics statistics) {
        return TaskStatistics.calculatePercentage(statistics.completedDays(), possibleDays());
    }

    public TaskStatistics leastCompleted() {
        TaskStatistics least = null;
        for(TaskStatistics statistics : tasks) {
            if(least == null || statistics.percentage() < least.percentage())
                least = statistics;
        }

        return least;
    }

    public TaskStatistics mostCompleted() {
        TaskStatistics most = null;
        for(TaskStatistics statistics : tasks) {
            if(most == null || statistics.percentage() > most.percentage())
                most = statistics;
        }

        return most;
    }

    public boolean allTied() {
        return tasks.size() > 1 && leastCompleted().percentage() == mostCompleted().percentage();
    }
}