package com.temporallab.model.level;

import com.temporallab.model.entity.Position;

/**
 * Représente les métadonnées et la configuration d'un niveau.
 */
public class Level {

    private int    id;
    private String name;
    private String description;
    private int    orderIndex;   // ordre d'affichage dans la liste des niveaux
    private int    maxLives;
    private int    parTime;      // temps cible en secondes (pour les étoiles)

    // Grille de jeu
    private GameGrid grid;

    // Position de départ du joueur
    private Position playerStart;

    // Statistiques de complétion
    private boolean completed;

    public Level(int id, String name, int orderIndex) {
        this.id         = id;
        this.name       = name;
        this.orderIndex = orderIndex;
        this.maxLives   = 5;
        this.parTime    = 120;
        this.completed  = false;
    }

    // ===== GETTERS / SETTERS =====

    public int      getId()                     { return id; }
    public String   getName()                   { return name; }
    public String   getDescription()            { return description; }
    public int      getOrderIndex()             { return orderIndex; }
    public int      getMaxLives()               { return maxLives; }
    public int      getParTime()                { return parTime; }
    public GameGrid getGrid()                   { return grid; }
    public Position getPlayerStart()            { return playerStart; }
    public boolean  isCompleted()               { return completed; }

    public void setId(int id)                          { this.id = id; }
    public void setName(String name)                   { this.name = name; }
    public void setDescription(String desc)            { this.description = desc; }
    public void setOrderIndex(int idx)                 { this.orderIndex = idx; }
    public void setMaxLives(int maxLives)              { this.maxLives = maxLives; }
    public void setParTime(int parTime)                { this.parTime = parTime; }
    public void setGrid(GameGrid grid)                 { this.grid = grid; }
    public void setPlayerStart(Position pos)           { this.playerStart = pos; }
    public void setCompleted(boolean completed)        { this.completed = completed; }

    /**
     * Calcule le nombre d'étoiles obtenues (1 à 3) selon le nombre de vies utilisées.
     */
    public int getStars(int livesUsed) {
        if (livesUsed <= 1)            return 3;
        if (livesUsed <= maxLives / 2) return 2;
        return 1;
    }

    @Override
    public String toString() {
        return "Level{id=" + id + ", name='" + name + "', order=" + orderIndex + "}";
    }
}
