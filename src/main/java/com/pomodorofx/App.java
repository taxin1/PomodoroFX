package com.pomodorofx;

import com.pomodorofx.model.TimerMode;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        PomodoroView view = new PomodoroView();
        Scene scene = new Scene(view.getRoot());
        scene.getStylesheets().add(App.class.getResource("/styles/app.css").toExternalForm());

        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.SPACE) {
                view.toggleStartPause();
                event.consume();
            } else if (event.getCode() == KeyCode.R) {
                view.reset();
                event.consume();
            } else if (event.getCode() == KeyCode.N) {
                view.skip();
                event.consume();
            } else if (event.getCode() == KeyCode.DIGIT1 || event.getCode() == KeyCode.NUMPAD1) {
                view.selectMode(TimerMode.FOCUS);
                event.consume();
            } else if (event.getCode() == KeyCode.DIGIT2 || event.getCode() == KeyCode.NUMPAD2) {
                view.selectMode(TimerMode.SHORT_BREAK);
                event.consume();
            } else if (event.getCode() == KeyCode.DIGIT3 || event.getCode() == KeyCode.NUMPAD3) {
                view.selectMode(TimerMode.LONG_BREAK);
                event.consume();
            }
        });

        stage.setTitle("PomodoroFX");
        stage.setScene(scene);
        stage.show();

        // Lock minimum size to the content size so the card never gets clipped.
        view.getRoot().applyCss();
        view.getRoot().layout();
        double decoW = stage.getWidth() - scene.getWidth();
        double decoH = stage.getHeight() - scene.getHeight();
        double minW = Math.ceil(view.getRoot().prefWidth(-1) + decoW);
        double minH = Math.ceil(view.getRoot().prefHeight(-1) + decoH);
        stage.setMinWidth(minW);
        stage.setMinHeight(minH);
        if (stage.getWidth() < minW) {
            stage.setWidth(minW);
        }
        if (stage.getHeight() < minH) {
            stage.setHeight(minH);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
