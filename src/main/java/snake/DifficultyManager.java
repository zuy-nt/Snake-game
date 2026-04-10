package snake;

import java.io.*;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public class DifficultyManager {

    public enum Difficulty {
        NEWBIE(0.5, "Newbie", 10),
        EASY(0.75, "Easy", 20),
        NORMAL(1.0, "Normal", 30),
        HARD(1.5, "Hard", 40),
        CONTROLLER_BREAKING(2.0, "Controller-breaking", 50);

        private final double speedMultiplier;
        private final String displayName;
        private final int scorePerFood;

        Difficulty(double speedMultiplier, String displayName, int scorePerFood) {
            this.speedMultiplier = speedMultiplier;
            this.displayName = displayName;
            this.scorePerFood = scorePerFood;
        }

        public double getSpeedMultiplier() { return speedMultiplier; }
        public String getDisplayName() { return displayName; }
        public int getScorePerFood() { return scorePerFood; }

        public static Difficulty fromOrdinal(int ordinal) {
            if (ordinal >= 0 && ordinal < values().length) {
                return values()[ordinal];
            }
            return NORMAL;
        }
    }

    public enum GameMode {
        CLASSIC("Classic Mode"),
        WALL("Wall Mode"),
        MODERN("Challenge Mode"),
        VERSUS("Versus Mode"),
        MATH("Math Mode");

        private final String displayName;

        GameMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    private static DifficultyManager instance;
    private Difficulty selectedDifficulty;
    private GameMode selectedGameMode;
    private final Properties properties;

    private DifficultyManager() {
        properties = new Properties();
        selectedDifficulty = Difficulty.NORMAL;
        selectedGameMode = GameMode.CLASSIC;
        loadSettings();
    }

    public static DifficultyManager getInstance() {
        if (instance == null) {
            instance = new DifficultyManager();
        }
        return instance;
    }

    public Difficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }

    public void setSelectedDifficulty(Difficulty difficulty) {
        this.selectedDifficulty = difficulty;
        saveSettings();
    }

    public void setSelectedDifficultyByOrdinal(int ordinal) {
        Difficulty difficulty = Difficulty.fromOrdinal(ordinal);
        setSelectedDifficulty(difficulty);
    }

    public GameMode getSelectedGameMode() {
        return selectedGameMode;
    }

    public void setSelectedGameMode(GameMode gameMode) {
        this.selectedGameMode = gameMode;
    }

    public double getSpeedMultiplier() {
        return selectedDifficulty.getSpeedMultiplier();
    }

    public boolean isVersusMode() {
        return selectedGameMode == GameMode.VERSUS;
    }

    public boolean isMathMode() {
        return selectedGameMode == GameMode.MATH;
    }

    public double getVersusSpeedMultiplier() {
        return Difficulty.NORMAL.getSpeedMultiplier();
    }

    public long getVersusGameSpeedNanos() {
        return (long) (Config.GAME_SPEED_NANOS / Difficulty.NORMAL.getSpeedMultiplier());
    }

    public long getGameSpeedNanos() {
        return (long) (Config.GAME_SPEED_NANOS / selectedDifficulty.getSpeedMultiplier());
    }

    public int getScorePerFood() {
        return selectedDifficulty.getScorePerFood();
    }

    public List<Difficulty> getAvailableDifficulties() {
        return Arrays.asList(Difficulty.values());
    }

    public void loadSettings() {
        File file = new File(Config.SETTINGS_FILE);
        if (!file.exists()) {
            saveSettings();
            return;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            properties.load(fis);

            String difficultyOrdinal = properties.getProperty("difficulty");
            if (difficultyOrdinal != null) {
                selectedDifficulty = Difficulty.fromOrdinal(Integer.parseInt(difficultyOrdinal));
            }
        } catch (IOException e) {
            System.err.println("Error loading difficulty settings: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid difficulty settings format");
        }
    }

    public void saveSettings() {
        Properties existingProps = new Properties();
        File file = new File(Config.SETTINGS_FILE);
        
        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                existingProps.load(fis);
            } catch (IOException e) {
            }
        }

        existingProps.setProperty("difficulty", String.valueOf(selectedDifficulty.ordinal()));

        try (FileOutputStream fos = new FileOutputStream(Config.SETTINGS_FILE)) {
            existingProps.store(fos, "Snake Game Settings");
        } catch (IOException e) {
            System.err.println("Error saving difficulty settings: " + e.getMessage());
        }
    }
}
