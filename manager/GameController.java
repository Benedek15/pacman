package manager;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.Timer;

import files.MapManager;
import gui.GamePanel;
import model.Direction;
import model.GameModel;

public class GameController {
    private static final int TICK_MS = 1000 / GameModel.TICKS_PER_SECOND;

    private final GamePanel panel;
    private final MapManager mapManager;
    private final Runnable onGameOver;
    private final Timer timer;
    private GameModel model;
    private boolean gameOverHandled;

    public GameController(GamePanel panel, MapManager mapManager, Runnable onGameOver) {
        this.panel = panel;
        this.mapManager = mapManager;
        this.onGameOver = onGameOver;
        timer = new Timer(TICK_MS, e -> step());

        panel.setFocusable(true);
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
            }
        });
    }

    public void start(GameModel newModel) {
        model = newModel;
        gameOverHandled = false;
        panel.setModel(model);
        timer.start();
        panel.requestFocusInWindow();
    }

    public GameModel getModel() { return model; }

    public boolean isRunning() {
        return model != null && !model.isGameOver();
    }

    public void pause() {
        if (isRunning()) {
            model.setPaused(true);
            panel.repaint();
        }
    }

    public void togglePause() {
        if (isRunning()) {
            model.setPaused(!model.isPaused());
            panel.repaint();
        }
    }

    private void step() {
        model.tick();
        if (model.isReadyForNextLevel()) {
            startNextLevel();
        }
        panel.repaint();
        if (model.isGameOver() && !gameOverHandled) {
            gameOverHandled = true;
            timer.stop();
            onGameOver.run();
        }
    }

    private void startNextLevel() {
        try {
            model.nextLevel(mapManager.load(model.getMapName()));
        } catch (IOException | IllegalArgumentException e) {
            timer.stop();
            JOptionPane.showMessageDialog(panel, "Could not load the next level: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleKey(int code) {
        if (model == null) {
            return;
        }
        switch (code) {
            case KeyEvent.VK_P:
                togglePause();
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                model.getPacman().setNextDirection(Direction.UP);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                model.getPacman().setNextDirection(Direction.DOWN);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                model.getPacman().setNextDirection(Direction.LEFT);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                model.getPacman().setNextDirection(Direction.RIGHT);
                break;
            default:
                break;
        }
    }
}
