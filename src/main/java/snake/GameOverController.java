package snake;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameOverController {

    @FXML private Label gameOverLabel;
    @FXML private Label scoreLabel;
    @FXML private Label highScoreLabel;
    @FXML private Label newHighScoreLabel;
    @FXML private Button restartButton;
    @FXML private Button menuButton;

    private Stage primaryStage;
    private SoundManager soundManager;
    private ScoreManager scoreManager;
    private Timeline blinkAnimation;
    private int finalScore;
    private boolean isNewHighScore;
    private String versusWinner;

    @FXML
    public void initialize() {
        versusWinner = null;
    }

    public void setFinalScore(int score, boolean newHighScore) {
        this.finalScore = score;
        this.isNewHighScore = newHighScore;
        updateDisplay();
        
        Platform.runLater(() -> {
            checkAndSaveHighScore(score);
        });
    }

    public void setVersusWinner(String winner) {
        this.versusWinner = winner;
        updateVersusDisplay();
    }

    private void checkAndSaveHighScore(int score) {
        System.out.println("[DEBUG] checkAndSaveHighScore called with score: " + score);
        
        DifficultyManager.GameMode mode = DifficultyManager.getInstance().getSelectedGameMode();
        System.out.println("[DEBUG] Current game mode: " + mode);
        
        LeaderboardManager leaderboardManager = LeaderboardManager.getInstance();
        
        boolean qualifies = leaderboardManager.isHighScore(mode, score);
        System.out.println("[DEBUG] Is High Score (Top 10): " + qualifies);
        
        if (qualifies) {
            System.out.println("[DEBUG] Showing custom name input dialog...");
            String name = Main.showSaveHighScoreDialog(score);
            
            if (name != null && !name.trim().isEmpty()) {
                name = name.trim();
                if (name.length() > 15) {
                    name = name.substring(0, 15);
                }
                System.out.println("[DEBUG] Player entered name: " + name);
                leaderboardManager.addScore(mode, name, score);
            } else {
                System.out.println("[DEBUG] Using default name: Player");
                leaderboardManager.addScore(mode, "Player", score);
            }
            System.out.println("[DEBUG] Score saved to leaderboard!");
        } else {
            System.out.println("[DEBUG] Score does not qualify for Top 10");
        }
    }

    private void updateDisplay() {
        if (scoreLabel != null) scoreLabel.setText("Score: " + finalScore);
        if (highScoreLabel != null) highScoreLabel.setText("High Score: " + scoreManager.getHighScore());
        if (newHighScoreLabel != null) {
            if (isNewHighScore) {
                newHighScoreLabel.setText("NEW HIGH SCORE: " + scoreManager.getHighScore() + "!");
                newHighScoreLabel.setVisible(true);
            } else {
                newHighScoreLabel.setVisible(false);
            }
        }
    }

    private void updateVersusDisplay() {
        if (gameOverLabel != null) {
            SkinManager skinManager = SkinManager.getInstance();
            
            if ("Blue".equals(versusWinner)) {
                    gameOverLabel.setText("PLAYER 1 WINS!");
                gameOverLabel.setTextFill(javafx.scene.paint.Color.web(skinManager.getSnakeBodyColor()));
            } else if ("Red".equals(versusWinner)) {
                    gameOverLabel.setText("PLAYER 2 WINS!");
                gameOverLabel.setTextFill(javafx.scene.paint.Color.web(skinManager.getSnakeBodyColorPlayer2()));
            } else if ("Draw".equals(versusWinner)) {
                gameOverLabel.setText("DRAW!");
                gameOverLabel.setTextFill(javafx.scene.paint.Color.web("#FFD700"));
            }
        }
        
        if (scoreLabel != null) scoreLabel.setVisible(false);
        if (highScoreLabel != null) highScoreLabel.setVisible(false);
        if (newHighScoreLabel != null) newHighScoreLabel.setVisible(false);
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }

    public void setupKeyboardInput() {
        if (primaryStage != null && primaryStage.getScene() != null) {
            primaryStage.getScene().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.SPACE) {
                    onRestartButtonClick();
                }
                event.consume();
            });
        }
    }
    public void setSoundManager(SoundManager soundManager) { this.soundManager = soundManager; }
    public void setScoreManager(ScoreManager scoreManager) { this.scoreManager = scoreManager; }

    public void startBlinkAnimation() {
        if (gameOverLabel != null) {
            blinkAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,       e -> gameOverLabel.setOpacity(1.0)),
                new KeyFrame(Duration.seconds(0.5), e -> gameOverLabel.setOpacity(0.3)),
                new KeyFrame(Duration.seconds(1.0), e -> gameOverLabel.setOpacity(1.0))
            );
            blinkAnimation.setCycleCount(Animation.INDEFINITE);
            blinkAnimation.play();
        }
    }

    public void stopBlinkAnimation() {
        if (blinkAnimation != null) blinkAnimation.stop();
    }

    @FXML
    private void onRestartButtonClick() {
        stopBlinkAnimation();
        soundManager.stopBackgroundMusic();
        Main.showGame();
    }

    @FXML
    private void onMenuButtonClick() {
        stopBlinkAnimation();
        soundManager.stopBackgroundMusic();
        Main.showMainMenu();
    }

    public void cleanup() { stopBlinkAnimation(); }
}
