package com.temporallab.model.entity;

/**
 * Entité de base pour tout objet mobile sur la grille (joueur, clone).
 */
public abstract class Entity {

    protected Position position;
    protected boolean  alive;
    protected int      id;

    public Entity(int id, Position startPosition) {
        this.id       = id;
        this.position = startPosition;
        this.alive    = true;
    }

    // --- Accesseurs ---

    public int      getId()       { return id; }
    public Position getPosition() { return position; }
    public boolean  isAlive()     { return alive; }

    public void setPosition(Position p) { this.position = p; }
    public void kill()                  { this.alive = false; }

    /**
     * Réinitialise l'entité à sa position de départ.
     */
    public abstract void reset(Position startPosition);

    /**
     * Exécute un tick de comportement (déplacement, interaction...).
     */
    public abstract void tick(com.temporallab.model.level.GameGrid grid);
}
