package snake;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;

public class SettingsController {

    @FXML private Button sfxIncreaseButton;
    @FXML private Button sfxDecreaseButton;
    @FXML private Label sfxVolumeLabel;
    @FXML private Button musicIncreaseButton;
    @FXML private Button musicDecreaseButton;
    @FXML private Label musicVolumeLabel;
    @FXML private Button backButton;
    @FXML private HBox skinColorBox;
    @FXML private HBox difficultyBox;
    @FXML private Label skinInstructionLabel;

    private Stage primaryStage;
    private SoundManager soundManager;
    private SkinManager skinManager;
    private DifficultyManager difficultyManager;

    @FXML
    public void initialize() {
        updateVolumeDisplays();
        initializeSkinSelector();
        initializeDifficultySelector();
        updateSkinInstructionLabel();
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }

    public void setSoundManager(SoundManager soundManager) {
        this.soundManager = soundManager;
        updateVolumeDisplays();
    }

    private void updateVolumeDisplays() {
        if (soundManager != null) {
            sfxVolumeLabel.setText(soundManager.getSfxVolumePercent() + "%");
            musicVolumeLabel.setText(soundManager.getMusicVolumePercent() + "%");
        }
    }

    private void updateSkinInstructionLabel() {
        if (skinInstructionLabel != null) {
            skinInstructionLabel.setText("Left click: Player 1 | Right click: Player 2");
        }
    }

    private void initializeSkinSelector() {
        skinManager = SkinManager.getInstance();
        difficultyManager = DifficultyManager.getInstance();
        skinColorBox.getChildren().clear();
        
        List<SkinManager.SkinColor> skins = skinManager.getAvailableSkins();
        SkinManager.SkinColor selectedSkinPlayer1 = skinManager.getSelectedSkinPlayer1();
        SkinManager.SkinColor selectedSkinPlayer2 = skinManager.getSelectedSkinPlayer2();
        
        for (SkinManager.SkinColor skin : skins) {
            boolean isSelectedPlayer1 = (skin == selectedSkinPlayer1);
            boolean isSelectedPlayer2 = (skin == selectedSkinPlayer2);
            VBox colorOption = createColorOption(skin, isSelectedPlayer1, isSelectedPlayer2);
            skinColorBox.getChildren().add(colorOption);
        }
    }

    private VBox createColorOption(SkinManager.SkinColor skin, boolean isSelectedPlayer1, boolean isSelectedPlayer2) {
        VBox container = new VBox();
        container.setAlignment(Pos.CENTER);
        container.setSpacing(5);

        StackPane colorPane = new StackPane();
        colorPane.setPrefSize(50, 50);
        colorPane.setMinSize(50, 50);
        colorPane.setMaxSize(50, 50);

        Rectangle colorRect = new Rectangle(44, 44);
        colorRect.setFill(Color.web(skin.getBodyColor()));
        colorRect.setStroke(Color.WHITE);
        colorRect.setStrokeWidth(2);
        colorRect.setArcWidth(8);
        colorRect.setArcHeight(8);
        
        javafx.scene.effect.DropShadow shadow = new javafx.scene.effect.DropShadow();
        shadow.setRadius(3);
        shadow.setOffsetX(2);
        shadow.setOffsetY(2);
        shadow.setColor(Color.color(0, 0, 0, 0.5));
        colorRect.setEffect(shadow);

        Label p1Label = new Label("P1");
        p1Label.setFont(new Font("Arial", 14));
        p1Label.setTextFill(Color.WHITE);
        p1Label.setAlignment(Pos.CENTER);
        p1Label.setVisible(isSelectedPlayer1);
        p1Label.setMouseTransparent(true);
        p1Label.setStyle("-fx-font-weight: bold;");
        
        Label p2Label = new Label("P2");
        p2Label.setFont(new Font("Arial", 14));
        p2Label.setTextFill(Color.WHITE);
        p2Label.setAlignment(Pos.CENTER);
        p2Label.setVisible(isSelectedPlayer2);
        p2Label.setMouseTransparent(true);
        p2Label.setStyle("-fx-font-weight: bold;");
        
        if (isSelectedPlayer1) {
            colorRect.setStroke(Color.WHITE);
            colorRect.setStrokeWidth(3);
        }
        if (isSelectedPlayer2) {
            colorRect.setStroke(Color.WHITE);
            colorRect.setStrokeWidth(3);
        }

        colorPane.getChildren().addAll(colorRect, p1Label, p2Label);

        colorPane.setUserData(skin);

        colorPane.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                    onSkinSelectedPlayer1(skin);
                event.consume();
            } else if (event.getButton() == MouseButton.SECONDARY) {
                    onSkinSelectedPlayer2(skin);
                event.consume();
            }
        });

        colorPane.setStyle("-fx-cursor: hand;");

        Label nameLabel = new Label(skin.getDisplayName());
        nameLabel.setFont(new Font("Arial", 11));
        nameLabel.setTextFill(Color.WHITE);

        container.getChildren().addAll(colorPane, nameLabel);
        
        return container;
    }

    private void onSkinSelectedPlayer1(SkinManager.SkinColor skin) {
        skinManager.setSelectedSkinPlayer1(skin);
        
        initializeSkinSelector();
    }

    private void onSkinSelectedPlayer2(SkinManager.SkinColor skin) {
        skinManager.setSelectedSkinPlayer2(skin);
        
        initializeSkinSelector();
    }

    private void initializeDifficultySelector() {
        difficultyManager = DifficultyManager.getInstance();
        difficultyBox.getChildren().clear();
        
        List<DifficultyManager.Difficulty> difficulties = difficultyManager.getAvailableDifficulties();
        DifficultyManager.Difficulty selectedDifficulty = difficultyManager.getSelectedDifficulty();
        
        for (DifficultyManager.Difficulty difficulty : difficulties) {
            Button difficultyButton = createDifficultyButton(difficulty, difficulty == selectedDifficulty);
            difficultyBox.getChildren().add(difficultyButton);
        }
    }

    private Button createDifficultyButton(DifficultyManager.Difficulty difficulty, boolean isSelected) {
        String buttonText = isSelected ? "✓ " + difficulty.getDisplayName() : difficulty.getDisplayName();
        
        Button button = new Button(buttonText);
        
        if (difficulty == DifficultyManager.Difficulty.CONTROLLER_BREAKING) {
            button.setFont(new Font("Arial", 10));
        } else {
            button.setFont(new Font("Arial", 12));
        }
        
        if (difficulty == DifficultyManager.Difficulty.CONTROLLER_BREAKING) {
            button.setPrefWidth(130);
        } else if (difficulty == DifficultyManager.Difficulty.NORMAL || difficulty == DifficultyManager.Difficulty.HARD) {
            button.setPrefWidth(80);
        } else {
            button.setPrefWidth(75);
        }
        
        button.setPrefHeight(35);
        
        if (isSelected) {
            button.setStyle(
                "-fx-background-color: #4CAF50;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;" +
                "-fx-font-weight: bold;"
            );
        } else {
            button.setStyle(
                "-fx-background-color: #607D8B;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            );
        }
        
        javafx.scene.effect.DropShadow shadow = new javafx.scene.effect.DropShadow();
        shadow.setRadius(3);
        shadow.setOffsetX(1);
        shadow.setOffsetY(1);
        shadow.setColor(Color.color(0, 0, 0, 0.3));
        button.setEffect(shadow);
        
        button.setUserData(difficulty);
        
        button.setOnAction(event -> {
            onDifficultySelected(difficulty);
            event.consume();
        });
        
        return button;
    }

    private void onDifficultySelected(DifficultyManager.Difficulty difficulty) {
        difficultyManager.setSelectedDifficulty(difficulty);
        
        initializeDifficultySelector();
        
        updateSkinInstructionLabel();
    }

    @FXML
    private void onSfxIncreaseClick() {
        if (soundManager != null) { soundManager.increaseSfxVolume(); soundManager.saveSettings(); updateVolumeDisplays(); }
    }

    @FXML
    private void onSfxDecreaseClick() {
        if (soundManager != null) { soundManager.decreaseSfxVolume(); soundManager.saveSettings(); updateVolumeDisplays(); }
    }

    @FXML
    private void onMusicIncreaseClick() {
        if (soundManager != null) { soundManager.increaseMusicVolume(); soundManager.saveSettings(); updateVolumeDisplays(); }
    }

    @FXML
    private void onMusicDecreaseClick() {
        if (soundManager != null) { soundManager.decreaseMusicVolume(); soundManager.saveSettings(); updateVolumeDisplays(); }
    }

    @FXML
    private void onBackButtonClick() {
        Main.showMainMenu();
    }
}
