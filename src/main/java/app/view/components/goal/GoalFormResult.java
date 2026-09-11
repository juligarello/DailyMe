package app.view.components.goal;

import java.time.LocalDate;
import java.util.Set;

/**
 * Lo que el usuario cargó en GoalFormDialog
 */
public record GoalFormResult(String title, LocalDate startDate, LocalDate deadline, Set<Long> selectedTaskIds) {}
