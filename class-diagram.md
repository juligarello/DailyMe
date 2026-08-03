```mermaid
classDiagram

  class Task {
    -Long id
    -String name
    -boolean completed
    -LocalDate createdAt
    +markAsCompleted()
  }

  class Goal {
    -Long id
    -String title
    -LocalDate startDate
    -LocalDate deadline
    +progressPercentage() float
  }

  class Milestone {
    -Long id
    -String title
    -LocalDate date
    -String description
  }

  class Streak {
    -int currentStreak
    -int longestStreak
    -LocalDate lastCompletionDate
    +isActive() boolean
  }

  class TaskStatistics {
    <<computed, non-persisted>>
    -float completionPercentage
    -float monthlyAverage
    -float yearlyAverage
  }

  class CalendarService {
    +createMilestone()
    +deleteMilestone()
    +countdownTo(Milestone) int
  }

  Goal "1" --> "*" Task : groups
  Task "1" --> "1" Streak : generates
  Task "1" --> "1" TaskStatistics : calculates
  CalendarService "1" --> "*" Milestone : manages
  CalendarService "1" --> "*" Goal : plans