package com.temporallab.database.dao;

import com.temporallab.database.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la table scores.
 * Gère la sauvegarde des scores.
 */
public class ScoreDAO {

    /**
     * Enregistre un score.
     */
    public void saveScore(int levelId, int livesUsed, int timeSeconds, int stars) {
        if (!DatabaseManager.getInstance().isConnected()) return;

        String sql = "INSERT INTO scores (level_id, lives_used, time_seconds, stars) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, levelId);
            stmt.setInt(2, livesUsed);
            stmt.setInt(3, timeSeconds);
            stmt.setInt(4, stars);
            stmt.executeUpdate();
            System.out.println("[DB] Score sauvegardé : niveau " + levelId + ", vies=" + livesUsed + ", étoiles=" + stars);
        } catch (SQLException e) {
            System.err.println("[DB] Erreur saveScore : " + e.getMessage());
        }
    }

    /**
     * Retourne le meilleur score (moins de vies) pour un niveau donné.
     * Retourne null si aucun score.
     */
    public ScoreRecord getBestScore(int levelId) {
        if (!DatabaseManager.getInstance().isConnected()) return null;

        String sql = """
            SELECT lives_used, time_seconds, stars, completed_at
            FROM scores
            WHERE level_id = ?
            ORDER BY stars DESC, lives_used ASC, time_seconds ASC
            LIMIT 1
        """;
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, levelId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new ScoreRecord(
                    levelId,
                    rs.getInt("lives_used"),
                    rs.getInt("time_seconds"),
                    rs.getInt("stars"),
                    rs.getString("completed_at")
                );
            }
        } catch (SQLException e) {
            System.err.println("[DB] Erreur getBestScore : " + e.getMessage());
        }
        return null;
    }

    /**
     * Retourne tous les scores pour un niveau.
     */
    public List<ScoreRecord> getAllScores(int levelId) {
        List<ScoreRecord> list = new ArrayList<>();
        if (!DatabaseManager.getInstance().isConnected()) return list;

        String sql = "SELECT lives_used, time_seconds, stars, completed_at FROM scores WHERE level_id = ? ORDER BY completed_at DESC";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, levelId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new ScoreRecord(
                    levelId,
                    rs.getInt("lives_used"),
                    rs.getInt("time_seconds"),
                    rs.getInt("stars"),
                    rs.getString("completed_at")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DB] Erreur getAllScores : " + e.getMessage());
        }
        return list;
    }

    /**
     * Indique si un niveau a déjà été complété.
     */
    public boolean isLevelCompleted(int levelId) {
        if (!DatabaseManager.getInstance().isConnected()) return false;

        String sql = "SELECT COUNT(*) FROM scores WHERE level_id = ?";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, levelId);
            ResultSet rs = stmt.executeQuery();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // --- Record interne ---

    public static class ScoreRecord {
        public final int    levelId;
        public final int    livesUsed;
        public final int    timeSeconds;
        public final int    stars;
        public final String completedAt;

        public ScoreRecord(int levelId, int livesUsed, int timeSeconds, int stars, String completedAt) {
            this.levelId     = levelId;
            this.livesUsed   = livesUsed;
            this.timeSeconds = timeSeconds;
            this.stars       = stars;
            this.completedAt = completedAt;
        }

        public String formatTime() {
            return String.format("%d:%02d", timeSeconds / 60, timeSeconds % 60);
        }
    }
}
