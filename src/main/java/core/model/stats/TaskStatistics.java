package core.model.stats;

import core.model.Task;

public record TaskStatistics(Task task, int completedDays, int possibleDays) {

    public double percentage() {
        return calculatePercentage(completedDays, possibleDays);
    }

    public static double calculatePercentage(int completedDays, int possibleDays) {
        if(possibleDays == 0)
            return 0;

        return completedDays * 100.0 / possibleDays;
    }
}