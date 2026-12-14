package com.pomodorofx.ui;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;

public class ProgressRing extends StackPane {
    private static final double SIZE = 300;
    private static final double STROKE = 12;
    private static final double RADIUS = (SIZE - STROKE) / 2.0;
    private static final double CIRCUMFERENCE = 2 * Math.PI * RADIUS;

    private final DoubleProperty progress = new SimpleDoubleProperty(0.0);
    private final Circle track;
    private final Circle progressCircle;
    private final Circle halo;

    public ProgressRing() {
        getStyleClass().add("progress-ring");
        setMinSize(SIZE, SIZE);
        setPrefSize(SIZE, SIZE);
        setMaxSize(SIZE, SIZE);
        setAlignment(Pos.CENTER);

        halo = new Circle(RADIUS);
        halo.getStyleClass().add("ring-halo");
        halo.setFill(javafx.scene.paint.Color.TRANSPARENT);
        halo.setStrokeWidth(0);
        halo.setOpacity(0.0);

        track = new Circle(RADIUS);
        track.getStyleClass().add("ring-track");
        track.setFill(javafx.scene.paint.Color.TRANSPARENT);
        track.setStrokeWidth(STROKE);

        progressCircle = new Circle(RADIUS);
        progressCircle.getStyleClass().add("ring-progress");
        progressCircle.setFill(javafx.scene.paint.Color.TRANSPARENT);
        progressCircle.setStrokeWidth(STROKE);
        progressCircle.setStrokeLineCap(StrokeLineCap.ROUND);
        progressCircle.getStrokeDashArray().setAll(CIRCUMFERENCE);
        progressCircle.setStrokeDashOffset(CIRCUMFERENCE);
        progressCircle.setRotate(-90);

        progress.addListener((obs, oldV, newV) -> updateStroke());
        updateStroke();

        // Keep rendering crisp during scale animations.

        getChildren().addAll(halo, track, progressCircle);

        // Decorative center label hook (optional child added by view)
        setPickOnBounds(false);
    }

    private void updateStroke() {
        double p = clamp(progress.get(), 0.0, 1.0);
        progressCircle.setStrokeDashOffset(CIRCUMFERENCE * (1.0 - p));
    }

    public void setProgress(double value) {
        progress.set(value);
    }

    public double getProgress() {
        return progress.get();
    }

    public DoubleProperty progressProperty() {
        return progress;
    }

    public Circle getHalo() {
        return halo;
    }

    public void setCenterContent(Label label) {
        getChildren().add(label);
    }

    public void bindCenter(Label label) {
        if (!getChildren().contains(label)) {
            getChildren().add(label);
        }
        label.minWidthProperty().bind(widthProperty().multiply(0.6));
        label.alignmentProperty().set(Pos.CENTER);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
