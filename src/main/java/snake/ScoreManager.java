package snake;

import java.io.*;
import java.util.Properties;

public class ScoreManager {

    private int currentScore;
    private int classicHighScore;
    private int wallHighScore;
    private int modernHighScore;
    private static final String CLASSIC_HIGHSCORE_KEY = "classic";
    private static final String WALL_HIGHSCORE_KEY = "wall";
    private static final String MODERN_HIGHSCORE_KEY = "modern";

    public ScoreManager() {
        currentScore = 0;
        loadHighScores();
    }

    public boolean updateHighScore() {
        DifficultyManager.GameMode mode = DifficultyManager.getInstance().getSelectedGameMode();
        return updateHighScore(mode, currentScore);
    }

    public boolean updateHighScore(DifficultyManager.GameMode mode, int score) {
        if (mode == DifficultyManager.GameMode.WALL) {
            if (score > wallHighScore) {
                wallHighScore = score;
                saveHighScores();
                return true;
            }
        } else if (mode == DifficultyManager.GameMode.MODERN) {
            if (score > modernHighScore) {
                modernHighScore = score;
                saveHighScores();
                return true;
            }
        } else {
            if (score > classicHighScore) {
                classicHighScore = score;
                saveHighScores();
                return true;
            }
        }
        return false;
    }

    public int getHighScore() {
        DifficultyManager.GameMode mode = DifficultyManager.getInstance().getSelectedGameMode();
        return getHighScore(mode);
    }

    public int getHighScore(DifficultyManager.GameMode mode) {
        if (mode == DifficultyManager.GameMode.WALL) {
            return wallHighScore;
        } else if (mode == DifficultyManager.GameMode.MODERN) {
            return modernHighScore;
        }
        return classicHighScore;
    }

    public boolean isNewHighScore() {
        return currentScore > getHighScore();
    }

    private void loadHighScores() {
        File file = new File(Config.HIGHSCORE_FILE);
        Properties props = new Properties();
        
        if (!file.exists()) {
            classicHighScore = 0;
            wallHighScore = 0;
            modernHighScore = 0;
            saveHighScores();
            return;
        }
        
        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);
            
            String classicScore = props.getProperty(CLASSIC_HIGHSCORE_KEY, "0");
            String wallScore = props.getProperty(WALL_HIGHSCORE_KEY, "0");
            String modernScore = props.getProperty(MODERN_HIGHSCORE_KEY, "0");
            
            classicHighScore = Integer.parseInt(classicScore.trim());
            wallHighScore = Integer.parseInt(wallScore.trim());
            modernHighScore = Integer.parseInt(modernScore.trim());
        } catch (IOException e) {
            System.err.println("Error loading high scores: " + e.getMessage());
            classicHighScore = 0;
            wallHighScore = 0;
            modernHighScore = 0;
        } catch (NumberFormatException e) {
            System.err.println("Invalid high score format in file");
            classicHighScore = 0;
            wallHighScore = 0;
            modernHighScore = 0;
        }
    }

    private void saveHighScores() {
        Properties props = new Properties();
        props.setProperty(CLASSIC_HIGHSCORE_KEY, String.valueOf(classicHighScore));
        props.setProperty(WALL_HIGHSCORE_KEY, String.valueOf(wallHighScore));
        props.setProperty(MODERN_HIGHSCORE_KEY, String.valueOf(modernHighScore));
        
        try (FileOutputStream fos = new FileOutputStream(Config.HIGHSCORE_FILE)) {
            props.store(fos, "Snake Game High Scores");
        } catch (IOException e) {
            System.err.println("Error saving high scores: " + e.getMessage());
        }
    }

    public int getCurrentScore() { return currentScore; }
    public void setCurrentScore(int score) { this.currentScore = score; }
    public void addScore(int points) { this.currentScore += points; }
    public void resetCurrentScore() { this.currentScore = 0; }

    @Override
    public String toString() {
        return "ScoreManager{current=" + currentScore + ", classicHigh=" + classicHighScore + ", wallHigh=" + wallHighScore + ", modernHigh=" + modernHighScore + "}";
    }
}
