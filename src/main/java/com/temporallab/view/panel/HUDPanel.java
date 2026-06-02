package com.temporallab.view.panel;

import com.temporallab.model.level.Level;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * HUD (Heads-Up Display) affiché en haut de l'écran de jeu.
 * Affiche : le nom du niveau, les vies restantes, le timer, le nombre de clones.
 */
public class HUDPanel extends JPanel {

    private final JLabel levelNameLabel;
    private final JLabel livesLabel;
    private final JLabel timerLabel;
    private final JLabel clonesLabel;
    private final JLabel controlsLabel;

    private static final Color HUD_BG     = new Color(10, 10, 26, 240);
    private static final Color HUD_BORDER = new Color(0, 229, 255, 80);
    private static final Color COLOR_CYAN = new Color(0, 229, 255);
    private static final Color COLOR_ORANGE = new Color(255, 107, 53);

    public HUDPanel(Level level) {
        setLayout(new BorderLayout());
        setBackground(HUD_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, HUD_BORDER),
            new EmptyBorder(6, 16, 6, 16)
        ));
        setPreferredSize(new Dimension(0, 52));

        // --- Centre : nom du niveau ---
        levelNameLabel = new JLabel(level.getName().toUpperCase(), SwingConstants.CENTER);
        levelNameLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        levelNameLabel.setForeground(Color.WHITE);

        // --- Gauche : vies + clones ---
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        leftPanel.setOpaque(false);

        livesLabel = hudLabel("VIES : 1/3", COLOR_CYAN);
        clonesLabel = hudLabel("CLONES : 0", COLOR_ORANGE);
        leftPanel.add(livesLabel);
        leftPanel.add(clonesLabel);

        // --- Droite : timer + raccourcis ---
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightPanel.setOpaque(false);

        timerLabel    = hudLabel("00:00", Color.LIGHT_GRAY);
        controlsLabel = hudLabel("[E] Interagir  [T] Valider clone  [P] Pause  [R] Restart", new Color(100, 100, 130));
        controlsLabel.setFont(new Font("Monospaced", Font.PLAIN, 10));

        rightPanel.add(controlsLabel);
        rightPanel.add(timerLabel);

        add(leftPanel,      BorderLayout.WEST);
        add(levelNameLabel, BorderLayout.CENTER);
        add(rightPanel,     BorderLayout.EAST);
    }

    private JLabel hudLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Monospaced", Font.BOLD, 13));
        label.setForeground(color);
        return label;
    }

    /**
     * Met à jour les valeurs affichées.
     */
    public void update(int livesUsed, int maxLives, int elapsedSeconds, int clones) {
        livesLabel.setText("VIE " + livesUsed + "/" + maxLives);
        clonesLabel.setText("CLONES : " + clones);
        timerLabel.setText(formatTime(elapsedSeconds));

        // Couleur d'alerte si peu de vies restantes
        int remaining = maxLives - livesUsed;
        if (remaining <= 1) {
            livesLabel.setForeground(new Color(220, 60, 0));
        } else if (remaining <= 2) {
            livesLabel.setForeground(new Color(255, 200, 0));
        } else {
            livesLabel.setForeground(COLOR_CYAN);
        }
    }

    private String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}
