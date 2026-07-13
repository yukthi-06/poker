package com.vypeensoft.poker.storage;

import com.vypeensoft.poker.utils.FileUtils;
import com.vypeensoft.poker.utils.JsonUtils;

public class StatisticsManager {
    private static final String STATS_FILE = FileUtils.STATS_DIR + "statistics.json";

    public static class Statistics {
        public int gamesPlayed = 0;
        public int gamesWon = 0;
        public int gamesLost = 0;
        public int totalChipsWon = 0;
        public int totalChipsLost = 0;
        public int biggestPot = 0;
        public String bestHand = "NONE";
        public int longestWinningStreak = 0;
        
        public int currentWinningStreak = 0;
    }

    private Statistics currentStats;
    private static StatisticsManager instance;

    private StatisticsManager() {
        FileUtils.ensureDirectoriesExist();
        load();
    }

    public static synchronized StatisticsManager getInstance() {
        if (instance == null) {
            instance = new StatisticsManager();
        }
        return instance;
    }

    public void load() {
        Statistics loaded = JsonUtils.loadJson(STATS_FILE, Statistics.class);
        if (loaded != null) {
            currentStats = loaded;
        } else {
            currentStats = new Statistics();
            save();
        }
    }

    public void save() {
        JsonUtils.saveJson(STATS_FILE, currentStats);
    }

    public Statistics getStats() {
        return currentStats;
    }
    
    public void recordWin(int potWon) {
        currentStats.gamesPlayed++;
        currentStats.gamesWon++;
        currentStats.totalChipsWon += potWon;
        currentStats.currentWinningStreak++;
        if (currentStats.currentWinningStreak > currentStats.longestWinningStreak) {
            currentStats.longestWinningStreak = currentStats.currentWinningStreak;
        }
        if (potWon > currentStats.biggestPot) {
            currentStats.biggestPot = potWon;
        }
        save();
    }
    
    public void recordLoss(int chipsLost) {
        currentStats.gamesPlayed++;
        currentStats.gamesLost++;
        currentStats.totalChipsLost += chipsLost;
        currentStats.currentWinningStreak = 0;
        save();
    }
}
