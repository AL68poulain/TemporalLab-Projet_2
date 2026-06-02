package com.temporallab.database;

import com.temporallab.config.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestionnaire de connexion SQLite
 * Gère la connexion et création de table au démarrage.
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {}

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Initialise la connexion et crée les table si elle n'existent pas.
     */
    public void initialize() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + AppConfig.DB_PATH);
            connection.setAutoCommit(true);
            createTables();
            System.out.println("[DB] Base de données initialisée : " + AppConfig.DB_PATH);
        } catch (SQLException e) {
            System.err.println("[DB] Erreur d'initialisation : " + e.getMessage());
            System.err.println("[DB] Le jeu fonctionnera sans persistance.");
        }
    }

    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {

            // --- Niveaux ---
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS levels (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        TEXT    NOT NULL,
                    description TEXT,
                    order_index INTEGER NOT NULL DEFAULT 0,
                    max_lives   INTEGER NOT NULL DEFAULT 5,
                    par_time    INTEGER NOT NULL DEFAULT 120,
                    grid_data   TEXT,
                    grid_cols   INTEGER,
                    grid_rows   INTEGER,
                    player_start_x INTEGER,
                    player_start_y INTEGER
                )
            """);

            // --- Scores / Progression ---
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS scores (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    level_id        INTEGER NOT NULL,
                    lives_used      INTEGER NOT NULL,
                    time_seconds    INTEGER NOT NULL,
                    stars           INTEGER NOT NULL,
                    completed_at    TEXT    NOT NULL DEFAULT (datetime('now')),
                    FOREIGN KEY (level_id) REFERENCES levels(id)
                )
            """);

            // --- Configuration globale ---
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS settings (
                    key     TEXT PRIMARY KEY,
                    value   TEXT NOT NULL
                )
            """);

            // --- Liaisons bouton-porte (pour niveaux chargés depuis BD) ---
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS button_door_links (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    level_id   INTEGER NOT NULL,
                    button_x   INTEGER NOT NULL,
                    button_y   INTEGER NOT NULL,
                    door_x     INTEGER NOT NULL,
                    door_y     INTEGER NOT NULL,
                    FOREIGN KEY (level_id) REFERENCES levels(id)
                )
            """);

            System.out.println("[DB] Tables créées/vérifiées.");
        }
    }

    public Connection getConnection() {
        return connection;
    }

    /**
     * Vérifie la connexion dispo
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connexion fermée.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Erreur fermeture : " + e.getMessage());
        }
    }
}
