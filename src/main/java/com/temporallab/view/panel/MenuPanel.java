package com.temporallab.view.panel;

import com.temporallab.controller.GameController;
import com.temporallab.database.dao.ScoreDAO;
import com.temporallab.model.level.Level;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Panneau du menu principal.
 * Affiche le titre, la liste des niveaux et les meilleurs scores.
 */
public class MenuPanel extends JPanel {

    private static final Color BG           = new Color(10, 10, 26);
    private static final Color COLOR_CYAN   = new Color(0, 229, 255);
    private static final Color COLOR_ORANGE = new Color(255, 107, 53);
    private static final Color CARD_BG      = new Color(20, 20, 45);
    private static final Color CARD_BORDER  = new Color(40, 40, 80);

    private final GameController controller;

    public MenuPanel(GameController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(BG);

        add(buildHeader(),   BorderLayout.NORTH);
        add(buildCenter(),   BorderLayout.CENTER);
        add(buildFooter(),   BorderLayout.SOUTH);
    }

    // ===== HEADER =====

    private JPanel buildHeader() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(40, 0, 20, 0));

        // Logo ASCII-art
        JLabel logo = new JLabel("<html><pre style='color:#00e5ff;font-size:22px;font-family:monospace;'>" +
            "╔══╗ ╔══╗ ╔══╗ ╔══╗╔═╗  ╔══╗  ╔══╗  ╔══╗  ╔╗   \n" +
            "║   ║ ║  ║ ║  ║ ║   ║  ║ ╠══╣  ╠═╦╝  ╠══╣  ║║   \n" +
            "╚══╝ ╚══╝ ╚══╝ ╚══╝╚══╝ ╩  ╩  ╩ ╚═  ╩  ╩  ╩╩══╝</pre></html>");
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("LE LABORATOIRE TEMPOREL");
        title.setFont(new Font("Monospaced", Font.BOLD, 28));
        title.setForeground(COLOR_CYAN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Coopérez avec vos clones pour résoudre les énigmes temporelles");
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 13));
        subtitle.setForeground(new Color(120, 180, 220));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(subtitle);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        return panel;
    }

    // ===== CENTRE (niveaux + scores) =====

    private JSplitPane buildCenter() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildLevelGrid(), buildScoresPanel());
        split.setResizeWeight(0.65);
        split.setBorder(null);
        split.setDividerSize(4);
        split.setBackground(BG);
        split.getLeftComponent().setBackground(BG);
        return split;
    }

    // ===== GRILLE DES NIVEAUX =====

    private JScrollPane buildLevelGrid() {
        List<Level> levels = controller.getAllLevels();
        ScoreDAO scoreDAO  = controller.getScoreDAO();

        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
        grid.setBackground(BG);
        grid.setBorder(new EmptyBorder(10, 60, 10, 60));

        for (int i = 0; i < levels.size(); i++) {
            Level level = levels.get(i);
            ScoreDAO.ScoreRecord best = scoreDAO.getBestScore(level.getId());
            grid.add(buildLevelCard(i, level, best));
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBackground(BG);
        scroll.getViewport().setBackground(BG);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private JPanel buildLevelCard(int index, Level level, ScoreDAO.ScoreRecord best) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Numéro
        JLabel num = new JLabel("NIVEAU " + level.getOrderIndex());
        num.setFont(new Font("Monospaced", Font.BOLD, 11));
        num.setForeground(new Color(100, 130, 180));
        num.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Nom
        JLabel name = new JLabel(level.getName());
        name.setFont(new Font("Monospaced", Font.BOLD, 15));
        name.setForeground(COLOR_CYAN);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Description
        JTextArea desc = new JTextArea(level.getDescription() != null ? level.getDescription() : "");
        desc.setFont(new Font("Monospaced", Font.PLAIN, 11));
        desc.setForeground(new Color(160, 160, 200));
        desc.setBackground(new Color(0, 0, 0, 0));
        desc.setOpaque(false);
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        desc.setMaximumSize(new Dimension(260, 60));

        // Score
        JLabel scoreLabel;
        if (best != null) {
            String stars = buildStarsText(best.stars);
            scoreLabel = new JLabel(stars + "  " + best.formatTime() + "  " + best.livesUsed + " vies");
            scoreLabel.setForeground(new Color(255, 215, 0));
        } else {
            scoreLabel = new JLabel("Non terminé");
            scoreLabel.setForeground(new Color(100, 100, 130));
        }
        scoreLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Bouton jouer
        JButton playBtn = new JButton("▶  JOUER");
        playBtn.setFont(new Font("Monospaced", Font.BOLD, 13));
        playBtn.setForeground(Color.WHITE);
        playBtn.setBackground(new Color(0, 100, 180));
        playBtn.setBorderPainted(false);
        playBtn.setFocusPainted(false);
        playBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        playBtn.setMaximumSize(new Dimension(160, 34));
        playBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        playBtn.addActionListener(e -> controller.startLevel(index));

        playBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                playBtn.setBackground(new Color(0, 150, 230));
                card.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                playBtn.setBackground(new Color(0, 100, 180));
                card.repaint();
            }
        });

        card.add(num);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(name);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(desc);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(scoreLabel);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(playBtn);

        return card;
    }

    // ===== PANNEAU DES SCORES =====

    private JPanel buildScoresPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(10, 8, 10, 16));

        JLabel title = new JLabel("HISTORIQUE DES SCORES");
        title.setFont(new Font("Monospaced", Font.BOLD, 13));
        title.setForeground(COLOR_ORANGE);
        title.setBorder(new EmptyBorder(0, 0, 8, 0));
        panel.add(title, BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBackground(BG);

        List<Level> levels = controller.getAllLevels();
        ScoreDAO scoreDAO  = controller.getScoreDAO();
        boolean any = false;

        for (Level level : levels) {
            List<ScoreDAO.ScoreRecord> scores = scoreDAO.getAllScores(level.getId());
            for (ScoreDAO.ScoreRecord s : scores) {
                rows.add(buildScoreRow(level.getName(), s));
                rows.add(Box.createRigidArea(new Dimension(0, 4)));
                any = true;
            }
        }

        if (!any) {
            JLabel empty = new JLabel("Aucun score enregistré.");
            empty.setFont(new Font("Monospaced", Font.ITALIC, 12));
            empty.setForeground(new Color(80, 80, 120));
            rows.add(empty);
        }

        JScrollPane scroll = new JScrollPane(rows);
        scroll.setBackground(BG);
        scroll.getViewport().setBackground(BG);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildScoreRow(String levelName, ScoreDAO.ScoreRecord s) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(new Color(20, 20, 45));
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(40, 40, 80), 1),
            new EmptyBorder(5, 8, 5, 8)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        String stars = buildStarsText(s.stars);
        JLabel left = new JLabel(stars + "  " + levelName);
        left.setFont(new Font("Monospaced", Font.BOLD, 12));
        left.setForeground(new Color(255, 215, 0));

        String date = (s.completedAt != null && s.completedAt.length() >= 10) ? s.completedAt.substring(0, 10) : "";
        JLabel right = new JLabel(s.formatTime() + "  " + s.livesUsed + " vies  " + date);
        right.setFont(new Font("Monospaced", Font.PLAIN, 11));
        right.setForeground(new Color(160, 160, 200));

        row.add(left,  BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    // ===== FOOTER =====

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(40, 40, 80)));

        JLabel hint = new JLabel(
            "↑↓←→ ou ZQSD : déplacer   |   ESPACE / E : interagir   |   P : pause   |   R : recommencer"
        );
        hint.setFont(new Font("Monospaced", Font.PLAIN, 11));
        hint.setForeground(new Color(80, 80, 120));
        footer.add(hint);

        return footer;
    }

    // ===== UTILITAIRES =====

    private String buildStarsText(int stars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(i < stars ? "★" : "☆");
        return sb.toString();
    }
}
