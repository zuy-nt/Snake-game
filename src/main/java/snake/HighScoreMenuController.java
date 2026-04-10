package snake;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;

public class HighScoreMenuController {

    @FXML private Button classicButton;
    @FXML private Button wallButton;
    @FXML private Button modernButton;
    @FXML private Button mathButton;
    @FXML private Button backButton;
    @FXML private VBox leaderboardContainer;

    private DifficultyManager.GameMode selectedMode = DifficultyManager.GameMode.CLASSIC;
    private LeaderboardManager leaderboardManager;

    @FXML
    public void initialize() {
        leaderboardManager = LeaderboardManager.getInstance();
        updateButtonStyles();
        updateLeaderboardDisplay();
    }

    @FXML
    private void onClassicClick() {
        selectedMode = DifficultyManager.GameMode.CLASSIC;
        updateButtonStyles();
        updateLeaderboardDisplay();
    }

    @FXML
    private void onWallClick() {
        selectedMode = DifficultyManager.GameMode.WALL;
        updateButtonStyles();
        updateLeaderboardDisplay();
    }

    @FXML
    private void onModernClick() {
        selectedMode = DifficultyManager.GameMode.MODERN;
        updateButtonStyles();
        updateLeaderboardDisplay();
    }

    @FXML
    private void onMathClick() {
        selectedMode = DifficultyManager.GameMode.MATH;
        updateButtonStyles();
        updateLeaderboardDisplay();
    }

    @FXML
    private void onBackClick() {
        Main.showMainMenu();
    }

    private void updateButtonStyles() {
        String activeStyle = "-fx-font-size: 1.3em; -fx-font-family: Arial; -fx-font-weight: bold; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 10; -fx-cursor: hand;";
        String inactiveStyle = "-fx-font-size: 1.3em; -fx-font-family: Arial; -fx-font-weight: bold; -fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-background-radius: 10; -fx-cursor: hand;";
        
        if (selectedMode == DifficultyManager.GameMode.CLASSIC) {
            classicButton.setStyle(activeStyle);
            wallButton.setStyle(inactiveStyle);
            modernButton.setStyle(inactiveStyle);
            mathButton.setStyle(inactiveStyle);
        } else if (selectedMode == DifficultyManager.GameMode.WALL) {
            classicButton.setStyle(inactiveStyle);
            wallButton.setStyle("-fx-font-size: 1.3em; -fx-font-family: Arial; -fx-font-weight: bold; -fx-background-color: #F44336; -fx-text-fill: white; -fx-background-radius: 10; -fx-cursor: hand;");
            modernButton.setStyle(inactiveStyle);
            mathButton.setStyle(inactiveStyle);
        } else if (selectedMode == DifficultyManager.GameMode.MODERN) {
            classicButton.setStyle(inactiveStyle);
            wallButton.setStyle(inactiveStyle);
            modernButton.setStyle("-fx-font-size: 1.3em; -fx-font-family: Arial; -fx-font-weight: bold; -fx-background-color: #FF9800; -fx-text-fill: white; -fx-background-radius: 10; -fx-cursor: hand;");
            mathButton.setStyle(inactiveStyle);
        } else if (selectedMode == DifficultyManager.GameMode.MATH) {
            classicButton.setStyle(inactiveStyle);
            wallButton.setStyle(inactiveStyle);
            modernButton.setStyle(inactiveStyle);
            mathButton.setStyle("-fx-font-size: 1.3em; -fx-font-family: Arial; -fx-font-weight: bold; -fx-background-color: #00BCD4; -fx-text-fill: white; -fx-background-radius: 10; -fx-cursor: hand;");
        }
    }

    private void updateLeaderboardDisplay() {
        leaderboardContainer.getChildren().clear();

        List<LeaderboardManager.LeaderboardEntry> entries = leaderboardManager.getTopScores(selectedMode);

        for (int i = 0; i < 10; i++) {
            if (i < entries.size()) {
                LeaderboardManager.LeaderboardEntry entry = entries.get(i);
                addLeaderboardEntry(i + 1, entry.getName(), entry.getScore());
            } else {
                    addLeaderboardEntry(i + 1, "-", 0);
            }
        }
    }

    private void addLeaderboardEntry(int rank, String name, int score) {
        javafx.scene.layout.HBox row = new javafx.scene.layout.HBox();
        row.setSpacing(20);
        row.setAlignment(javafx.geometry.Pos.CENTER);
        row.setPrefWidth(400);

        Text rankText = new Text(String.valueOf(rank));
        rankText.setStyle("-fx-font-size: 1.1em; -fx-font-family: Arial; -fx-fill: white;");
        rankText.setWrappingWidth(60);

        Text nameText = new Text(name);
        nameText.setStyle("-fx-font-size: 1.1em; -fx-font-family: Arial; -fx-fill: white;");
        nameText.setWrappingWidth(200);

        Text scoreText = new Text(String.valueOf(score));
        scoreText.setStyle("-fx-font-size: 1.1em; -fx-font-family: Arial; -fx-fill: #90EE90;");
        scoreText.setWrappingWidth(80);

        if (rank == 1) {
            rankText.setStyle("-fx-font-size: 1.1em; -fx-font-family: Arial; -fx-fill: #FFD700; -fx-font-weight: bold;");
        } else if (rank == 2) {
            rankText.setStyle("-fx-font-size: 1.1em; -fx-font-family: Arial; -fx-fill: #C0C0C0; -fx-font-weight: bold;");
        } else if (rank == 3) {
            rankText.setStyle("-fx-font-size: 1.1em; -fx-font-family: Arial; -fx-fill: #CD7F32; -fx-font-weight: bold;");
        }

        row.getChildren().addAll(rankText, nameText, scoreText);
        leaderboardContainer.getChildren().add(row);
    }
}
