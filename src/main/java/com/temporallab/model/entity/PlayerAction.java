package com.temporallab.model.entity;

/**
 * Représente une action enregistrée du joueur à un tick donné.
 * Ces actions sont rejouées par les clones dans les vies suivantes.
 */
public class PlayerAction {

    public enum ActionType {
        MOVE,
        WAIT
    }

    private final int       tick;
    private final ActionType type;
    private final Direction  direction; // null si non-déplacement

    public PlayerAction(int tick, ActionType type, Direction direction) {
        this.tick      = tick;
        this.type      = type;
        this.direction = direction;
    }

    // --- Factories ---

    public static PlayerAction move(int tick, Direction dir) {
        return new PlayerAction(tick, ActionType.MOVE, dir);
    }

    public static PlayerAction wait(int tick) {
        return new PlayerAction(tick, ActionType.WAIT, Direction.NONE);
    }

    // --- Getters ---

    public int getTick()            { return tick; }
    public ActionType getType()     { return type; }
    public Direction getDirection() { return direction; }

    @Override
    public String toString() {
        return "PlayerAction{tick=" + tick + ", type=" + type + ", dir=" + direction + "}";
    }
}
