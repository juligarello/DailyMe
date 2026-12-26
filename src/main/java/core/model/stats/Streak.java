package core.model.stats;

import java.time.LocalDate;

public final class Streak {

    private final int currentStreak;
    private final int longestStreak;
    private final LocalDate lastCompletionDate;

    public Streak(int currentStreak, int longestStreak, LocalDate lastCompletionDate) {
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.lastCompletionDate = lastCompletionDate;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public LocalDate getLastCompletionDate() {
        return lastCompletionDate;
    }

    public boolean isActive() {
        if(lastCompletionDate == null)
            return false;

        LocalDate today = LocalDate.now();
        return lastCompletionDate.equals(today) || lastCompletionDate.equals(today.minusDays(1));
    }

    public String toString() {
        return "Streak {current=" + currentStreak + ", longest=" + longestStreak + '}';
    }
}