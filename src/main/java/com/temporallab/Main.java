package com.temporallab;

import com.temporallab.controller.GameController;
import com.temporallab.database.DatabaseManager;
import com.temporallab.view.MainWindow;

import javax.swing.*;

/**
 * Point d'entrée principal du jeu "Le Laboratoire Temporel".
 */
public class Main {
    public static void main(String[] args) {
        // Initialisation de la base de données
        DatabaseManager.getInstance().initialize();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) { /* ignore */ }

            MainWindow window = new MainWindow();
            window.setVisible(true);

            // Contrôleur créé après affichage de la fenêtre
            GameController controller = new GameController(window);
            window.showMenuPanel(controller);

            // Fermeture propre de la BD
            Runtime.getRuntime().addShutdownHook(new Thread(() ->
                DatabaseManager.getInstance().close()
            ));
        });
    }
}
