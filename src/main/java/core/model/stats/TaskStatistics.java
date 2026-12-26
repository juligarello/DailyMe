package core.model.stats;

import java.time.LocalDate;

public final class TaskStatistics {

    private final float completionPercentage;
    private final float monthlyAverage;
    private final float yearlyAverage;
    private final LocalDate lastCompletionDate;

    public TaskStatistics(float completionPercentage, float monthlyAverage, float yearlyAverage, LocalDate lastCompletionDate) {
        this.completionPercentage = completionPercentage;
        this.monthlyAverage = monthlyAverage;
        this.yearlyAverage = yearlyAverage;
        this.lastCompletionDate = lastCompletionDate;
    }

    public float getCompletionPercentage() {
        return completionPercentage;
    }

    public float getMonthlyAverage() {
        return monthlyAverage;
    }

    public float getYearlyAverage() {
        return yearlyAverage;
    }

    public LocalDate getLastCompletionDate() {
        return lastCompletionDate;
    }

    public long daysSinceLastCompletion() {
        if(lastCompletionDate == null)
            return -1;

        return java.time.temporal.ChronoUnit.DAYS.between(lastCompletionDate, LocalDate.now());
    }

    public String toString() {
        return "TaskStatistics {completion=" + completionPercentage + "%, month=" + monthlyAverage + "%}";
    }
}