package snake;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;

public class GameModeController {

    @FXML private Button classicButton;
    @FXML private Button wallButton;
    @FXML private Button modernButton;
    @FXML private Button versusButton;
    @FXML private Button mathButton;
    @FXML private Button backButton;
    @FXML private ScrollPane scrollPane;

    @FXML
    public void initialize() {
        if (scrollPane != null) {
            scrollPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null) {
                    try {
                        String cssUrl = getClass().getResource("/gamemode.css").toExternalForm();
                        newScene.getStylesheets().add(cssUrl);
                    } catch (Exception e) {
                        System.err.println("Failed to load gamemode.css: " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void onClassicModeClick() {
        DifficultyManager.getInstance().setSelectedGameMode(DifficultyManager.GameMode.CLASSIC);
        Main.showGame();
    }

    @FXML
    private void onWallModeClick() {
        DifficultyManager.getInstance().setSelectedGameMode(DifficultyManager.GameMode.WALL);
        Main.showGame();
    }

    @FXML
    private void onModernModeClick() {
        DifficultyManager.getInstance().setSelectedGameMode(DifficultyManager.GameMode.MODERN);
        Main.showGame();
    }

    @FXML
    private void onVersusModeClick() {
        DifficultyManager.getInstance().setSelectedGameMode(DifficultyManager.GameMode.VERSUS);
        Main.showGame();
    }

    @FXML
    private void onMathModeClick() {
        DifficultyManager.getInstance().setSelectedGameMode(DifficultyManager.GameMode.MATH);
        Main.showGame();
    }

    @FXML
    private void onBackButtonClick() {
        Main.showMainMenu();
    }
}
