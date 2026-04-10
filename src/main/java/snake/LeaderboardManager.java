package snake;

import java.io.*;
import java.util.*;

public class LeaderboardManager {

    private static final int MAX_ENTRIES = 10;
    private static final String LEADERBOARD_FILE = "leaderboard.txt";
    
    private static LeaderboardManager instance;
    private Map<DifficultyManager.GameMode, List<LeaderboardEntry>> leaderboards;
    
    public static class LeaderboardEntry {
        private String name;
        private int score;
        
        public LeaderboardEntry(String name, int score) {
            this.name = name;
            this.score = score;
        }
        
        public String getName() { return name; }
        public int getScore() { return score; }
        public void setName(String name) { this.name = name; }
        public void setScore(int score) { this.score = score; }
    }

    private LeaderboardManager() {
        leaderboards = new HashMap<>();
        leaderboards.put(DifficultyManager.GameMode.CLASSIC, new ArrayList<>());
        leaderboards.put(DifficultyManager.GameMode.WALL, new ArrayList<>());
        leaderboards.put(DifficultyManager.GameMode.MODERN, new ArrayList<>());
        leaderboards.put(DifficultyManager.GameMode.MATH, new ArrayList<>());
        loadLeaderboard();
    }

    public static LeaderboardManager getInstance() {
        if (instance == null) {
            instance = new LeaderboardManager();
        }
        return instance;
    }

    public List<LeaderboardEntry> getTopScores(DifficultyManager.GameMode mode) {
        List<LeaderboardEntry> result = new ArrayList<>(leaderboards.get(mode));
        System.out.println("[DEBUG] getTopScores for " + mode + ": " + result.size() + " entries");
        return result;
    }

    public boolean isHighScore(DifficultyManager.GameMode mode, int score) {
        List<LeaderboardEntry> entries = leaderboards.get(mode);
        
        System.out.println("[DEBUG] isHighScore check - Mode: " + mode + ", Score: " + score + ", Current entries: " + entries.size());
        
        if (entries.size() < MAX_ENTRIES) {
            System.out.println("[DEBUG] qualifies (less than 10 entries)");
            return true;
        }
        
        int lowestScore = entries.get(entries.size() - 1).getScore();
        boolean qualifies = score > lowestScore;
        System.out.println("[DEBUG] lowest score: " + lowestScore + ", qualifies: " + qualifies);
        return qualifies;
    }

    public boolean addScore(DifficultyManager.GameMode mode, String name, int score) {
        List<LeaderboardEntry> entries = leaderboards.get(mode);
        
        System.out.println("[DEBUG] addScore - Mode: " + mode + ", Name: " + name + ", Score: " + score);
        
        LeaderboardEntry newEntry = new LeaderboardEntry(name, score);
        
        entries.add(newEntry);
        
        entries.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        
        System.out.println("[DEBUG] After sorting: " + entries);
        
        if (entries.size() > MAX_ENTRIES) {
            System.out.println("[DEBUG] Removing excess entries, keeping top " + MAX_ENTRIES);
            entries.subList(MAX_ENTRIES, entries.size()).clear();
        }
        
        System.out.println("[DEBUG] Final entries: " + entries);
        
        saveLeaderboard();
        
        System.out.println("[DEBUG] Score added successfully");
        return true;
    }

    public void loadLeaderboard() {
        File file = new File(LEADERBOARD_FILE);
        System.out.println("[DEBUG] Loading leaderboard from: " + file.getAbsolutePath());
        
        if (!file.exists()) {
            System.out.println("[DEBUG] File does not exist, creating new one");
            saveLeaderboard();
            return;
        }
        
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);
            System.out.println("[DEBUG] Properties loaded: " + props);
            
            loadModeScores(DifficultyManager.GameMode.CLASSIC, props.getProperty("classic", ""));
            loadModeScores(DifficultyManager.GameMode.WALL, props.getProperty("wall", ""));
            loadModeScores(DifficultyManager.GameMode.MODERN, props.getProperty("modern", ""));
            loadModeScores(DifficultyManager.GameMode.MATH, props.getProperty("math", ""));
            
            System.out.println("[DEBUG] Classic entries: " + leaderboards.get(DifficultyManager.GameMode.CLASSIC));
            System.out.println("[DEBUG] Wall entries: " + leaderboards.get(DifficultyManager.GameMode.WALL));
            System.out.println("[DEBUG] Modern entries: " + leaderboards.get(DifficultyManager.GameMode.MODERN));
            System.out.println("[DEBUG] Math entries: " + leaderboards.get(DifficultyManager.GameMode.MATH));
            
        } catch (IOException e) {
            System.err.println("[ERROR] Error loading leaderboard: " + e.getMessage());
        }
    }

    private void loadModeScores(DifficultyManager.GameMode mode, String data) {
        List<LeaderboardEntry> entries = leaderboards.get(mode);
        entries.clear();
        
        if (data == null || data.trim().isEmpty()) {
            System.out.println("[DEBUG] No data for mode: " + mode);
            return;
        }
        
        System.out.println("[DEBUG] Loading data for " + mode + ": " + data);
        
        String[] pairs = data.split(";");
        for (String pair : pairs) {
            if (pair.trim().isEmpty()) continue;
            String[] parts = pair.split(",");
            if (parts.length == 2) {
                try {
                    String name = parts[0].trim();
                    int score = Integer.parseInt(parts[1].trim());
                    entries.add(new LeaderboardEntry(name, score));
                    System.out.println("[DEBUG] Loaded entry: " + name + ", " + score);
                } catch (NumberFormatException e) {
                    System.err.println("[ERROR] Invalid score format: " + pair);
                }
            }
        }
        
        entries.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
    }

    public void saveLeaderboard() {
        File file = new File(LEADERBOARD_FILE);
        System.out.println("[DEBUG] Saving leaderboard to: " + file.getAbsolutePath());
        
        Properties props = new Properties();
        
        String classicData = saveModeScores(leaderboards.get(DifficultyManager.GameMode.CLASSIC));
        props.setProperty("classic", classicData);
        System.out.println("[DEBUG] Saving classic: " + classicData);
        
        String wallData = saveModeScores(leaderboards.get(DifficultyManager.GameMode.WALL));
        props.setProperty("wall", wallData);
        System.out.println("[DEBUG] Saving wall: " + wallData);
        
        String modernData = saveModeScores(leaderboards.get(DifficultyManager.GameMode.MODERN));
        props.setProperty("modern", modernData);
        System.out.println("[DEBUG] Saving modern: " + modernData);
        
        String mathData = saveModeScores(leaderboards.get(DifficultyManager.GameMode.MATH));
        props.setProperty("math", mathData);
        System.out.println("[DEBUG] Saving math: " + mathData);
        
        try (FileOutputStream fos = new FileOutputStream(LEADERBOARD_FILE)) {
            props.store(fos, "Snake Game Leaderboard");
            System.out.println("[DEBUG] Leaderboard saved successfully");
        } catch (IOException e) {
            System.err.println("[ERROR] Error saving leaderboard: " + e.getMessage());
        }
    }

    private String saveModeScores(List<LeaderboardEntry> entries) {
        StringBuilder sb = new StringBuilder();
        for (LeaderboardEntry entry : entries) {
            if (sb.length() > 0) {
                sb.append(";");
            }
            sb.append(entry.getName()).append(",").append(entry.getScore());
        }
        return sb.toString();
    }
}
