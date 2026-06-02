package com.temporallab.model.level;

import com.temporallab.config.AppConfig;
import com.temporallab.model.entity.Position;
import com.temporallab.model.entity.TileType;

import java.util.ArrayList;
import java.util.List;

/**
 * Charge et construit les niveaux du jeu.
 * En production, les données viennent de la base SQLite.
 * Pour les tests, les niveaux sont codés en dur ici.
 */
public class LevelLoader {

    /**
     * Retourne tous les niveaux disponibles (avec leurs grilles).
     * Cette méthode est utilisée comme fallback si la BD est vide.
     */
    public static List<Level> loadBuiltInLevels() {
        List<Level> levels = new ArrayList<>();
        levels.add(buildLevel1());
        levels.add(buildLevel2());
        levels.add(buildLevel3());
        return levels;
    }

    // ======================================================
    // NIVEAU 1 – "Le Premier Pas"
    // Objectif : comprendre la mécanique de base (bouton → porte)
    // ======================================================
    private static Level buildLevel1() {
        Level level = new Level(1, "Le Premier Pas", 1);
        level.setDescription("Appuyez sur le bouton pour ouvrir la porte. Mais vous serez mort avant... utilisez votre clone !");
        level.setMaxLives(3);
        level.setParTime(60);

        int cols = AppConfig.GRID_COLS;
        int rows = AppConfig.GRID_ROWS;
        GameGrid grid = new GameGrid(cols, rows);

        // Remplissage : tout en mur d'abord
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid.setTile(new Position(c, r), TileType.WALL);

        // Couloir principal (ligne 6)
        for (int c = 1; c <= 14; c++)
            grid.setTile(new Position(c, 6), TileType.FLOOR);

        // Couloir vers le bouton (colonne 3, lignes 4-6)
        for (int r = 4; r <= 6; r++)
            grid.setTile(new Position(3, r), TileType.FLOOR);

        // Bouton
        grid.setTile(new Position(3, 4), TileType.BUTTON);

        // Porte fermée
        grid.setTile(new Position(9, 6), TileType.DOOR_CLOSED);

        // Pique mortelle (force le joueur à mourir en vie 1)
        grid.setTile(new Position(6, 6), TileType.SPIKE);

        // Sortie
        grid.setTile(new Position(14, 6), TileType.EXIT);

        // Liaison bouton → porte
        grid.linkButtonToDoor(new Position(3, 4), new Position(9, 6));

        grid.saveInitialState();
        level.setGrid(grid);
        level.setPlayerStart(new Position(1, 6));

        return level;
    }

    // ======================================================
    // NIVEAU 2 – "Double Jeu"
    // Objectif : deux boutons, deux portes, coordination à 3
    // ======================================================
    private static Level buildLevel2() {
        Level level = new Level(2, "Double Jeu", 2);
        level.setDescription("Deux boutons, deux portes. Il faut deux clones pour les maintenir ouverts simultanément.");
        level.setMaxLives(5);
        level.setParTime(120);

        int cols = AppConfig.GRID_COLS;
        int rows = AppConfig.GRID_ROWS;
        GameGrid grid = new GameGrid(cols, rows);

        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid.setTile(new Position(c, r), TileType.WALL);

        // Couloir bas
        for (int c = 1; c <= 14; c++)
            grid.setTile(new Position(c, 8), TileType.FLOOR);

        // Couloir haut
        for (int c = 1; c <= 14; c++)
            grid.setTile(new Position(c, 3), TileType.FLOOR);

        // Connexions verticales
        for (int r = 3; r <= 8; r++) {
            grid.setTile(new Position(1, r), TileType.FLOOR);
        }

        // Couloirs vers boutons
        for (int r = 3; r <= 5; r++) {
            grid.setTile(new Position(4, r), TileType.FLOOR);
            grid.setTile(new Position(11, r), TileType.FLOOR);
        }

        // Boutons
        grid.setTile(new Position(4, 3),  TileType.BUTTON);
        grid.setTile(new Position(11, 3), TileType.BUTTON);

        // Portes fermées
        grid.setTile(new Position(6, 8),  TileType.DOOR_CLOSED);
        grid.setTile(new Position(10, 8), TileType.DOOR_CLOSED);

        // Piques
        grid.setTile(new Position(3, 8), TileType.SPIKE);
        grid.setTile(new Position(8, 8), TileType.SPIKE);

        // Sortie
        grid.setTile(new Position(14, 8), TileType.EXIT);

        // Liaisons
        grid.linkButtonToDoor(new Position(4, 3),  new Position(6, 8));
        grid.linkButtonToDoor(new Position(11, 3), new Position(10, 8));

        grid.saveInitialState();
        level.setGrid(grid);
        level.setPlayerStart(new Position(1, 8));

        return level;
    }

    // ======================================================
    // NIVEAU 3 – "Couloir des Ombres"
    // Objectif : 2 boutons-plaques + 1 pique détruite par un clone
    // ======================================================
    private static Level buildLevel3() {
        Level level = new Level(3, "Couloir des Ombres", 3);
        level.setDescription("Deux plaques à maintenir, une pique à sacrifier. Vos clones feront le reste.");
        level.setMaxLives(3);
        level.setParTime(200);

        int cols = AppConfig.GRID_COLS;
        int rows = AppConfig.GRID_ROWS;
        GameGrid grid = new GameGrid(cols, rows);

        // Tout en mur
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid.setTile(new Position(c, r), TileType.WALL);

        // Couloir bas (chemin principal)
        for (int c = 1; c <= 14; c++)
            grid.setTile(new Position(c, 10), TileType.FLOOR);

        // Couloir haut
        for (int c = 1; c <= 14; c++)
            grid.setTile(new Position(c, 2), TileType.FLOOR);

        // Montée gauche
        for (int r = 2; r <= 10; r++)
            grid.setTile(new Position(1, r), TileType.FLOOR);


        // Alcôves boutons (1 case au-dessus du couloir haut)
        grid.setTile(new Position(4, 1), TileType.BUTTON);   // bouton 1
        grid.setTile(new Position(11, 1), TileType.BUTTON);  // bouton 2

        // Portes fermées dans le couloir bas
        grid.setTile(new Position(5, 10), TileType.DOOR_CLOSED);
        grid.setTile(new Position(10, 10), TileType.DOOR_CLOSED);

        // Pique entre les deux portes
        grid.setTile(new Position(7, 10), TileType.SPIKE);

        // Sortie
        grid.setTile(new Position(14, 10), TileType.EXIT);

        // Liaisons bouton → porte
        grid.linkButtonToDoor(new Position(4, 1),  new Position(5, 10));
        grid.linkButtonToDoor(new Position(11, 1), new Position(10, 10));

        grid.saveInitialState();
        level.setGrid(grid);
        level.setPlayerStart(new Position(1, 10));

        return level;
    }

    /**
     * Parse une grille depuis une chaîne de caractères (format BD).
     * Chaque caractère représente un type de case.
     * . = FLOOR, # = WALL, B = BUTTON, D = DOOR_CLOSED, E = EXIT,
     * S = SPIKE, K = KEY, L = LOCK, V = VOID
     */
    public static GameGrid parseGrid(String data, int cols, int rows) {
        GameGrid grid = new GameGrid(cols, rows);
        String[] lines = data.split("\n");
        for (int r = 0; r < Math.min(rows, lines.length); r++) {
            String line = lines[r];
            for (int c = 0; c < Math.min(cols, line.length()); c++) {
                char ch = line.charAt(c);
                TileType type = charToTile(ch);
                grid.setTile(new Position(c, r), type);
            }
        }
        grid.saveInitialState();
        return grid;
    }

    private static TileType charToTile(char c) {
        switch (c) {
            case '#': return TileType.WALL;
            case 'B': return TileType.BUTTON;
            case 'D': return TileType.DOOR_CLOSED;
            case 'O': return TileType.DOOR_OPEN;
            case 'E': return TileType.EXIT;
            case 'S': return TileType.SPIKE;
            case 'K': return TileType.KEY;
            case 'L': return TileType.LOCK;
            case 'V': return TileType.VOID;
            default:  return TileType.FLOOR;
        }
    }
}
