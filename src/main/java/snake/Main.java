package snake;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {

    private static Stage primaryStage;
    private static SoundManager soundManager;
    private static ScoreManager scoreManager;
    private static SkinManager skinManager;
    private static DifficultyManager difficultyManager;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        scoreManager = new ScoreManager();
        soundManager = new SoundManager();
        skinManager = SkinManager.getInstance();
        difficultyManager = DifficultyManager.getInstance();
        skinManager.loadSettings();
        difficultyManager.loadSettings();
        soundManager.loadSettings();
        soundManager.startBackgroundMusic();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (soundManager != null) soundManager.saveSettings();
            if (skinManager != null) skinManager.saveSettings();
            if (difficultyManager != null) difficultyManager.saveSettings();
        }));

        try {
            stage.getIcons().add(new Image(Main.class.getResourceAsStream("/images/icon.png")));
        } catch (Exception e) {
            System.out.println("Icon not found, continuing without it");
        }

        stage.setTitle(Config.WINDOW_TITLE);
        stage.setResizable(false);

        showMainMenu();
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    public static void showMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/menu.fxml"));
            Parent root = loader.load();
            MenuController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
        } catch (Exception e) {
            System.err.println("Failed to load main menu: " + e.getMessage());
        }
    }

    public static void showGameMode() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/gamemode.fxml"));
            Parent root = loader.load();
            GameModeController controller = loader.getController();
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
        } catch (Exception e) {
            System.err.println("Failed to load game mode screen: " + e.getMessage());
        }
    }

    public static void showGame() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/game.fxml"));
            Parent root = loader.load();
            GameController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            controller.setScoreManager(scoreManager);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
            controller.initGame();
        } catch (Exception e) {
            System.err.println("Failed to load game: " + e.getMessage());
        }
    }

    public static void showSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/settings.fxml"));
            Parent root = loader.load();
            SettingsController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
        } catch (Exception e) {
            System.err.println("Failed to load settings: " + e.getMessage());
        }
    }

    public static void showHighScore() {
        System.out.println("[DEBUG] showHighScore() called");
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/highscore.fxml"));
            Parent root = loader.load();
            HighScoreMenuController controller = loader.getController();
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
            System.out.println("[DEBUG] High score screen loaded successfully");
        } catch (Exception e) {
            System.err.println("Failed to load high score screen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static String showSaveHighScoreDialog(int score) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/savehighscore.fxml"));
            Parent root = loader.load();
            SaveHighScoreController controller = loader.getController();
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("High Score");
            dialogStage.initOwner(primaryStage);
            dialogStage.setResizable(false);
            
            controller.setDialogStage(dialogStage);
            controller.setScore(score);
            
            javafx.scene.Scene scene = new javafx.scene.Scene(root, 400, 300);
            dialogStage.setScene(scene);
            dialogStage.centerOnScreen();
            dialogStage.showAndWait();
            
            if (controller.isSaveClicked()) {
                return controller.getPlayerName();
            }
        } catch (Exception e) {
            System.err.println("Failed to load save high score dialog: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public static void showGameOver(int finalScore, boolean isNewHighScore) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/gameover.fxml"));
            Parent root = loader.load();
            GameOverController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            controller.setScoreManager(scoreManager);
            controller.setFinalScore(finalScore, isNewHighScore);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
            controller.setupKeyboardInput();
            controller.startBlinkAnimation();
        } catch (Exception e) {
            System.err.println("Failed to load game over screen: " + e.getMessage());
        }
    }

    public static void showGameOverVersus(String winner) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/gameover.fxml"));
            Parent root = loader.load();
            GameOverController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setSoundManager(soundManager);
            controller.setScoreManager(scoreManager);
            controller.setVersusWinner(winner);
            primaryStage.setScene(new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT));
            controller.setupKeyboardInput();
            controller.startBlinkAnimation();
        } catch (Exception e) {
            System.err.println("Failed to load game over screen: " + e.getMessage());
        }
    }

    public static Stage getPrimaryStage() { return primaryStage; }
    public static SoundManager getSoundManager() { return soundManager; }
    public static ScoreManager getScoreManager() { return scoreManager; }
    public static SkinManager getSkinManager() { return skinManager; }
    public static DifficultyManager getDifficultyManager() { return difficultyManager; }

    public static void main(String[] args) {
        launch(args);
    }
}
