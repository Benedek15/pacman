package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import javax.swing.JPanel;

import model.Cell;
import model.GameMap;
import model.GameModel;
import model.Ghost;
import model.GhostMode;
import model.Pacman;

public class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public static final int TILE_SIZE = 20;
    private static final int HUD_HEIGHT = 30;
    private static final int FLASH_PERIOD = 15;   // ennyi ütemenként vált a villogó fal színe
    private static final Color WALL_COLOR = Color.DARK_GRAY;
    private static final Font HUD_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    private static final Font MESSAGE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 22);

    private GameModel model;

    public void setModel(GameModel model) {
        this.model = model;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (model == null) {
            return new Dimension(400, 300);
        }
        GameMap map = model.getMap();
        return new Dimension(map.getColumns() * TILE_SIZE, map.getRows() * TILE_SIZE + HUD_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());
        if (model == null) {
            return;
        }
        drawMap(g);
        for (Ghost ghost : model.getGhosts()) {
            drawGhost(g, ghost);
        }
        drawPacman(g, model.getPacman());
        drawHud(g);
        drawMessage(g);
    }

    private void drawMap(Graphics g) {
        GameMap map = model.getMap();
        boolean flashOn = model.isLevelComplete() && (model.getFlashTicks() / FLASH_PERIOD) % 2 == 0;
        int center = TILE_SIZE / 2;

        for (int row = 0; row < map.getRows(); row++) {
            for (int col = 0; col < map.getColumns(); col++) {
                int px = col * TILE_SIZE;
                int py = row * TILE_SIZE;
                switch (map.getTile(new Cell(col, row))) {
                    case WALL:
                        g.setColor(flashOn ? Color.WHITE : WALL_COLOR);
                        g.fillRect(px, py, TILE_SIZE, TILE_SIZE);
                        break;
                    case DOT:
                        g.setColor(Color.WHITE);
                        g.fillOval(px + center - 2, py + center - 2, 4, 4);
                        break;
                    case POWER_PELLET:
                        g.setColor(Color.WHITE);
                        g.fillOval(px + center - 6, py + center - 6, 12, 12);
                        break;
                    case DOOR:
                        g.setColor(Color.PINK);
                        g.fillRect(px, py + center - 2, TILE_SIZE, 4);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private void drawGhost(Graphics g, Ghost ghost) {
        int x = toPixel(ghost.getX());
        int y = toPixel(ghost.getY());

        if (ghost.getMode() != GhostMode.EATEN) {
            g.setColor(ghost.getMode() == GhostMode.FRIGHTENED ? Color.BLUE : toColor(ghost.getColor()));
            g.fillArc(x, y, TILE_SIZE, TILE_SIZE, 0, 180);                   // fej
            g.fillRect(x, y + TILE_SIZE / 2, TILE_SIZE, TILE_SIZE / 2);     // test
        }

        // szemek (megevett szellemből csak ez látszik)
        int eye = TILE_SIZE / 4;
        g.setColor(Color.WHITE);
        g.fillOval(x + TILE_SIZE / 4 - eye / 2, y + TILE_SIZE / 3, eye, eye);
        g.fillOval(x + 3 * TILE_SIZE / 4 - eye / 2, y + TILE_SIZE / 3, eye, eye);
    }

    private void drawPacman(Graphics g, Pacman pacman) {
        int startAngle;
        switch (pacman.getDirection()) {
            case UP:    startAngle = 120; break;
            case LEFT:  startAngle = 210; break;
            case DOWN:  startAngle = 300; break;
            default:    startAngle = 30;  break;
        }
        g.setColor(toColor(pacman.getColor()));
        g.fillArc(toPixel(pacman.getX()), toPixel(pacman.getY()), TILE_SIZE, TILE_SIZE, startAngle, 300);
    }

    private void drawHud(Graphics g) {
        int baseline = model.getMap().getRows() * TILE_SIZE + 20;
        g.setFont(HUD_FONT);
        g.setColor(Color.WHITE);
        g.drawString("Score: " + model.getScore(), 10, baseline);
        g.drawString("Level: " + model.getLevel(), getWidth() / 2 - 30, baseline);
        g.drawString("Lives: " + model.getLives(), getWidth() - 70, baseline);
    }

    private void drawMessage(Graphics g) {
        if (model.isGameOver()) {
            drawCentered(g, "GAME OVER", Color.RED);
        } else if (model.isPaused()) {
            drawCentered(g, "PAUSED", Color.WHITE);
        } else if (model.isShowingReady()) {
            drawCentered(g, "READY!", Color.YELLOW);
        }
    }

    private void drawCentered(Graphics g, String text, Color color) {
        g.setFont(MESSAGE_FONT);
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = model.getMap().getRows() * TILE_SIZE / 2 + fm.getAscent() / 2;
        g.setColor(color);
        g.drawString(text, x, y);
    }

    private int toPixel(double center) {
        return (int) ((center - 0.5) * TILE_SIZE);
    }

    private Color toColor(String name) {
        switch (name) {
            case "red":    return Color.RED;
            case "pink":   return Color.PINK;
            case "cyan":   return Color.CYAN;
            case "orange": return Color.ORANGE;
            case "yellow": return Color.YELLOW;
            default:       return Color.WHITE;
        }
    }
}
