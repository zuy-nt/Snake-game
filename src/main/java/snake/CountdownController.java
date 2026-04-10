package snake;

import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class CountdownController {

    @FXML private StackPane countdownPane;
    @FXML private Label countdownLabel;

    private Timeline countdownTimeline;
    private SoundManager soundManager;

    @FXML
    public void initialize() {
        System.out.println("[DEBUG] CountdownController.initialize() called");
        startCountdown();
    }

    public void setSoundManager(SoundManager soundManager) {
        this.soundManager = soundManager;
    }

    private void startCountdown() {
        System.out.println("[DEBUG] CountdownController.startCountdown() called");
        countdownTimeline = new Timeline();

        String[] countdownTexts = {"3", "2", "1", "GO!"};
        int delay = 0;

        for (int i = 0; i < countdownTexts.length; i++) {
            final String text = countdownTexts[i];
            final boolean isLast = (i == countdownTexts.length - 1);
            final int stepNumber = i + 1;

            KeyFrame keyFrame = new KeyFrame(
                Duration.seconds(delay),
                event -> {
                    System.out.println("[DEBUG] Countdown step: " + text);
                    countdownLabel.setText(text);
                    animateCountdownLabel(isLast);
                }
            );
            countdownTimeline.getKeyFrames().add(keyFrame);
            delay++;
        }

        KeyFrame finishFrame = new KeyFrame(
            Duration.seconds(delay),
            event -> {
                System.out.println("[DEBUG] Countdown finished, transitioning to game");
                transitionToGame();
            }
        );
        countdownTimeline.getKeyFrames().add(finishFrame);

        System.out.println("[DEBUG] Starting countdown timeline");
        countdownTimeline.play();
    }

    private void animateCountdownLabel(boolean isGo) {
        countdownLabel.setScaleX(0.5);
        countdownLabel.setScaleY(0.5);
        countdownLabel.setOpacity(0.5);

        if (isGo) {
            countdownLabel.setStyle("-fx-font-size: 8em; -fx-font-family: Arial; -fx-font-weight: bold; -fx-text-fill: #00FF00;");
        } else {
            countdownLabel.setStyle("-fx-font-size: 8em; -fx-font-family: Arial; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
        }

        ScaleTransition scaleUp = new ScaleTransition(Duration.seconds(0.3), countdownLabel);
        scaleUp.setFromX(0.5);
        scaleUp.setFromY(0.5);
        scaleUp.setToX(1.2);
        scaleUp.setToY(1.2);

        ScaleTransition scaleDown = new ScaleTransition(Duration.seconds(0.2), countdownLabel);
        scaleDown.setFromX(1.2);
        scaleDown.setFromY(1.2);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(Duration.seconds(0.2), countdownLabel);
        fadeIn.setFromValue(0.5);
        fadeIn.setToValue(1.0);

        javafx.animation.SequentialTransition sequence = new javafx.animation.SequentialTransition(scaleUp, scaleDown);
        sequence.play();
        fadeIn.play();
    }

    private void transitionToGame() {
        System.out.println("[DEBUG] CountdownController.transitionToGame() called");
        Main.showGame();
    }

    public void cleanup() {
        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }
    }
}
