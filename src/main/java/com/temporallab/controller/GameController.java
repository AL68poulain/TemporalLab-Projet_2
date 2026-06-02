package com.temporallab.controller;

import com.temporallab.config.AppConfig;
import com.temporallab.database.dao.LevelDAO;
import com.temporallab.database.dao.ScoreDAO;
import com.temporallab.model.GameState;
import com.temporallab.model.entity.Direction;
import com.temporallab.model.level.Level;
import com.temporallab.view.GamePanel;
import com.temporallab.view.MainWindow;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Contrôleur principal
 * Gére la boucle de jeu (Timer Swing)
 * Traduire les entré clavier en actions
 * Orchestre les transitions entre états (vie, mort, victoire)
 * Déclenche les sauvegarde sur bdd
 * Notifie la vue des changements d'état
 */
public class GameController {

    // --- Références MVC ---
    private final MainWindow   mainWindow;
    private       GamePanel    gamePanel;
    private       GameState    gameState;

    // --- Données ---
    private final LevelDAO     levelDAO;
    private final ScoreDAO     scoreDAO;
    private       List<Level>  allLevels;
    private       int          currentLevelIndex;

    // --- Boucle de jeu ---
    private Timer  gameLoop;
    private boolean isPaused;

    // --- Gestion des touches maintenues ---
    private Direction heldDirection;

    public GameController(MainWindow mainWindow) {
        this.mainWindow        = mainWindow;
        this.levelDAO          = new LevelDAO();
        this.scoreDAO          = new ScoreDAO();
        this.currentLevelIndex = 0;
        this.isPaused          = false;

        loadLevels();
    }

    // ===== CHARGEMENT =====

    private void loadLevels() {
        allLevels = levelDAO.loadAllLevels();
        System.out.println("[Controller] " + allLevels.size() + " niveaux chargés.");
    }

    public List<Level> getAllLevels() {
        return allLevels;
    }

    // ===== DÉMARRAGE D'UN NIVEAU =====

    public void startLevel(int levelIndex) {
        if (levelIndex < 0 || levelIndex >= allLevels.size()) return;

        // Arrêt de la boucle précédente
        stopGameLoop();

        currentLevelIndex = levelIndex;
        Level level = allLevels.get(levelIndex);

        // Création de l'état
        gameState = new GameState(level);

        // Affichage du panneau
        gamePanel = mainWindow.showGamePanel(level);
        gamePanel.setGameState(gameState);

        // Écoute du clavier
        setupKeyboardListener();

        // Démarrage de la boucle
        startGameLoop();

        System.out.println("[Controller] Niveau démarré : " + level.getName());
    }

    // ===== Boucle du jeu =====

    private void startGameLoop() {
        gameLoop = new Timer(AppConfig.TICK_RATE_MS, e -> gameTick());
        gameLoop.start();
    }

    private void stopGameLoop() {
        if (gameLoop != null) {
            gameLoop.stop();
            gameLoop = null;
        }
    }

    private void gameTick() {
        if (gameState == null || isPaused) return;

        // Injection des entrées maintenues
        if (heldDirection != null) {
            gameState.playerMove(heldDirection);
        }

        // Avancer le modèle
        gameState.tick();

        // Analyse de l'état post-tick
        switch (gameState.getPhase()) {
            case DEAD:
                handlePlayerDead();
                break;
            case WIN:
                handleWin();
                break;
            case GAME_OVER:
                handleGameOver();
                break;
            default:
                break;
        }

        // Mise à jour de la vue
        if (gamePanel != null) {
            gamePanel.repaint();
            gamePanel.updateHUD();
        }
    }

    // ===== TRANSITIONS D'ÉTAT =====

    private void handlePlayerDead() {
        // Courte pause visuelle avant la prochaine vie
        stopGameLoop();

        Timer deathPause = new Timer(800, e -> {
            gameState.startNextLife();
            startGameLoop();
        });
        deathPause.setRepeats(false);
        deathPause.start();

        if (gamePanel != null) {
            gamePanel.showDeathEffect();
        }
    }

    private void handleWin() {
        stopGameLoop();

        Level level     = allLevels.get(currentLevelIndex);
        int livesUsed   = gameState.getLivesUsed();
        int elapsed     = gameState.getElapsedSeconds();
        int stars       = level.getStars(livesUsed);

        // Sauvegarde du score
        scoreDAO.saveScore(level.getId(), livesUsed, elapsed, stars);

        // Mise à jour du modèle de niveau
        level.setCompleted(true);

        System.out.println("[Controller] Niveau terminé ! Étoiles : " + stars);

        if (gamePanel != null) {
            gamePanel.showWinScreen(livesUsed, elapsed, stars, this::goToNextLevel, this::returnToMenu);
        }
    }

    private void handleGameOver() {
        stopGameLoop();
        System.out.println("[Controller] Game Over.");

        if (gamePanel != null) {
            gamePanel.showGameOverScreen(this::restartCurrentLevel, this::returnToMenu);
        }
    }

    // ===== ACTIONS DE NAVIGATION =====

    public void restartCurrentLevel() {
        startLevel(currentLevelIndex);
    }

    public void goToNextLevel() {
        int next = currentLevelIndex + 1;
        if (next < allLevels.size()) {
            startLevel(next);
        } else {
            returnToMenu();
        }
    }

    public void returnToMenu() {
        stopGameLoop();
        mainWindow.showMenuPanel(this);
    }

    public void togglePause() {
        isPaused = !isPaused;
        if (gamePanel != null) {
            gamePanel.setPaused(isPaused);
        }
    }

    // ===== CLAVIER =====

    private void setupKeyboardListener() {
        if (gamePanel == null) return;

        // Supprime les anciens listeners
        for (java.awt.event.KeyListener kl : gamePanel.getKeyListeners()) {
            gamePanel.removeKeyListener(kl);
        }

        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPressed(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                handleKeyReleased(e.getKeyCode());
            }
        });

        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();
    }

    private void handleKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:    case KeyEvent.VK_Z: heldDirection = Direction.UP;    break;
            case KeyEvent.VK_DOWN:  case KeyEvent.VK_S: heldDirection = Direction.DOWN;  break;
            case KeyEvent.VK_LEFT:  case KeyEvent.VK_Q: heldDirection = Direction.LEFT;  break;
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: heldDirection = Direction.RIGHT; break;
            case KeyEvent.VK_T:     gameState.commitAsClone();                            break;
            case KeyEvent.VK_P:     togglePause();                                        break;
            case KeyEvent.VK_R:     restartCurrentLevel();                                break;
            case KeyEvent.VK_ESCAPE: returnToMenu();                                      break;
        }
    }

    private void handleKeyReleased(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:    case KeyEvent.VK_Z:
                if (heldDirection == Direction.UP)    heldDirection = null; break;
            case KeyEvent.VK_DOWN:  case KeyEvent.VK_S:
                if (heldDirection == Direction.DOWN)  heldDirection = null; break;
            case KeyEvent.VK_LEFT:  case KeyEvent.VK_Q:
                if (heldDirection == Direction.LEFT)  heldDirection = null; break;
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D:
                if (heldDirection == Direction.RIGHT) heldDirection = null; break;
        }
    }

    // ===== GETTERS =====

    public GameState getGameState()     { return gameState; }
    public int getCurrentLevelIndex()   { return currentLevelIndex; }
    public ScoreDAO getScoreDAO()       { return scoreDAO; }
}
