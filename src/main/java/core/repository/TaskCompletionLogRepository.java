package core.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface TaskCompletionLogRepository {

    void markCompleted(Long taskId, LocalDate date);

    void unmarkCompleted(Long taskId, LocalDate date);

    List<LocalDate> findCompletionDates(Long taskId);

    Map<Long, Set<LocalDate>> findAllByTask();
}