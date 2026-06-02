package com.temporallab.view.component;

import com.temporallab.config.AppConfig;
import com.temporallab.model.GameState;
import com.temporallab.model.entity.*;
import com.temporallab.model.level.GameGrid;

import java.awt.*;
import java.awt.geom.*;

/**
 * Responsable du rendu graphique de la grille et des entités.
 * Séparé du panneau Swing pour respecter le principe de responsabilité unique.
 */
public class GameRenderer {

    // Couleurs de l'interface
    private static final Color C_BACKGROUND   = new Color(10, 10, 26);
    private static final Color C_FLOOR        = new Color(25, 25, 55);
    private static final Color C_FLOOR_LINES  = new Color(35, 35, 70);
    private static final Color C_WALL         = new Color(45, 45, 78);
    private static final Color C_WALL_LIGHT   = new Color(70, 70, 110);
    private static final Color C_PLAYER       = new Color(0, 229, 255);
    private static final Color C_PLAYER_GLOW  = new Color(0, 229, 255, 60);
    private static final Color C_BUTTON_OFF   = new Color(180, 30, 30);
    private static final Color C_BUTTON_ON    = new Color(30, 200, 30);
    private static final Color C_DOOR_OPEN    = new Color(30, 200, 30);
    private static final Color C_DOOR_CLOSED  = new Color(120, 60, 0);
    private static final Color C_EXIT         = new Color(255, 215, 0);
    private static final Color C_EXIT_GLOW    = new Color(255, 215, 0, 80);
    private static final Color C_SPIKE        = new Color(220, 0, 60);
    private static final Color C_KEY          = new Color(255, 200, 0);
    private static final Color C_LOCK         = new Color(100, 70, 180);
    private static final Color C_VOID         = Color.BLACK;

    private static final Color[] CLONE_COLORS = {
        new Color(255, 107, 53),   // orange
        new Color(155, 89, 182),   // violet
        new Color(46, 204, 113),   // vert
        new Color(241, 196, 15),   // jaune
    };

    private static final Color[] CLONE_GLOW = {
        new Color(255, 107, 53, 50),
        new Color(155, 89, 182, 50),
        new Color(46, 204, 113, 50),
        new Color(241, 196, 15, 50),
    };

    private final int tileSize;
    private       int offsetX; // décalage pour centrer la grille
    private       int offsetY;

    // Animation
    private long  animTick = 0;

    public GameRenderer(int tileSize) {
        this.tileSize = tileSize;
    }

    /**
     * Point d'entrée du rendu.
     */
    public void render(Graphics2D g2, GameState state, int panelWidth, int panelHeight) {
        if (state == null) return;

        animTick++;
        setupRenderingHints(g2);
        computeOffset(state.getGrid(), panelWidth, panelHeight);

        // Fond
        g2.setColor(C_BACKGROUND);
        g2.fillRect(0, 0, panelWidth, panelHeight);

        // Grille
        renderGrid(g2, state.getGrid());

        // Clones (derrière le joueur)
        for (Clone clone : state.getClones()) {
            if (clone.isAlive()) renderClone(g2, clone);
        }

        // Joueur
        if (state.getPlayer().isAlive()) {
            renderPlayer(g2, state.getPlayer());
        }
    }

    private void setupRenderingHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private void computeOffset(GameGrid grid, int panelW, int panelH) {
        int gridW = grid.getCols() * tileSize;
        int gridH = grid.getRows() * tileSize;
        offsetX = (panelW - gridW) / 2;
        offsetY = (panelH - gridH) / 2;
    }

    // ===== GRILLE =====

    private void renderGrid(Graphics2D g2, GameGrid grid) {
        for (int row = 0; row < grid.getRows(); row++) {
            for (int col = 0; col < grid.getCols(); col++) {
                Position pos  = new Position(col, row);
                TileType tile = grid.getTile(pos);
                int px = offsetX + col * tileSize;
                int py = offsetY + row * tileSize;
                drawTile(g2, tile, px, py, pos, grid);
            }
        }
    }

    private void drawTile(Graphics2D g2, TileType tile, int px, int py, Position pos, GameGrid grid) {
        int s = tileSize;
        switch (tile) {
            case FLOOR:
                g2.setColor(C_FLOOR);
                g2.fillRect(px, py, s, s);
                g2.setColor(C_FLOOR_LINES);
                g2.drawRect(px, py, s, s);
                break;

            case WALL:
                drawWall(g2, px, py, s);
                break;

            case BUTTON:
                g2.setColor(C_FLOOR);
                g2.fillRect(px, py, s, s);
                boolean pressed = grid.isButtonPressed(pos);
                drawButton(g2, px, py, s, pressed);
                break;

            case DOOR_CLOSED:
                drawDoor(g2, px, py, s, false);
                break;

            case DOOR_OPEN:
                g2.setColor(C_FLOOR);
                g2.fillRect(px, py, s, s);
                drawDoor(g2, px, py, s, true);
                break;

            case EXIT:
                g2.setColor(C_FLOOR);
                g2.fillRect(px, py, s, s);
                drawExit(g2, px, py, s);
                break;

            case SPIKE:
                g2.setColor(C_FLOOR);
                g2.fillRect(px, py, s, s);
                drawSpike(g2, px, py, s);
                break;

            case KEY:
                g2.setColor(C_FLOOR);
                g2.fillRect(px, py, s, s);
                drawKey(g2, px, py, s);
                break;

            case LOCK:
                drawLock(g2, px, py, s);
                break;

            case VOID:
                g2.setColor(C_VOID);
                g2.fillRect(px, py, s, s);
                break;
        }
    }

    private void drawWall(Graphics2D g2, int px, int py, int s) {
        g2.setColor(C_WALL);
        g2.fillRect(px, py, s, s);
        // Bevel effect
        g2.setColor(C_WALL_LIGHT);
        g2.drawLine(px, py, px + s, py);
        g2.drawLine(px, py, px, py + s);
        g2.setColor(C_WALL.darker());
        g2.drawLine(px + s, py, px + s, py + s);
        g2.drawLine(px, py + s, px + s, py + s);
    }

    private void drawButton(Graphics2D g2, int px, int py, int s, boolean pressed) {
        int margin = s / 6;
        Color col = pressed ? C_BUTTON_ON : C_BUTTON_OFF;

        // Halo pulsant
        float pulse = (float)(0.5 + 0.5 * Math.sin(animTick * 0.15));
        Color glow = new Color(col.getRed(), col.getGreen(), col.getBlue(), (int)(40 + 40 * pulse));
        g2.setColor(glow);
        g2.fillRoundRect(px + 2, py + 2, s - 4, s - 4, 8, 8);

        // Corps
        g2.setColor(col);
        g2.fillOval(px + margin, py + margin, s - 2 * margin, s - 2 * margin);
        g2.setColor(col.brighter());
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(px + margin, py + margin, s - 2 * margin, s - 2 * margin);
        g2.setStroke(new BasicStroke(1));

        // Symbole "B"
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, s / 4));
        FontMetrics fm = g2.getFontMetrics();
        String label = pressed ? "ON" : "OFF";
        g2.drawString(label, px + (s - fm.stringWidth(label)) / 2, py + s / 2 + fm.getAscent() / 2 - 2);
    }

    private void drawDoor(Graphics2D g2, int px, int py, int s, boolean open) {
        if (open) {
            // Cadre lumineux vert
            g2.setColor(C_DOOR_OPEN);
            g2.setStroke(new BasicStroke(3));
            g2.drawRect(px + 4, py + 2, s - 8, s - 4);
            g2.setStroke(new BasicStroke(1));
            // Symbole ouvert
            g2.setFont(new Font("Monospaced", Font.BOLD, s / 3));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("▲", px + (s - fm.stringWidth("▲")) / 2, py + s / 2 + 6);
        } else {
            // Porte fermée massive
            g2.setColor(C_DOOR_CLOSED);
            g2.fillRect(px + 4, py + 2, s - 8, s - 4);
            g2.setColor(C_DOOR_CLOSED.brighter());
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(px + 4, py + 2, s - 8, s - 4);
            // Charnières
            g2.setColor(Color.DARK_GRAY);
            g2.fillRect(px + 5, py + 6, 4, 4);
            g2.fillRect(px + 5, py + s - 12, 4, 4);
            g2.setStroke(new BasicStroke(1));
        }
    }

    private void drawExit(Graphics2D g2, int px, int py, int s) {
        // Halo pulsant doré
        float pulse = (float)(0.5 + 0.5 * Math.sin(animTick * 0.1));
        Color glow = new Color(255, 215, 0, (int)(60 + 60 * pulse));
        g2.setColor(glow);
        g2.fillOval(px - 4, py - 4, s + 8, s + 8);

        // Étoile
        g2.setColor(C_EXIT);
        drawStar(g2, px + s / 2, py + s / 2, s / 3, s / 6, 5);

        // Texte
        g2.setColor(C_EXIT);
        g2.setFont(new Font("Monospaced", Font.BOLD, 9));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("EXIT", px + (s - fm.stringWidth("EXIT")) / 2, py + s - 4);
    }

    private void drawSpike(Graphics2D g2, int px, int py, int s) {
        g2.setColor(C_SPIKE);
        int cx = px + s / 2;
        int base = py + s - 4;
        int tip = py + 4;
        for (int i = 0; i < 3; i++) {
            int ox = (i - 1) * (s / 3);
            int[] xp = {cx + ox - 6, cx + ox, cx + ox + 6};
            int[] yp = {base, tip, base};
            g2.fillPolygon(xp, yp, 3);
        }
    }

    private void drawKey(Graphics2D g2, int px, int py, int s) {
        float bob = (float)(3 * Math.sin(animTick * 0.12));
        int cx = px + s / 2;
        int cy = (int)(py + s / 2 + bob);

        g2.setColor(C_KEY);
        // Anneau de la clé
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(cx - 8, cy - 8, 14, 14);
        g2.setStroke(new BasicStroke(1));
        // Tige
        g2.fillRect(cx + 4, cy - 2, 10, 4);
        // Dents
        g2.fillRect(cx + 8,  cy + 2, 3, 5);
        g2.fillRect(cx + 12, cy + 2, 3, 4);
    }

    private void drawLock(Graphics2D g2, int px, int py, int s) {
        g2.setColor(C_LOCK);
        g2.fillRect(px + 6, py + s / 2, s - 12, s / 2 - 4);
        g2.setColor(C_LOCK.brighter());
        g2.setStroke(new BasicStroke(3));
        g2.drawArc(px + 8, py + 6, s - 16, s / 2, 0, 180);
        g2.setStroke(new BasicStroke(1));
        // Trou de serrure
        g2.setColor(C_BACKGROUND);
        g2.fillOval(px + s / 2 - 4, py + s / 2 + 4, 8, 8);
    }

    // ===== ENTITÉS =====

    private void renderPlayer(Graphics2D g2, Player player) {
        int px = offsetX + player.getPosition().x * tileSize;
        int py = offsetY + player.getPosition().y * tileSize;
        int s  = tileSize;

        // Halo
        drawEntityGlow(g2, px, py, s, C_PLAYER_GLOW);

        // Corps
        g2.setColor(C_PLAYER);
        g2.fillRoundRect(px + 8, py + 8, s - 16, s - 16, 12, 12);

        // Contour lumineux
        g2.setColor(C_PLAYER.brighter());
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(px + 8, py + 8, s - 16, s - 16, 12, 12);
        g2.setStroke(new BasicStroke(1));

        // Indicateur de clé
        if (player.hasKey()) {
            g2.setColor(C_KEY);
            g2.setFont(new Font("Monospaced", Font.BOLD, 10));
            g2.drawString("K", px + s - 14, py + 14);
        }
    }

    private void renderClone(Graphics2D g2, Clone clone) {
        int idx = (clone.getId() - 1) % CLONE_COLORS.length;
        Color col  = CLONE_COLORS[idx];
        Color glow = CLONE_GLOW[idx];

        int px = offsetX + clone.getPosition().x * tileSize;
        int py = offsetY + clone.getPosition().y * tileSize;
        int s  = tileSize;

        // Halo semi-transparent
        drawEntityGlow(g2, px, py, s, glow);

        // Corps fantôme (semi-transparent)
        Color ghost = new Color(col.getRed(), col.getGreen(), col.getBlue(), 160);
        g2.setColor(ghost);
        g2.fillRoundRect(px + 10, py + 10, s - 20, s - 20, 10, 10);

        // Contour
        g2.setColor(col);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(px + 10, py + 10, s - 20, s - 20, 10, 10);
        g2.setStroke(new BasicStroke(1));

        // Numéro du clone
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 10));
        String label = String.valueOf(clone.getLifeIndex() + 1);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, px + (s - fm.stringWidth(label)) / 2, py + s / 2 + 4);
    }

    private void drawEntityGlow(Graphics2D g2, int px, int py, int s, Color glowColor) {
        float pulse = (float)(0.6 + 0.4 * Math.sin(animTick * 0.08));
        Color c = new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(),
                            (int)(glowColor.getAlpha() * pulse));
        g2.setColor(c);
        g2.fillOval(px + 2, py + 2, s - 4, s - 4);
    }

    // ===== UTILITAIRES =====

    private void drawStar(Graphics2D g2, int cx, int cy, int outerR, int innerR, int points) {
        double angle = -Math.PI / 2;
        double step  = Math.PI / points;
        int[] xp = new int[2 * points];
        int[] yp = new int[2 * points];
        for (int i = 0; i < 2 * points; i++) {
            int r = (i % 2 == 0) ? outerR : innerR;
            xp[i] = cx + (int)(r * Math.cos(angle));
            yp[i] = cy + (int)(r * Math.sin(angle));
            angle += step;
        }
        g2.fillPolygon(xp, yp, 2 * points);
    }

    public int getOffsetX() { return offsetX; }
    public int getOffsetY() { return offsetY; }
    public int getTileSize() { return tileSize; }
}
