package com.temporallab.model.entity;

import java.util.Objects;

/**
 * Représente une position (colonne, ligne) sur la grille 2D.
 * Immuable.
 */
public final class Position {

    public final int x; // colonne
    public final int y; // ligne

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Retourne la nouvelle position après déplacement dans la direction donnée.
     */
    public Position translate(Direction dir) {
        return new Position(x + dir.dx, y + dir.dy);
    }

    /**
     * Calcule la distance de Manhattan entre deux positions.
     */
    public int manhattanDistance(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position p = (Position) o;
        return x == p.x && y == p.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
