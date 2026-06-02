package com.temporallab.config;

/**
 * Config globale de l'app
 */
public final class AppConfig {

    private AppConfig() {}

    // === FENÊTRE ===
    public static final String GAME_TITLE = "Le Laboratoire Temporel";
    public static final int WINDOW_WIDTH  = 1024;
    public static final int WINDOW_HEIGHT = 768;

    // === GRILLE ===
    public static final int TILE_SIZE    = 48;  // pixels par case
    public static final int GRID_COLS    = 16;
    public static final int GRID_ROWS    = 12;

    // === GAMEPLAY ===
    public static final int TICK_RATE_MS = 100; // ms entre deux ticks

    // === BASE DE DONNÉES ===
    public static final String DB_PATH = "temporal_lab.db";
}
