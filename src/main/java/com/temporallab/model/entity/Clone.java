package com.temporallab.model.entity;

import com.temporallab.model.level.GameGrid;

import java.util.List;

/**
 * Clone qui rejoue automatiquement les actions.
 * Plusieurs clones peuvent coexister simultanément.
 */
public class Clone extends Entity {

    private final Position           startPosition;
    private final List<PlayerAction> recordedActions;
    private       int                currentTick;
    private       boolean            hasKey;
    private final int                lifeIndex; // numéro de la vie enregistrée

    public Clone(int id, int lifeIndex, Position startPosition, List<PlayerAction> recordedActions) {
        super(id, startPosition);
        this.lifeIndex       = lifeIndex;
        this.startPosition   = startPosition;
        this.recordedActions = recordedActions;
        this.currentTick     = 0;
        this.hasKey          = false;
    }

    @Override
    public void tick(GameGrid grid) {
        if (!alive) return;
        if (hasFinishedReplay()) return; // Clone figé sur place, reste visible

        PlayerAction action = getActionForTick(currentTick);

        if (action != null) {
            executeAction(action, grid);
        }

        currentTick++;
        checkDeath(grid);
    }

    private PlayerAction getActionForTick(int tick) {
        for (PlayerAction a : recordedActions) {
            if (a.getTick() == tick) return a;
        }
        return null;
    }

    private void executeAction(PlayerAction action, GameGrid grid) {
        switch (action.getType()) {
            case MOVE:
                Position next = position.translate(action.getDirection());
                if (grid.isWalkable(next)) {
                    position = next;
                    handleTileEffect(grid, next);
                } else if (grid.getTile(next) == TileType.LOCK && hasKey) {
                    hasKey = false;
                    grid.openLock(next);
                    position = next;
                }
                break;

            case WAIT:
            default:
                break;
        }
    }

    private void handleTileEffect(GameGrid grid, Position pos) {
        TileType tile = grid.getTile(pos);
        if (tile == TileType.KEY) {
            hasKey = true;
            grid.collectKey(pos);
        } else if (tile == TileType.LOCK && hasKey) {
            hasKey = false;
            grid.openLock(pos);
        }
    }

    private void checkDeath(GameGrid grid) {
        TileType tile = grid.getTile(position);
        if (tile == TileType.SPIKE) {
            grid.setTile(position, TileType.FLOOR); // le clone sacrifice détruit la pique
        } else if (tile == TileType.VOID) {
            kill();
        }
    }

    @Override
    public void reset(Position startPos) {
        this.position    = startPos;
        this.alive       = true;
        this.currentTick = 0;
        this.hasKey      = false;
    }

    public int getLifeIndex() { return lifeIndex; }

    /**
     * Indique si ce clone a fini de rejouer toutes ses actions enregistrées.
     */
    public boolean hasFinishedReplay() {
        if (recordedActions.isEmpty()) return true;
        int maxTick = recordedActions.stream().mapToInt(PlayerAction::getTick).max().orElse(0);
        return currentTick > maxTick;
    }
}
