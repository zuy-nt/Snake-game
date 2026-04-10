package snake;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class SaveHighScoreController {

    @FXML private Label scoreLabel;
    @FXML private TextField nameInput;

    private Stage dialogStage;
    private boolean saveClicked = false;
    private String playerName = "";
    private boolean submitting = false;

    @FXML
    public void initialize() {
        if (nameInput != null) {
            nameInput.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onSaveClick();
                    event.consume();
                }
            });
            nameInput.requestFocus();
        }
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setScore(int score) {
        if (scoreLabel != null) {
            scoreLabel.setText("Score: " + score);
        }
    }

    @FXML
    private void onSaveClick() {
        if (submitting) return;
        submitting = true;

        String name = nameInput.getText().trim();
        if (!name.isEmpty()) {
            if (name.length() > 15) {
                name = name.substring(0, 15);
            }
            playerName = name;
        } else {
            playerName = "Player";
        }
        saveClicked = true;
        dialogStage.close();
    }

    @FXML
    private void onCancelClick() {
        saveClicked = false;
        dialogStage.close();
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    public String getPlayerName() {
        return playerName;
    }
}
