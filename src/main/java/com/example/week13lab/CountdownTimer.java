package com.example.week13lab;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private TextField minutesField;
    private Label timeLabel;
    private Label errorLabel;

    private Timeline timeline;
    private int remainingSeconds = 0;

    private boolean isRunning = false;

    @Override
    public void start(Stage stage) {


        minutesField = new TextField();
        minutesField.setPromptText("Enter minutes");


        timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 52));

        errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");


        Button startButton = new Button("Start");
        Button pauseButton = new Button("Pause / Resume");
        Button resetButton = new Button("Reset");



        startButton.setOnAction(e -> {
            String input = minutesField.getText().trim();

            try {
                int minutes = Integer.parseInt(input);

                if (minutes <= 0) {
                    errorLabel.setText("Enter a number > 0");
                    return;
                }

                errorLabel.setText("");

                remainingSeconds = minutes * 60;
                updateLabel();

                startTimeline();

            } catch (NumberFormatException ex) {
                errorLabel.setText("Invalid number!");
            }
        });

        pauseButton.setOnAction(e -> {
            if (timeline == null) return;

            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
                isRunning = false;
            } else {
                timeline.play();
                isRunning = true;
            }
        });

        resetButton.setOnAction(e -> {
            if (timeline != null) {
                timeline.stop();
            }

            remainingSeconds = 0;
            isRunning = false;

            timeLabel.setText("00:00");
            timeLabel.setStyle("");

            errorLabel.setText("");
        });

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                minutesField,
                timeLabel,
                startButton,
                pauseButton,
                resetButton,
                errorLabel
        );

        Scene scene = new Scene(root, 340, 260);
        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();
    }

    private void startTimeline() {

        if (timeline != null) {
            timeline.stop();
        }

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {

            if (remainingSeconds > 0) {
                remainingSeconds--;
                updateLabel();
            }

            if (remainingSeconds == 0) {
                timeline.stop();
                timeUpEffect();
            }

        }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        isRunning = true;
    }

    private void updateLabel() {
        int min = remainingSeconds / 60;
        int sec = remainingSeconds % 60;

        timeLabel.setText(String.format("%02d:%02d", min, sec));
    }

    private void timeUpEffect() {

        timeLabel.setStyle("-fx-text-fill: red;");

        FadeTransition fade = new FadeTransition(Duration.seconds(0.5), timeLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.1);
        fade.setAutoReverse(true);
        fade.setCycleCount(FadeTransition.INDEFINITE);
        fade.play();
    }


}
