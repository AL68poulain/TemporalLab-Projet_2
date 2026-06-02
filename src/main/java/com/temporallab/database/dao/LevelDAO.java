package com.temporallab.database.dao;

import com.temporallab.config.AppConfig;
import com.temporallab.database.DatabaseManager;
import com.temporallab.model.entity.Position;
import com.temporallab.model.level.GameGrid;
import com.temporallab.model.level.Level;
import com.temporallab.model.level.LevelLoader;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la table levels.
 * Charge et sauvegarde les niveaux en base.
 */
public class LevelDAO {

    /**
     * Charge tous les niveaux depuis la base de données.
     * Si la BD est vide ou indisponible, charge les niveaux intégrés.
     */
    public List<Level> loadAllLevels() {
        if (!DatabaseManager.getInstance().isConnected()) {
            return LevelLoader.loadBuiltInLevels();
        }

        List<Level> levels = new ArrayList<>();
        String sql = "SELECT * FROM levels ORDER BY order_index ASC";

        try (Statement stmt = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Level level = mapResultSet(rs);
                if (level != null) levels.add(level);
            }

        } catch (SQLException e) {
            System.err.println("[DB] Erreur loadAllLevels : " + e.getMessage());
        }

        // Supp les niveaux sans grille
        levels.removeIf(l -> l.getGrid() == null);

        // Fallback
        if (levels.isEmpty()) {
            System.out.println("[DB] Aucun niveau jouable en BD, chargement des niveaux intégrés.");
            List<Level> builtIn = LevelLoader.loadBuiltInLevels();
            insertBuiltInLevels(builtIn);
            return builtIn;
        }

        return levels;
    }

    private Level mapResultSet(ResultSet rs) throws SQLException {
        int    id         = rs.getInt("id");
        String name       = rs.getString("name");
        int    orderIndex = rs.getInt("order_index");

        Level level = new Level(id, name, orderIndex);
        level.setDescription(rs.getString("description"));
        level.setMaxLives(rs.getInt("max_lives"));
        level.setParTime(rs.getInt("par_time"));

        // Chargement de la grille
        String gridData = rs.getString("grid_data");
        int cols = rs.getInt("grid_cols");
        int rows = rs.getInt("grid_rows");
        int sx   = rs.getInt("player_start_x");
        int sy   = rs.getInt("player_start_y");

        if (gridData != null && !gridData.isEmpty() && cols > 0 && rows > 0) {
            GameGrid grid = LevelLoader.parseGrid(gridData, cols, rows);
            loadButtonDoorLinks(id, grid);
            level.setGrid(grid);
            level.setPlayerStart(new Position(sx, sy));
        }

        return level;
    }

    private void loadButtonDoorLinks(int levelId, GameGrid grid) {
        String sql = "SELECT button_x, button_y, door_x, door_y FROM button_door_links WHERE level_id = ?";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, levelId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Position btn  = new Position(rs.getInt("button_x"), rs.getInt("button_y"));
                Position door = new Position(rs.getInt("door_x"),   rs.getInt("door_y"));
                grid.linkButtonToDoor(btn, door);
            }
        } catch (SQLException e) {
            System.err.println("[DB] Erreur loadButtonDoorLinks : " + e.getMessage());
        }
    }

    /**
     * Insère les niveaux dans la bdd si inexistant.
     */
    private void insertBuiltInLevels(List<Level> levels) {
        String sql = """
            INSERT OR IGNORE INTO levels (id, name, description, order_index, max_lives, par_time)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            for (Level level : levels) {
                stmt.setInt(1, level.getId());
                stmt.setString(2, level.getName());
                stmt.setString(3, level.getDescription());
                stmt.setInt(4, level.getOrderIndex());
                stmt.setInt(5, level.getMaxLives());
                stmt.setInt(6, level.getParTime());
                stmt.executeUpdate();
            }
            System.out.println("[DB] Niveaux intégrés insérés en base.");
        } catch (SQLException e) {
            System.err.println("[DB] Erreur insertBuiltInLevels : " + e.getMessage());
        }
    }
}
