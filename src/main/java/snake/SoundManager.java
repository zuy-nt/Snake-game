package snake;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.*;
import java.util.Properties;

public class SoundManager {

    private float sfxVolume;
    private float musicVolume;
    private boolean sfxEnabled;
    private boolean musicEnabled;

    private AudioClip eatSound;
    private AudioClip gameOverSound;
    private MediaPlayer backgroundMusicPlayer;
    private Media backgroundMusic;

    public SoundManager() {
        sfxVolume = Config.DEFAULT_SFX_VOLUME;
        musicVolume = Config.DEFAULT_MUSIC_VOLUME;
        sfxEnabled = true;
        musicEnabled = true;
        initializeSounds();
    }

    private void initializeSounds() {
        try {
            eatSound = new AudioClip(getClass().getResource("/sounds/eat.wav").toURI().toString());
        } catch (Exception e) {
            System.out.println("Eat sound not found, continuing without it");
        }

        try {
            gameOverSound = new AudioClip(getClass().getResource("/sounds/gameover.wav").toURI().toString());
        } catch (Exception e) {
            System.out.println("Game over sound not found, continuing without it");
        }

        try {
            backgroundMusic = new Media(getClass().getResource("/music/music.wav").toURI().toString());
            backgroundMusicPlayer = new MediaPlayer(backgroundMusic);
            backgroundMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            backgroundMusicPlayer.setVolume(musicVolume);
        } catch (Exception e) {
            System.out.println("Background music not found, continuing without it");
        }
    }

    public void playEatSound() {
        if (sfxEnabled && eatSound != null) {
            eatSound.setVolume(sfxVolume);
            eatSound.play();
        }
    }

    public void playGameOverSound() {
        if (sfxEnabled && gameOverSound != null) {
            gameOverSound.setVolume(sfxVolume);
            gameOverSound.play();
        }
    }

    public void playCountdownSound() {
        if (sfxEnabled && eatSound != null) {
            eatSound.setVolume(sfxVolume);
            eatSound.play();
        }
    }

    public void startBackgroundMusic() {
        if (musicEnabled && backgroundMusicPlayer != null) {
            backgroundMusicPlayer.setVolume(musicVolume);
            backgroundMusicPlayer.play();
        }
    }

    public void stopBackgroundMusic() {
        if (backgroundMusicPlayer != null) backgroundMusicPlayer.stop();
    }

    public void pauseBackgroundMusic() {
        if (backgroundMusicPlayer != null) backgroundMusicPlayer.pause();
    }

    public void resumeBackgroundMusic() {
        if (musicEnabled && backgroundMusicPlayer != null) backgroundMusicPlayer.play();
    }

    public void increaseSfxVolume() {
        sfxVolume = Math.min(sfxVolume + Config.VOLUME_STEP, Config.MAX_VOLUME);
    }

    public void decreaseSfxVolume() {
        sfxVolume = Math.max(sfxVolume - Config.VOLUME_STEP, Config.MIN_VOLUME);
    }

    public void increaseMusicVolume() {
        musicVolume = Math.min(musicVolume + Config.VOLUME_STEP, Config.MAX_VOLUME);
        if (backgroundMusicPlayer != null) backgroundMusicPlayer.setVolume(musicVolume);
    }

    public void decreaseMusicVolume() {
        musicVolume = Math.max(musicVolume - Config.VOLUME_STEP, Config.MIN_VOLUME);
        if (backgroundMusicPlayer != null) backgroundMusicPlayer.setVolume(musicVolume);
    }

    public void setMusicVolume(float volume) {
        this.musicVolume = Math.max(Config.MIN_VOLUME, Math.min(volume, Config.MAX_VOLUME));
        if (backgroundMusicPlayer != null) backgroundMusicPlayer.setVolume(this.musicVolume);
    }

    public float getSfxVolume() { return sfxVolume; }
    public float getMusicVolume() { return musicVolume; }
    public int getSfxVolumePercent() { return Math.round(sfxVolume * 100); }
    public int getMusicVolumePercent() { return Math.round(musicVolume * 100); }
    public boolean isSfxEnabled() { return sfxEnabled; }
    public void setSfxEnabled(boolean enabled) { this.sfxEnabled = enabled; }
    public boolean isMusicEnabled() { return musicEnabled; }
    public void setMusicEnabled(boolean enabled) { this.musicEnabled = enabled; }

    public void loadSettings() {
        Properties properties = new Properties();
        File file = new File(Config.SETTINGS_FILE);

        if (!file.exists()) {
            saveSettings();
            return;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            properties.load(fis);

            String sfxVol = properties.getProperty("sfx_volume");
            if (sfxVol != null) sfxVolume = Float.parseFloat(sfxVol);

            String musicVol = properties.getProperty("music_volume");
            if (musicVol != null) {
                musicVolume = Float.parseFloat(musicVol);
                if (backgroundMusicPlayer != null) backgroundMusicPlayer.setVolume(musicVolume);
            }

            String sfxEnabledStr = properties.getProperty("sfx_enabled");
            if (sfxEnabledStr != null) sfxEnabled = Boolean.parseBoolean(sfxEnabledStr);

            String musicEnabledStr = properties.getProperty("music_enabled");
            if (musicEnabledStr != null) musicEnabled = Boolean.parseBoolean(musicEnabledStr);

        } catch (IOException e) {
            System.err.println("Error loading settings: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid settings format");
        }
    }

    public void saveSettings() {
        Properties properties = new Properties();
        properties.setProperty("sfx_volume", String.valueOf(sfxVolume));
        properties.setProperty("music_volume", String.valueOf(musicVolume));
        properties.setProperty("sfx_enabled", String.valueOf(sfxEnabled));
        properties.setProperty("music_enabled", String.valueOf(musicEnabled));

        try (FileOutputStream fos = new FileOutputStream(Config.SETTINGS_FILE)) {
            properties.store(fos, "Snake Game Settings");
        } catch (IOException e) {
            System.err.println("Error saving settings: " + e.getMessage());
        }
    }

    public void dispose() {
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.stop();
            backgroundMusicPlayer.dispose();
        }
    }
}
