<h1 align="center">DailyMe</h1>

<p align="center">
  <em>Order day by day.</em>
</p>

<p align="center">
  <img alt="License MIT" src="https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge&logo=opensourceinitiative&logoColor=white">
  <img alt="Java" src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="JavaFX" src="https://img.shields.io/badge/JavaFX-FF0000?style=for-the-badge&logo=java&logoColor=white">
  <img alt="SQLite" src="https://img.shields.io/badge/SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white">
  <img alt="Maven" src="https://img.shields.io/badge/Apache_Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white">
</p>

# What is it about?

**DailyMe** is an executable application developed in **Java** and **JavaFX** whose purpose is to help users organize their daily lives by tracking tasks, goals, and important events.

The application allows users to record daily activities, keep track of their completion percentage, and generate monthly and yearly progress statistics, helping them maintain habits and achieve their goals in an organized way.

# What problem does it solve?

Many times, we manage our tasks and goals in an improvised way, making it difficult to stay consistent and see the progress we have made.

DailyMe aims to provide a simple tool to:

- Organize daily tasks.
- Track personal progress.
- Stay motivated through statistics and completion streaks.
- Plan future goals and events using a calendar.

# Preview

<p align="center">
  <img src="src/main/resources/images/example-image-5.png" alt="Vista principal" width="100%">
</p>
<p align="center">
  <img src="src/main/resources/images/example-image-1.png" alt="Captura 1" width="24%">
  <img src="src/main/resources/images/example-image-2.png" alt="Captura 2" width="24%">
  <img src="src/main/resources/images/example-image-3.png" alt="Captura 3" width="24%">
  <img src="src/main/resources/images/example-image-4.png" alt="Captura 4" width="24%">
</p>

# Getting started

Requirements: **JDK 21+** and **Maven 3.9+**. No database server or credentials are needed.

```bash
git clone https://github.com/juligarello/DailyMe
cd dailyMe
mvn verify      # checks the tools, downloads dependencies and runs the tests
mvn javafx:run  # starts the app and creates the database on first launch
```

# Version 1.0

- Task Management
- Statistics
- Goals
- Calendar
- Reminder system.

# Future Features

The following features will be added in future versions:

- Streaks
- Categories to organize tasks.
- Advanced statistics.
- Application settings.
- Ligth mode.
- Data export.
- Personal notes.
- Interface customization.
- Notification system.

---

## License

This project is distributed under the [MIT](./LICENSE) License.

## Third-party assets

- **Mona Sans** font, licensed under the [SIL Open Font License 1.1](src/main/resources/fonts/MonaSans-OFL.md).