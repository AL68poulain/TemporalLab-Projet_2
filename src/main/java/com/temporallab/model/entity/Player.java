package com.temporallab.model.entity;

import com.temporallab.model.level.GameGrid;

import java.util.ArrayList;
import java.util.List;

/**
 * Le joueur contrôlé en temps réel par l'utilisateur.
 * Enregistre toutes ses actions pour les rejouer plus tard via un Clone.
 */
public class Player extends Entity {

    private final List<PlayerAction> actionHistory;
    private       int               currentTick;
    private       boolean           hasKey;

    private Direction pendingMove;

    public Player(Position startPosition) {
        super(0, startPosition);
        this.actionHistory = new ArrayList<>();
        this.currentTick   = 0;
        this.hasKey        = false;
        this.pendingMove   = null;
    }

    public void queueMove(Direction dir) {
        this.pendingMove = dir;
    }

    // --- Tick principal ---

    @Override
    public void tick(GameGrid grid) {
        if (!alive) return;

        if (pendingMove != null) {
            recordAndMove(pendingMove, grid);
            pendingMove = null;
        } else {
            actionHistory.add(PlayerAction.wait(currentTick));
        }

        currentTick++;
        checkDeath(grid);
    }

    // --- Logique de déplacement ---

    private void recordAndMove(Direction dir, GameGrid grid) {
        Position next = position.translate(dir);
        if (grid.isWalkable(next)) {
            position = next;
            actionHistory.add(PlayerAction.move(currentTick, dir));
            handleTileEffect(grid, next);
        } else if (grid.getTile(next) == TileType.LOCK && hasKey) {
            hasKey = false;
            grid.openLock(next);
            position = next;
            actionHistory.add(PlayerAction.move(currentTick, dir));
        } else {
            actionHistory.add(PlayerAction.wait(currentTick));
        }
    }

    private void handleTileEffect(GameGrid grid, Position pos) {
        if (grid.getTile(pos) == TileType.KEY) {
            hasKey = true;
            grid.collectKey(pos);
        }
    }

    private void checkDeath(GameGrid grid) {
        TileType tile = grid.getTile(position);
        if (tile == TileType.SPIKE || tile == TileType.VOID) {
            kill();
        }
    }

    // --- Réinitialisation ---

    @Override
    public void reset(Position startPos) {
        this.position    = startPos;
        this.alive       = true;
        this.currentTick = 0;
        this.hasKey      = false;
        this.pendingMove = null;
        this.actionHistory.clear();
    }

    // --- Getters ---

    public List<PlayerAction> getActionHistory() { return new ArrayList<>(actionHistory); }
    public int   getCurrentTick()                { return currentTick; }
    public boolean hasKey()                      { return hasKey; }

    /**
     * Teste si le joueur est sur la sortie.
     */
    public boolean isOnExit(GameGrid grid) {
        return grid.getTile(position) == TileType.EXIT;
    }
}
