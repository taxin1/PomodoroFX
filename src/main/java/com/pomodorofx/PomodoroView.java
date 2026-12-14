package com.pomodorofx;

import com.pomodorofx.model.TimerMode;
import com.pomodorofx.timer.PomodoroTimer;
import com.pomodorofx.ui.ProgressRing;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class PomodoroView {
    private final PomodoroTimer timer = new PomodoroTimer();

    private final StackPane root = new StackPane();
    private final VBox card = new VBox(24);
    private final Label modeLabel = new Label();
    private final Label statusLabel = new Label();
    private final Label timeLabel = new Label();
    private final Label hintLabel = new Label();

    private final ToggleButton focusBtn = new ToggleButton("Focus");
    private final ToggleButton shortBreakBtn = new ToggleButton("Short break");
    private final ToggleButton longBreakBtn = new ToggleButton("Long break");
    private final ToggleGroup modeGroup = new ToggleGroup();

    private final Button startPauseBtn = new Button("Start");
    private final Button resetBtn = new Button("Reset");
    private final Button skipBtn = new Button("Skip");

    private final ProgressRing progressRing = new ProgressRing();
    private final HBox dotsBox = new HBox(10);
    private final List<Circle> sessionDots = new ArrayList<>();

    private ParallelTransition modeTransition;

    public PomodoroView() {
        buildUI();
        bindState();
        applyModeClass(timer.getMode());
        updateSessionDots(timer.getCompletedFocusSessions());
        updateStartPauseLabel(timer.isRunning());
        updateStatusLabel();
    }

    public StackPane getRoot() {
        return root;
    }

    private void buildUI() {
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(28));

        card.getStyleClass().add("card");
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(32, 32, 28, 32));
        card.setMaxWidth(460);
        card.setMinWidth(360);

        Label eyebrow = new Label("POMODORO");
        eyebrow.getStyleClass().add("eyebrow");

        modeLabel.getStyleClass().add("mode-label");
        statusLabel.getStyleClass().add("status-label");

        VBox header = new VBox(6, eyebrow, modeLabel, statusLabel);
        header.setAlignment(Pos.CENTER);

        configureModeToggle(focusBtn, TimerMode.FOCUS);
        configureModeToggle(shortBreakBtn, TimerMode.SHORT_BREAK);
        configureModeToggle(longBreakBtn, TimerMode.LONG_BREAK);

        HBox modeSwitch = new HBox(8, focusBtn, shortBreakBtn, longBreakBtn);
        modeSwitch.setAlignment(Pos.CENTER);
        modeSwitch.getStyleClass().add("mode-switch");

        timeLabel.getStyleClass().add("time-label");
        timeLabel.setText(timer.getTimeText());
        progressRing.setProgress(timer.getProgress());
        progressRing.bindCenter(timeLabel);

        StackPane timerArea = new StackPane(progressRing);
        timerArea.setAlignment(Pos.CENTER);
        timerArea.getStyleClass().add("timer-area");

        dotsBox.setAlignment(Pos.CENTER);
        dotsBox.getStyleClass().add("dots-box");
        for (int i = 0; i < PomodoroTimer.SESSIONS_BEFORE_LONG_BREAK; i++) {
            Circle dot = new Circle(5);
            dot.getStyleClass().add("session-dot");
            sessionDots.add(dot);
            dotsBox.getChildren().add(dot);
        }

        startPauseBtn.getStyleClass().addAll("primary-button");
        resetBtn.getStyleClass().addAll("ghost-button");
        skipBtn.getStyleClass().addAll("ghost-button");
        startPauseBtn.setDefaultButton(true);
        startPauseBtn.setMinWidth(140);
        resetBtn.setMinWidth(90);
        skipBtn.setMinWidth(90);

        installButtonMicroInteractions(startPauseBtn);
        installButtonMicroInteractions(resetBtn);
        installButtonMicroInteractions(skipBtn);

        startPauseBtn.setOnAction(e -> toggleStartPause());
        resetBtn.setOnAction(e -> reset());
        skipBtn.setOnAction(e -> skip());

        HBox controls = new HBox(12, resetBtn, startPauseBtn, skipBtn);
        controls.setAlignment(Pos.CENTER);
        controls.getStyleClass().add("controls");

        hintLabel.setText("Space: start/pause  •  R: reset  •  N: skip");
        hintLabel.getStyleClass().add("hint-label");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(header, modeSwitch, timerArea, dotsBox, controls, spacer, hintLabel);

        // soft ambient shadow
        card.setEffect(new DropShadow(30, Color.rgb(0, 0, 0, 0.10)));

        root.getChildren().add(card);
    }

    private void configureModeToggle(ToggleButton button, TimerMode mode) {
        button.setToggleGroup(modeGroup);
        button.getStyleClass().add("mode-toggle");
        button.setMinWidth(110);
        button.setFocusTraversable(false);
        button.setUserData(mode);
        button.setOnAction(e -> {
            if (button.isSelected()) {
                selectMode(mode);
            } else {
                // Prevent deselecting the active mode.
                syncModeToggle(timer.getMode());
            }
        });
    }

    private void bindState() {
        timeLabel.textProperty().bind(timer.timeTextProperty());
        progressRing.progressProperty().bind(timer.progressProperty());

        timer.modeProperty().addListener((obs, oldMode, newMode) -> {
            applyModeClass(newMode);
            syncModeToggle(newMode);
            updateModeLabel(newMode);
            updateStatusLabel();
            updateSessionDots(timer.getCompletedFocusSessions());
            animateModeChange();
        });

        timer.runningProperty().addListener((obs, wasRunning, isRunning) -> {
            updateStartPauseLabel(isRunning);
            updateStatusLabel();
            animateRunningState(isRunning);
        });

        timer.completedFocusSessionsProperty().addListener((obs, oldV, newV) -> updateSessionDots(newV.intValue()));

        timer.setOnCompleted(finishedMode -> playCompletionPulse());

        // Initialize labels dependent on mode.
        updateModeLabel(timer.getMode());
        syncModeToggle(timer.getMode());
    }

    private void updateModeLabel(TimerMode mode) {
        modeLabel.setText(mode.getDisplayName());
    }

    private void updateStartPauseLabel(boolean running) {
        startPauseBtn.setText(running ? "Pause" : "Start");
    }

    private void updateStatusLabel() {
        if (timer.isRunning()) {
            statusLabel.setText("In progress — stay with it.");
        } else {
            // Distinguish paused vs ready.
            boolean atStart = timer.getTimeText().equals(formatModeDuration(timer.getMode()));
            if (atStart) {
                statusLabel.setText("Ready when you are.");
            } else {
                statusLabel.setText("Paused. Take a breath.");
            }
        }
    }

    private String formatModeDuration(TimerMode mode) {
        long total = mode.getDefaultDuration().toSeconds();
        long minutes = total / 60;
        long seconds = total % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void updateSessionDots(int completedFocusSessions) {
        int completedInCycle = completedFocusSessions % PomodoroTimer.SESSIONS_BEFORE_LONG_BREAK;
        // After the 4th focus session, show a full cycle while on long break.
        if (completedInCycle == 0 && completedFocusSessions > 0 && timer.getMode() == TimerMode.LONG_BREAK) {
            completedInCycle = PomodoroTimer.SESSIONS_BEFORE_LONG_BREAK;
        }
        for (int i = 0; i < sessionDots.size(); i++) {
            Circle dot = sessionDots.get(i);
            dot.getStyleClass().removeAll("session-dot-filled", "session-dot-current");
            if (i < completedInCycle) {
                dot.getStyleClass().add("session-dot-filled");
            } else if (i == completedInCycle && timer.getMode() == TimerMode.FOCUS) {
                dot.getStyleClass().add("session-dot-current");
            }
        }
    }

    private void syncModeToggle(TimerMode mode) {
        ToggleButton target = switch (mode) {
            case FOCUS -> focusBtn;
            case SHORT_BREAK -> shortBreakBtn;
            case LONG_BREAK -> longBreakBtn;
        };
        if (modeGroup.getSelectedToggle() != target) {
            modeGroup.selectToggle(target);
        }
    }

    private void applyModeClass(TimerMode mode) {
        root.getStyleClass().removeAll("mode-focus", "mode-short-break", "mode-long-break");
        root.getStyleClass().add("mode-" + mode.getCssClass());
    }

    public void toggleStartPause() {
        timer.toggleStartPause();
        pulseNode(startPauseBtn, 1.0, 0.97, 120);
    }

    public void reset() {
        timer.reset();
        updateSessionDots(timer.getCompletedFocusSessions());
        playSubtleSettle();
    }

    public void skip() {
        timer.skip();
    }

    public void selectMode(TimerMode mode) {
        if (mode == timer.getMode()) {
            syncModeToggle(mode);
            return;
        }
        // Simple guard: don't switch while running to avoid accidental loss.
        // (Keyboard/mouse both go through here.)
        if (timer.isRunning()) {
            // Nudge the UI back to current mode; keep it calm/minimal (no dialog).
            syncModeToggle(timer.getMode());
            showStatusHint("Pause to switch modes.");
            return;
        }
        timer.selectMode(mode);
    }

    private void showStatusHint(String message) {
        statusLabel.setText(message);
        FadeTransition fade = new FadeTransition(Duration.millis(180), statusLabel);
        fade.setFromValue(0.6);
        fade.setToValue(1.0);
        fade.play();
        PauseTransition restore = new PauseTransition(Duration.seconds(1.6));
        restore.setOnFinished(e -> {
            if (statusLabel.getText().equals(message)) {
                updateStatusLabel();
            }
        });
        restore.play();
    }

    private void animateModeChange() {
        if (modeTransition != null) {
            modeTransition.stop();
        }
        // Subtle fade + slide on the timer area and header for a polished mode change.
        FadeTransition fade = new FadeTransition(Duration.millis(260), progressRing);
        fade.setFromValue(0.65);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(260), progressRing);
        slide.setFromY(8);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition labelFade = new FadeTransition(Duration.millis(220), modeLabel);
        labelFade.setFromValue(0.5);
        labelFade.setToValue(1.0);

        modeTransition = new ParallelTransition(fade, slide, labelFade);
        modeTransition.play();
    }

    private void animateRunningState(boolean running) {
        // Subtle cue: when paused, slightly soften the time; when running, make it crisp.
        ScaleTransition scale = new ScaleTransition(Duration.millis(180), timeLabel);
        scale.setToX(running ? 1.0 : 0.985);
        scale.setToY(running ? 1.0 : 0.985);
        scale.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition fade = new FadeTransition(Duration.millis(180), timeLabel);
        fade.setToValue(running ? 1.0 : 0.82);
        fade.setInterpolator(Interpolator.EASE_OUT);

        new ParallelTransition(scale, fade).play();
    }

    private void playCompletionPulse() {
        Circle halo = progressRing.getHalo();
        halo.setOpacity(0.0);
        halo.setScaleX(0.92);
        halo.setScaleY(0.92);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(180), halo);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(0.35);

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(520), halo);
        scaleUp.setFromX(0.92);
        scaleUp.setFromY(0.92);
        scaleUp.setToX(1.08);
        scaleUp.setToY(1.08);
        scaleUp.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(420), halo);
        fadeOut.setFromValue(0.35);
        fadeOut.setToValue(0.0);
        fadeOut.setDelay(Duration.millis(120));

        ParallelTransition pulse = new ParallelTransition(scaleUp, fadeOut);
        pulse.setOnFinished(e -> {
            halo.setOpacity(0.0);
            halo.setScaleX(1.0);
            halo.setScaleY(1.0);
        });
        fadeIn.play();
        pulse.play();

        // Also give the card a tiny settle to mark completion without being loud.
        playSubtleSettle();
    }

    private void playSubtleSettle() {
        ScaleTransition st = new ScaleTransition(Duration.millis(140), card);
        st.setFromX(1.0);
        st.setFromY(1.0);
        st.setToX(0.997);
        st.setToY(0.997);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.setInterpolator(Interpolator.EASE_OUT);
        st.play();
    }

    private void pulseNode(javafx.scene.Node node, double from, double to, int ms) {
        ScaleTransition st = new ScaleTransition(Duration.millis(ms), node);
        st.setFromX(from);
        st.setFromY(from);
        st.setToX(to);
        st.setToY(to);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.setInterpolator(Interpolator.EASE_OUT);
        st.play();
    }

    private void installButtonMicroInteractions(Button button) {
        button.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_ENTERED, e -> {
            animateButtonScale(button, 1.02);
        });
        button.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_EXITED, e -> {
            animateButtonScale(button, 1.0);
        });
        button.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_PRESSED, e -> {
            animateButtonScale(button, 0.98);
        });
        button.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_RELEASED, e -> {
            animateButtonScale(button, button.isHover() ? 1.02 : 1.0);
        });
    }

    private void animateButtonScale(Button button, double target) {
        ScaleTransition st = new ScaleTransition(Duration.millis(120), button);
        st.setToX(target);
        st.setToY(target);
        st.setInterpolator(Interpolator.EASE_OUT);
        st.play();
    }
}
