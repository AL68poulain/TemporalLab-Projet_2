package com.temporallab.model;

import com.temporallab.config.AppConfig;
import com.temporallab.model.entity.*;
import com.temporallab.model.level.GameGrid;
import com.temporallab.model.level.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * État complet d'une session de jeu en cours.
 * Contient le joueur actif, tous les clones, la grille, et les statistiques.
 *
 * C'est le modèle principal de l'architecture MVC.
 */
public class GameState {

    public enum Phase {
        PLAYING,   // Le joueur est en vie et contrôlable
        DEAD,      // Le joueur vient de mourir (transition)
        WIN,       // Le joueur a atteint la sortie
        GAME_OVER  // Plus de vies disponibles
    }

    // --- Niveau et grille ---
    private final Level    level;
    private final GameGrid grid;

    // --- Entités ---
    private Player       player;
    private final List<Clone> clones;

    // --- Progression ---
    private Phase phase;
    private int   livesUsed;       // nombre de vies consommées (= clones créés + 1)
    private int   tickCount;       // tick global depuis le début de la vie courante
    private long  startTimeMs;     // timestamp du début du niveau
    private int   elapsedSeconds;  // secondes écoulées


    public GameState(Level level) {
        this.level         = level;
        this.grid          = level.getGrid();
        this.clones        = new ArrayList<>();
        this.phase         = Phase.PLAYING;
        this.livesUsed     = 1;
        this.tickCount     = 0;
        this.startTimeMs   = System.currentTimeMillis();

        // Création du joueur
        this.player = new Player(level.getPlayerStart());
    }

    // ===== TICK PRINCIPAL =====

    /**
     * Avance l'état du jeu d'un tick.
     * Retourne true si quelque chose a changé (pour déclencher un repaint).
     */
    public boolean tick() {
        if (phase != Phase.PLAYING) return false;

        // Mise à jour du timer
        elapsedSeconds = (int) ((System.currentTimeMillis() - startTimeMs) / 1000);

        // Mise à jour des plaques de pression (positions du tick précédent)
        updateButtonStates();

        // Les clones jouent en premier : ils détruisent les piques avant que le joueur n'arrive
        for (Clone clone : clones) {
            clone.tick(grid);
        }

        // Tick du joueur
        player.tick(grid);

        tickCount++;

        // Vérifications post-tick
        if (!player.isAlive()) {
            handlePlayerDeath();
        } else if (player.isOnExit(grid)) {
            phase = Phase.WIN;
        }

        return true;
    }

    // ===== MORT DU JOUEUR =====

    private void handlePlayerDeath() {
        List<PlayerAction> history = player.getActionHistory();

        if (livesUsed >= level.getMaxLives()) {
            phase = Phase.GAME_OVER;
            return;
        }

        // Création d'un clone à partir de cette vie
        int cloneId   = clones.size() + 1;
        Clone newClone = new Clone(cloneId, livesUsed - 1, level.getPlayerStart(), new ArrayList<>(history));
        clones.add(newClone);

        // Réinitialisation de la grille PUIS replay des clones existants
        // (les clones plus anciens ont déjà modifié la grille lors des vies précédentes)
        resetForNewLife();

        phase = Phase.DEAD; // bref état de transition
    }

    /**
     * Prépare la grille et les entités pour une nouvelle vie.
     * La grille est restaurée à l'état initial, puis les clones sont remis à leur point de départ.
     */
    private void resetForNewLife() {
        grid.restore();

        // Réinitialisation des clones
        for (Clone clone : clones) {
            clone.reset(level.getPlayerStart());
        }

        // Nouveau joueur
        player = new Player(level.getPlayerStart());

        livesUsed++;
        tickCount  = 0;
        phase      = Phase.PLAYING;
    }

    /**
     * Appelé par le contrôleur après l'état DEAD pour reprendre le jeu.
     */
    public void startNextLife() {
        if (phase == Phase.DEAD) {
            phase = Phase.PLAYING;
        }
    }

    // ===== BOUTONS (plaques de pression) =====

    private void updateButtonStates() {
        List<Position> occupied = new ArrayList<>();
        occupied.add(player.getPosition());
        for (Clone clone : clones) {
            if (clone.isAlive()) occupied.add(clone.getPosition());
        }
        grid.recalculateButtonStates(occupied);
    }

    // ===== COMMIT MANUEL (touche T) =====

    /**
     * Permet au joueur de se transformer volontairement en clone sans mourir.
     * Sa vie courante est sauvegardée et un nouveau clone est créé.
     */
    public void commitAsClone() {
        if (phase != Phase.PLAYING) return;
        if (livesUsed >= level.getMaxLives()) {
            phase = Phase.GAME_OVER;
            return;
        }

        List<PlayerAction> history = player.getActionHistory();

        int cloneId = clones.size() + 1;
        Clone newClone = new Clone(cloneId, livesUsed - 1, level.getPlayerStart(), new ArrayList<>(history));
        clones.add(newClone);

        resetForNewLife();
        phase = Phase.DEAD; // transition courte avant de reprendre
    }

    // ===== ENTRÉES JOUEUR =====

    public void playerMove(Direction dir) {
        if (phase == Phase.PLAYING && player.isAlive()) {
            player.queueMove(dir);
        }
    }


    // ===== GETTERS =====

    public Level           getLevel()          { return level; }
    public GameGrid        getGrid()           { return grid; }
    public Player          getPlayer()         { return player; }
    public List<Clone>     getClones()         { return Collections.unmodifiableList(clones); }
    public Phase           getPhase()          { return phase; }
    public int             getLivesUsed()      { return livesUsed; }
    public int             getMaxLives()       { return level.getMaxLives(); }
    public int             getRemainingLives() { return level.getMaxLives() - livesUsed; }
    public int             getTickCount()      { return tickCount; }
    public int             getElapsedSeconds() { return elapsedSeconds; }
    public int             getCloneCount()     { return clones.size(); }

    public boolean isPlaying()  { return phase == Phase.PLAYING; }
    public boolean isWon()      { return phase == Phase.WIN; }
    public boolean isGameOver() { return phase == Phase.GAME_OVER; }
}
