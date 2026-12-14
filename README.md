# PomodoroFX

A minimalistic, polished Pomodoro timer built with JavaFX.

## Features

- **Focus / Short Break / Long Break** modes (25 / 5 / 15 minutes by default)
- Automatic cycle: 4 focus sessions, then a long break
- Smooth circular progress ring and subtle mode/interaction animations
- Keyboard shortcuts for fast, distraction-free use
- Clean, calm UI that shifts accent color by mode

## Requirements

- **JDK 17+** (installed and on `PATH`, or `JAVA_HOME` set)
- **Maven 3.9+**

> Note: This environment did not have Java/Maven on `PATH` when the project was created, so make sure they are installed locally before running.

## Run

```bash
mvn clean javafx:run
```

## Controls

- **Start / Pause** button (or `Space`)
- **Reset** (`R`)
- **Skip** (`N`) to jump to the next session
- **Mode switch**: click Focus / Short break / Long break, or press `1` / `2` / `3`
  - Mode switching is disabled while the timer is running (pause first) to avoid accidental resets.

## Project structure

```text
pom.xml
src/main/java/com/pomodorofx/
  Launcher.java
  App.java
  PomodoroView.java
  model/TimerMode.java
  timer/PomodoroTimer.java
  ui/ProgressRing.java
src/main/resources/styles/app.css
```

## Notes

- The timer is based on wall-clock time (`System.nanoTime()`), so it stays accurate even if UI ticks are delayed.
- The UI is intentionally minimal: no accounts, no clutter, just the timer.
