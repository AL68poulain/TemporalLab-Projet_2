package com.temporallab.model.level;

import com.temporallab.model.entity.Position;
import com.temporallab.model.entity.TileType;

import java.util.*;

/**
 * Grille de jeu 2D.
 * Gère les cases, les boutons, les portes, les clés et les effets de terrain.
 * Supporte le snapshot/restore pour réinitialiser l'état entre les vies.
 */
public class GameGrid {

    private final int       cols;
    private final int       rows;
    private final TileType[][] tiles;        // état courant
    private final TileType[][] initialTiles; // état initial (pour reset)

    // Association bouton → liste de portes qu'il contrôle
    private final Map<Position, List<Position>> buttonDoorLinks;

    // Suivi de l'état des boutons (pressés ou non)
    private final Set<Position> pressedButtons;

    public GameGrid(int cols, int rows) {
        this.cols       = cols;
        this.rows       = rows;
        this.tiles      = new TileType[rows][cols];
        this.initialTiles = new TileType[rows][cols];
        this.buttonDoorLinks = new HashMap<>();
        this.pressedButtons  = new HashSet<>();

        // Remplissage par défaut : tout en FLOOR
        for (TileType[] row : tiles) {
            Arrays.fill(row, TileType.FLOOR);
        }
    }

    // ===== ACCÈS AUX CASES =====

    public TileType getTile(Position pos) {
        if (!isInBounds(pos)) return TileType.WALL;
        return tiles[pos.y][pos.x];
    }

    public void setTile(Position pos, TileType type) {
        if (!isInBounds(pos)) return;
        tiles[pos.y][pos.x] = type;
    }

    public boolean isInBounds(Position pos) {
        return pos.x >= 0 && pos.x < cols && pos.y >= 0 && pos.y < rows;
    }

    public boolean isWalkable(Position pos) {
        if (!isInBounds(pos)) return false;
        TileType t = getTile(pos);
        return t == TileType.FLOOR
            || t == TileType.BUTTON
            || t == TileType.DOOR_OPEN
            || t == TileType.EXIT
            || t == TileType.SPIKE
            || t == TileType.VOID
            || t == TileType.KEY;
    }

    // ===== LIAISONS BOUTON ↔ PORTE =====

    public void linkButtonToDoor(Position button, Position door) {
        buttonDoorLinks.computeIfAbsent(button, k -> new ArrayList<>()).add(door);
    }

    /**
     * Recalcule l'état de tous les boutons en fonction des positions occupées.
     * Un bouton est actif (porte ouverte) tant qu'une entité se tient dessus.
     * Appelé une fois par tick, avant le déplacement des entités.
     */
    public void recalculateButtonStates(java.util.List<Position> occupiedPositions) {
        // Remettre toutes les portes liées à leur état initial
        for (Map.Entry<Position, List<Position>> entry : buttonDoorLinks.entrySet()) {
            for (Position door : entry.getValue()) {
                setTile(door, initialTiles[door.y][door.x]);
            }
        }
        pressedButtons.clear();

        // Ouvrir les portes dont le bouton est occupé
        for (Position pos : occupiedPositions) {
            if (getTile(pos) == TileType.BUTTON) {
                pressedButtons.add(pos);
                for (Position door : buttonDoorLinks.getOrDefault(pos, Collections.emptyList())) {
                    setTile(door, TileType.DOOR_OPEN);
                }
            }
        }
    }

    public boolean isButtonPressed(Position pos) {
        return pressedButtons.contains(pos);
    }

    // ===== CLÉS ET VERROUS =====

    public void collectKey(Position pos) {
        setTile(pos, TileType.FLOOR);
    }

    public void openLock(Position pos) {
        setTile(pos, TileType.DOOR_OPEN);
    }

    // ===== SNAPSHOT / RESTORE =====

    /**
     * Sauvegarde l'état initial de la grille (appelé une fois après construction).
     */
    public void saveInitialState() {
        for (int r = 0; r < rows; r++) {
            System.arraycopy(tiles[r], 0, initialTiles[r], 0, cols);
        }
    }

    /**
     * Restaure la grille à son état initial (appelé entre les vies).
     * Les clones peuvent cependant modifier l'état via leurs actions rejouées.
     */
    public void restore() {
        for (int r = 0; r < rows; r++) {
            System.arraycopy(initialTiles[r], 0, tiles[r], 0, cols);
        }
        pressedButtons.clear();
    }

    // ===== GETTERS =====

    public int getCols() { return cols; }
    public int getRows() { return rows; }

    public Map<Position, List<Position>> getButtonDoorLinks() {
        return Collections.unmodifiableMap(buttonDoorLinks);
    }
}
