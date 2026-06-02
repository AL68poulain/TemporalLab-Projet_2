package com.temporallab.view;

import com.temporallab.config.AppConfig;
import com.temporallab.model.GameState;
import com.temporallab.model.level.Level;
import com.temporallab.view.component.GameRenderer;
import com.temporallab.view.panel.HUDPanel;

import javax.swing.*;
import java.awt.*;

/**
 * Panneau principal du jeu.
 * Orchestre le rendu graphique via GameRenderer et l'affichage du HUD.
 */
public class GamePanel extends JPanel {

    private GameState    gameState;
    private GameRenderer renderer;
    private HUDPanel     hudPanel;
    private JPanel       renderArea;

    // Overlays
    private JPanel       overlayPanel;
    private boolean      showDeath;
    private long         deathEffectEnd;

    public GamePanel(Level level) {
        setLayout(new BorderLayout());
        setBackground(new Color(10, 10, 26));

        // Zone de rendu
        renderer   = new GameRenderer(AppConfig.TILE_SIZE);
        renderArea = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                renderer.render(g2, gameState, getWidth(), getHeight());
                if (showDeath && System.currentTimeMillis() < deathEffectEnd) {
                    renderDeathEffect(g2);
                } else {
                    showDeath = false;
                }
            }
        };
        renderArea.setBackground(new Color(10, 10, 26));

        // HUD en haut
        hudPanel = new HUDPanel(level);

        add(hudPanel,   BorderLayout.NORTH);
        add(renderArea, BorderLayout.CENTER);
    }

    // ===== MISE À JOUR =====

    public void setGameState(GameState state) {
        this.gameState = state;
    }

    public void updateHUD() {
        if (gameState != null && hudPanel != null) {
            hudPanel.update(
                gameState.getLivesUsed(),
                gameState.getMaxLives(),
                gameState.getElapsedSeconds(),
                gameState.getCloneCount()
            );
        }
    }

    // ===== EFFETS VISUELS =====

    public void showDeathEffect() {
        showDeath    = true;
        deathEffectEnd = System.currentTimeMillis() + 600;
        repaint();
    }

    private void renderDeathEffect(Graphics2D g2) {
        long remaining = deathEffectEnd - System.currentTimeMillis();
        float alpha = Math.min(1f, remaining / 300f);
        g2.setColor(new Color(255, 0, 60, (int)(120 * alpha)));
        g2.fillRect(0, 0, renderArea.getWidth(), renderArea.getHeight());
    }

    public void setPaused(boolean paused) {
        if (paused) {
            showPauseOverlay();
        } else {
            hideOverlay();
        }
    }

    // ===== ÉCRANS DE FIN =====

    public void showWinScreen(int livesUsed, int elapsed, int stars,
                               Runnable onNext, Runnable onMenu) {
        showOverlay(createWinPanel(livesUsed, elapsed, stars, onNext, onMenu));
    }

    public void showGameOverScreen(Runnable onRestart, Runnable onMenu) {
        showOverlay(createGameOverPanel(onRestart, onMenu));
    }

    private void showPauseOverlay() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JLabel label = new JLabel("PAUSE");
        label.setFont(new Font("Monospaced", Font.BOLD, 48));
        label.setForeground(new Color(0, 229, 255));
        panel.add(label);
        showOverlay(panel);
    }

    private void showOverlay(JPanel content) {
        hideOverlay();

        overlayPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 180));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlayPanel.setOpaque(false);
        overlayPanel.add(content);

        renderArea.setLayout(new OverlayLayout(renderArea));
        renderArea.add(overlayPanel);
        renderArea.revalidate();
        renderArea.repaint();
    }

    private void hideOverlay() {
        if (overlayPanel != null) {
            renderArea.remove(overlayPanel);
            renderArea.setLayout(null);
            renderArea.revalidate();
            renderArea.repaint();
            overlayPanel = null;
        }
    }

    // ===== PANNEAUX DE FIN =====

    private JPanel createWinPanel(int lives, int elapsed, int stars, Runnable onNext, Runnable onMenu) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(15, 15, 35, 220));
        panel.setBorder(BorderFactory.createLineBorder(new Color(0, 229, 255), 2));

        JLabel title = styledLabel("NIVEAU TERMINÉ !", 32, new Color(255, 215, 0));
        JLabel starsLabel = styledLabel(buildStarsText(stars), 28, new Color(255, 215, 0));
        JLabel livesLabel = styledLabel("Vies utilisées : " + lives, 16, Color.WHITE);
        JLabel timeLabel  = styledLabel("Temps : " + formatTime(elapsed), 16, Color.WHITE);

        JButton nextBtn   = gameButton("Niveau suivant →", new Color(0, 200, 100), onNext);
        JButton menuBtn   = gameButton("Menu principal", new Color(60, 100, 180), onMenu);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(starsLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(livesLabel);
        panel.add(timeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(nextBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(menuBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        return panel;
    }

    private JPanel createGameOverPanel(Runnable onRestart, Runnable onMenu) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(30, 5, 5, 220));
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 0, 60), 2));

        JLabel title   = styledLabel("GAME OVER", 36, new Color(220, 0, 60));
        JLabel subtext = styledLabel("Plus de vies disponibles.", 14, Color.LIGHT_GRAY);

        JButton retryBtn = gameButton("Recommencer", new Color(200, 60, 0), onRestart);
        JButton menuBtn  = gameButton("Menu principal", new Color(60, 100, 180), onMenu);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(subtext);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(retryBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(menuBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        return panel;
    }

    // ===== HELPERS =====

    private JLabel styledLabel(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Monospaced", Font.BOLD, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JButton gameButton(String text, Color bgColor, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    private String buildStarsText(int stars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(i < stars ? "★" : "☆");
        return sb.toString();
    }

    private String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
