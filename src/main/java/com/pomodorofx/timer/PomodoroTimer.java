package com.pomodorofx.timer;

import com.pomodorofx.model.TimerMode;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.util.Duration;

import java.util.function.Consumer;

public class PomodoroTimer {
    public static final int SESSIONS_BEFORE_LONG_BREAK = 4;

    private final ObjectProperty<TimerMode> mode = new SimpleObjectProperty<>(TimerMode.FOCUS);
    private final BooleanProperty running = new SimpleBooleanProperty(false);
    private final IntegerProperty completedFocusSessions = new SimpleIntegerProperty(0);
    private final DoubleProperty progress = new SimpleDoubleProperty(0.0); // 0..1
    private final StringProperty timeText = new SimpleStringProperty("25:00");
    private final IntegerProperty remainingSeconds = new SimpleIntegerProperty((int) TimerMode.FOCUS.getDefaultDuration().toSeconds());

    private final Timeline ticker;

    private long totalSeconds = TimerMode.FOCUS.getDefaultDuration().toSeconds();
    private long endNanoTime = 0L;
    private long remainingNanos = totalSeconds * 1_000_000_000L;
    private boolean completionNotified = false;

    private Consumer<TimerMode> onCompleted;

    public PomodoroTimer() {
        ticker = new Timeline(new KeyFrame(Duration.millis(100), e -> tick()));
        ticker.setCycleCount(Animation.INDEFINITE);
        syncFromRemaining();
    }

    public void start() {
        if (running.get()) {
            return;
        }
        completionNotified = false;
        endNanoTime = System.nanoTime() + remainingNanos;
        running.set(true);
        ticker.playFromStart();
        tick();
    }

    public void pause() {
        if (!running.get()) {
            return;
        }
        updateRemainingFromClock();
        running.set(false);
        ticker.stop();
        syncFromRemaining();
    }

    public void toggleStartPause() {
        if (running.get()) {
            pause();
        } else {
            start();
        }
    }

    public void reset() {
        running.set(false);
        ticker.stop();
        remainingNanos = mode.get().getDefaultDuration().toSeconds() * 1_000_000_000L;
        completionNotified = false;
        syncFromRemaining();
    }

    public void skip() {
        boolean wasRunning = running.get();
        running.set(false);
        ticker.stop();
        handleCompletion(wasRunning);
    }

    public void selectMode(TimerMode newMode) {
        selectMode(newMode, false);
    }

    /**
     * Switches mode. If a session is running and {@code force} is false, the switch is ignored
     * to avoid accidental loss of progress. When {@code force} is true, the timer resets to the
     * selected mode.
     */
    public void selectMode(TimerMode newMode, boolean force) {
        if (newMode == null || newMode == mode.get()) {
            return;
        }
        if (running.get() && !force) {
            return;
        }
        running.set(false);
        ticker.stop();
        mode.set(newMode);
        totalSeconds = newMode.getDefaultDuration().toSeconds();
        remainingNanos = totalSeconds * 1_000_000_000L;
        completionNotified = false;
        syncFromRemaining();
    }

    private void tick() {
        if (!running.get()) {
            return;
        }
        updateRemainingFromClock();
        if (remainingNanos <= 0) {
            remainingNanos = 0;
            syncFromRemaining();
            running.set(false);
            ticker.stop();
            handleCompletion(true);
            return;
        }
        syncFromRemaining();
    }

    private void updateRemainingFromClock() {
        remainingNanos = Math.max(0, endNanoTime - System.nanoTime());
    }

    private void handleCompletion(boolean shouldNotify) {
        if (completionNotified) {
            return;
        }
        completionNotified = true;

        TimerMode finishedMode = mode.get();
        if (finishedMode == TimerMode.FOCUS) {
            int nextCount = completedFocusSessions.get() + 1;
            completedFocusSessions.set(nextCount);
            if (nextCount % SESSIONS_BEFORE_LONG_BREAK == 0) {
                switchToMode(TimerMode.LONG_BREAK);
            } else {
                switchToMode(TimerMode.SHORT_BREAK);
            }
        } else {
            if (finishedMode == TimerMode.LONG_BREAK) {
                completedFocusSessions.set(0);
            }
            switchToMode(TimerMode.FOCUS);
        }

        if (shouldNotify && onCompleted != null) {
            onCompleted.accept(finishedMode);
        }
    }

    private void switchToMode(TimerMode newMode) {
        mode.set(newMode);
        totalSeconds = newMode.getDefaultDuration().toSeconds();
        remainingNanos = totalSeconds * 1_000_000_000L;
        completionNotified = false;
        syncFromRemaining();
    }

    private void syncFromRemaining() {
        long secs = (long) Math.ceil(remainingNanos / 1_000_000_000.0);
        if (secs < 0) {
            secs = 0;
        }
        remainingSeconds.set((int) secs);
        timeText.set(formatSeconds(secs));

        double totalNanos = (double) totalSeconds * 1_000_000_000L;
        double p = totalNanos <= 0 ? 0.0 : (totalNanos - remainingNanos) / totalNanos;
        progress.set(clamp(p, 0.0, 1.0));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String formatSeconds(long totalSecs) {
        long minutes = totalSecs / 60;
        long seconds = totalSecs % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public ReadOnlyObjectProperty<TimerMode> modeProperty() {
        return mode;
    }

    public TimerMode getMode() {
        return mode.get();
    }

    public ReadOnlyBooleanProperty runningProperty() {
        return running;
    }

    public boolean isRunning() {
        return running.get();
    }

    public ReadOnlyIntegerProperty completedFocusSessionsProperty() {
        return completedFocusSessions;
    }

    public int getCompletedFocusSessions() {
        return completedFocusSessions.get();
    }

    public ReadOnlyDoubleProperty progressProperty() {
        return progress;
    }

    public double getProgress() {
        return progress.get();
    }

    public StringProperty timeTextProperty() {
        return timeText;
    }

    public String getTimeText() {
        return timeText.get();
    }

    public ReadOnlyIntegerProperty remainingSecondsProperty() {
        return remainingSeconds;
    }

    public void setOnCompleted(Consumer<TimerMode> onCompleted) {
        this.onCompleted = onCompleted;
    }
}
