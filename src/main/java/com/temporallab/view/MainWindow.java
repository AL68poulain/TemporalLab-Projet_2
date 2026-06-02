package com.temporallab.view;

import com.temporallab.config.AppConfig;
import com.temporallab.controller.GameController;
import com.temporallab.model.level.Level;
import com.temporallab.view.panel.MenuPanel;

import javax.swing.*;
import java.awt.*;

/**
 * Fenêtre principale de l'application.
 * Gère le CardLayout pour naviguer entre le menu et le jeu.
 * C'est la vue racine de l'architecture MVC.
 */
public class MainWindow extends JFrame {

    private static final String CARD_MENU = "MENU";
    private static final String CARD_GAME = "GAME";

    private final CardLayout cardLayout;
    private final JPanel     cardPanel;

    private GamePanel        currentGamePanel;

    public MainWindow() {
        super(AppConfig.GAME_TITLE);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(AppConfig.WINDOW_WIDTH, AppConfig.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setResizable(true);

        // Icône (si disponible)
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/icon.png"));
            setIconImage(icon.getImage());
        } catch (Exception ignored) {}

        // Layout principal
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(new Color(10, 10, 26));
        add(cardPanel);

        // Le menu sera ajouté par le contrôleur via showMenuPanel()
    }

    /**
     * Affiche le menu principal.
     * Appelé par le contrôleur au démarrage et après un retour au menu.
     */
    public void showMenuPanel(GameController controller) {
        // Retire l'ancien menu si existant
        Component existing = findCard(CARD_MENU);
        if (existing != null) cardPanel.remove(existing);

        MenuPanel menu = new MenuPanel(controller);
        cardPanel.add(menu, CARD_MENU);
        cardLayout.show(cardPanel, CARD_MENU);
        cardPanel.revalidate();
    }

    /**
     * Affiche et retourne le panneau de jeu pour un niveau donné.
     */
    public GamePanel showGamePanel(Level level) {
        // Retire le panneau de jeu précédent
        Component existing = findCard(CARD_GAME);
        if (existing != null) cardPanel.remove(existing);

        currentGamePanel = new GamePanel(level);
        cardPanel.add(currentGamePanel, CARD_GAME);
        cardLayout.show(cardPanel, CARD_GAME);
        cardPanel.revalidate();
        currentGamePanel.requestFocusInWindow();

        return currentGamePanel;
    }

    /**
     * Cherche un composant par son nom de carte.
     */
    private Component findCard(String name) {
        for (Component c : cardPanel.getComponents()) {
            if (name.equals(c.getName())) return c;
        }
        return null;
    }

    public GamePanel getCurrentGamePanel() { return currentGamePanel; }
}
