package snake;

import java.io.*;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public class SkinManager {

    public enum SkinColor {
        BLUE("#4169E1", "#1E90FF", "Blue"),
        RED("#DC143C", "#FF4500", "Red"),
        PURPLE("#8B008B", "#9932CC", "Purple"),
        YELLOW("#FFD700", "#FFA500", "Yellow"),
        DARK_GREEN("#228B22", "#006400", "Dark Green"),
        ORANGE("#FF8C00", "#FFA500", "Orange");

        private final String bodyColor;
        private final String headColor;
        private final String displayName;

        SkinColor(String bodyColor, String headColor, String displayName) {
            this.bodyColor = bodyColor;
            this.headColor = headColor;
            this.displayName = displayName;
        }

        public String getBodyColor() { return bodyColor; }
        public String getHeadColor() { return headColor; }
        public String getDisplayName() { return displayName; }

        public static SkinColor fromOrdinal(int ordinal) {
            if (ordinal >= 0 && ordinal < values().length) {
                return values()[ordinal];
            }
            return BLUE;
        }
    }

    private static SkinManager instance;
    private SkinColor selectedSkinPlayer1;
    private SkinColor selectedSkinPlayer2;
    private final Properties properties;

    private SkinManager() {
        properties = new Properties();
        selectedSkinPlayer1 = SkinColor.BLUE;
        selectedSkinPlayer2 = SkinColor.RED;
        loadSettings();
    }

    public static SkinManager getInstance() {
        if (instance == null) {
            instance = new SkinManager();
        }
        return instance;
    }

    public SkinColor getSelectedSkin() {
        return selectedSkinPlayer1;
    }

    public SkinColor getSelectedSkinPlayer1() {
        return selectedSkinPlayer1;
    }

    public void setSelectedSkin(SkinColor skin) {
        this.selectedSkinPlayer1 = skin;
        saveSettings();
    }

    public void setSelectedSkinPlayer1(SkinColor skin) {
        this.selectedSkinPlayer1 = skin;
        saveSettings();
    }

    public SkinColor getSelectedSkinPlayer2() {
        return selectedSkinPlayer2;
    }

    public void setSelectedSkinPlayer2(SkinColor skin) {
        this.selectedSkinPlayer2 = skin;
        saveSettings();
    }

    public void setSelectedSkinByOrdinal(int ordinal) {
        SkinColor skin = SkinColor.fromOrdinal(ordinal);
        setSelectedSkin(skin);
    }

    public void setSelectedSkinPlayer1ByOrdinal(int ordinal) {
        SkinColor skin = SkinColor.fromOrdinal(ordinal);
        setSelectedSkinPlayer1(skin);
    }

    public void setSelectedSkinPlayer2ByOrdinal(int ordinal) {
        SkinColor skin = SkinColor.fromOrdinal(ordinal);
        setSelectedSkinPlayer2(skin);
    }

    public String getSnakeBodyColor() {
        return selectedSkinPlayer1.getBodyColor();
    }

    public String getSnakeHeadColor() {
        return selectedSkinPlayer1.getHeadColor();
    }

    public String getSnakeBodyColorPlayer2() {
        return selectedSkinPlayer2.getBodyColor();
    }

    public String getSnakeHeadColorPlayer2() {
        return selectedSkinPlayer2.getHeadColor();
    }

    public List<SkinColor> getAvailableSkins() {
        return Arrays.asList(SkinColor.values());
    }

    public void loadSettings() {
        File file = new File(Config.SETTINGS_FILE);
        if (!file.exists()) {
            saveSettings();
            return;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            properties.load(fis);

            String skinOrdinal1 = properties.getProperty("snake_skin_player1");
            if (skinOrdinal1 != null) {
                selectedSkinPlayer1 = SkinColor.fromOrdinal(Integer.parseInt(skinOrdinal1));
            }

            String skinOrdinal2 = properties.getProperty("snake_skin_player2");
            if (skinOrdinal2 != null) {
                selectedSkinPlayer2 = SkinColor.fromOrdinal(Integer.parseInt(skinOrdinal2));
            }
        } catch (IOException e) {
            System.err.println("Error loading skin settings: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid skin settings format");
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

        existingProps.setProperty("snake_skin_player1", String.valueOf(selectedSkinPlayer1.ordinal()));
        existingProps.setProperty("snake_skin_player2", String.valueOf(selectedSkinPlayer2.ordinal()));

        try (FileOutputStream fos = new FileOutputStream(Config.SETTINGS_FILE)) {
            existingProps.store(fos, "Snake Game Settings");
        } catch (IOException e) {
            System.err.println("Error saving skin settings: " + e.getMessage());
        }
    }
}
