package com.vypeensoft.poker.utils;

import java.io.File;

/**
 * Utility for file and directory management.
 */
public class FileUtils {
    public static final String BASE_DIR = "/sdcard/Vypeensoft/Poker/";
    public static final String SETTINGS_DIR = BASE_DIR + "settings/";
    public static final String STATS_DIR = BASE_DIR + "stats/";
    public static final String SAVE_DIR = BASE_DIR + "save/";

    /**
     * Ensures all necessary directories exist.
     */
    public static void ensureDirectoriesExist() {
        createDir(BASE_DIR);
        createDir(SETTINGS_DIR);
        createDir(STATS_DIR);
        createDir(SAVE_DIR);
    }

    private static void createDir(String path) {
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
