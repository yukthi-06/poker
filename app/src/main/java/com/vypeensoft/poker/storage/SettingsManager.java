package com.vypeensoft.poker.storage;

import com.vypeensoft.poker.utils.FileUtils;
import com.vypeensoft.poker.utils.JsonUtils;

public class SettingsManager {
    private static final String SETTINGS_FILE = FileUtils.SETTINGS_DIR + "settings.json";

    public static class Settings {
        public boolean music = true;
        public boolean sound = true;
        public String difficulty = "MEDIUM";
        public int startingChips = 1000;
        public boolean animations = true;
        public boolean showHints = true;
        public String theme = "CLASSIC";
    }

    private Settings currentSettings;
    
    private static SettingsManager instance;

    private SettingsManager() {
        FileUtils.ensureDirectoriesExist();
        load();
    }

    public static synchronized SettingsManager getInstance() {
        if (instance == null) {
            instance = new SettingsManager();
        }
        return instance;
    }

    public void load() {
        Settings loaded = JsonUtils.loadJson(SETTINGS_FILE, Settings.class);
        if (loaded != null) {
            currentSettings = loaded;
        } else {
            resetDefaults();
        }
    }

    public void save() {
        JsonUtils.saveJson(SETTINGS_FILE, currentSettings);
    }

    public void resetDefaults() {
        currentSettings = new Settings();
        save();
    }

    public Settings getSettings() {
        return currentSettings;
    }
}
