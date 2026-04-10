package snake;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MenuController {

    @FXML private Button playButton;
    @FXML private Button highScoreButton;
    @FXML private Button settingsButton;
    @FXML private Button exitButton;
    @FXML private Label titleLabel;

    private Stage primaryStage;
    private SoundManager soundManager;

    @FXML
    public void initialize() {
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }
    public void setSoundManager(SoundManager soundManager) { this.soundManager = soundManager; }

    @FXML private void onPlayButtonClick()     { 
        System.out.println("[DEBUG] Play button clicked");
        Main.showGameMode(); 
    }
    @FXML private void onHighScoreButtonClick() { 
        System.out.println("[DEBUG] High Score button clicked");
        Main.showHighScore(); 
    }
    @FXML private void onSettingsButtonClick() { Main.showSettings(); }

    @FXML
    private void onExitButtonClick() {
        if (primaryStage != null) primaryStage.close();
    }
}
