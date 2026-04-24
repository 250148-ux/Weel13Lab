package org.example;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {
    private int remainingSeconds = 0;
    private Timeline timeline;

    @Override
    public void start(Stage stage) {
        TextField minutesField = new TextField();
        minutesField.setPromptText("Enter minutes");
        minutesField.setMaxWidth(150);

        Label timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Monospace", FontWeight.BOLD, 52));

        Label statusLabel = new Label();
        statusLabel.setTextFill(Color.RED);

        Button startBtn = new Button("Start");
        Button pauseBtn = new Button("Pause / Resume");
        Button resetBtn = new Button("Reset");

        pauseBtn.setDisable(true);
        resetBtn.setDisable(true);

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            remainingSeconds--;
            int mins = remainingSeconds / 60;
            int secs = remainingSeconds % 60;
            timeLabel.setText(String.format("%02d:%02d", mins, secs));

            if (remainingSeconds <= 0) {
                timeline.stop();
                timeLabel.setTextFill(Color.RED);

                FadeTransition fade = new FadeTransition(Duration.seconds(0.5), timeLabel);
                fade.setFromValue(1.0);
                fade.setToValue(0.1);
                fade.setAutoReverse(true);
                fade.setCycleCount(Animation.INDEFINITE);
                fade.play();

                pauseBtn.setDisable(true);
            }
        }));
        timeline.setCycleCount(Animation.INDEFINITE);

        startBtn.setOnAction(e -> {
            statusLabel.setText("");
            String input = minutesField.getText().trim();
            try {
                int mins = Integer.parseInt(input);
                if (mins <= 0) {
                    statusLabel.setText("Enter a number greater than 0.");
                    return;
                }
                remainingSeconds = mins * 60;
                timeLabel.setText(String.format("%02d:%02d", mins, 0));
                timeLabel.setTextFill(Color.BLACK);
                timeLabel.setOpacity(1.0);

                timeLabel.getParent().getChildrenUnmodifiable()
                        .forEach(n -> n.setOpacity(1.0));

                timeline.stop();
                timeline.play();

                pauseBtn.setDisable(false);
                resetBtn.setDisable(false);

            } catch (NumberFormatException ex) {
                statusLabel.setText("Invalid input. Enter a whole number.");
            }
        });

        pauseBtn.setOnAction(e -> {
            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
                pauseBtn.setText("Resume");
            } else {
                timeline.play();
                pauseBtn.setText("Pause / Resume");
            }
        });

        resetBtn.setOnAction(e -> {
            timeline.stop();
            remainingSeconds = 0;
            timeLabel.setText("00:00");
            timeLabel.setTextFill(Color.BLACK);
            timeLabel.setOpacity(1.0);
            pauseBtn.setText("Pause / Resume");
            pauseBtn.setDisable(true);
            resetBtn.setDisable(true);
            statusLabel.setText("");
        });

        VBox root = new VBox(16, minutesField, startBtn, timeLabel, pauseBtn, resetBtn, statusLabel);
        root.setPadding(new javafx.geometry.Insets(30));
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 340, 260);
        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();    }
}
