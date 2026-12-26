# Diagrama de clases – DailyMe

```mermaid
classDiagram

  class Task {
    -Long id
    -String name
    -boolean active
    -LocalDateTime createdAt
  }

  class Goal {
    -Long id
    -String title
    -LocalDate startDate
    -LocalDate deadline
  }

  class Milestone {
    -Long id
    -String title
    -String description
    -LocalDate eventDate
  }

  class TaskCompletionLog {
    -Long id
    -Long taskId
    -LocalDate completedOn
  }

  class Streak {
    <<computed, no persistida>>
    -int currentStreak
    -int longestStreak
    -LocalDate lastCompletionDate
  }

  class TaskStatistics {
    <<computed, no persistida>>
    -float completionPercentage
    -float monthlyAverage
    -float yearlyAverage
  }

  Goal "1" --> "*" Task : agrupa
  Task "1" --> "*" TaskCompletionLog : registra
  TaskCompletionLog ..> Streak : calcula
  TaskCompletionLog ..> TaskStatistics : calcula
```