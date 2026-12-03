package gui;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import files.MapManager;
import files.SaveManager;
import files.ScoreBoardManager;
import files.ScoreEntry;
import manager.GameController;
import model.GameMap;
import model.GameModel;

public class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final File SCORES_FILE = new File("highscores.dat");
    private static final int GAME_OVER_DELAY_MS = 2000;
    private static final String CONTROLS_TEXT =
            "Arrows or W, A, S, D - move Pac-Man\n"
            + "P - pause / resume";

    private final MapManager mapManager = new MapManager();
    private final SaveManager saveManager = new SaveManager();
    private final ScoreBoardManager scoreBoard = new ScoreBoardManager(SCORES_FILE);
    private final MenuPanel menuPanel = new MenuPanel(mapManager.listMaps(), this);
    private final GamePanel gamePanel = new GamePanel();
    private final HighScorePanel scorePanel = new HighScorePanel(this::showMenu);
    private final GameController controller = new GameController(gamePanel, mapManager, this::gameOver);
    private JMenuItem pauseItem;
    private JMenuItem saveItem;

    public GameFrame() {
        super("Pac-Man");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exit();
            }
        });
        setResizable(false);

        setJMenuBar(createMenuBar());
        showMenu();
        setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenu game = new JMenu("Game");
        game.add(item("New game", this::showMenu));
        pauseItem = game.add(item("Pause / resume", controller::togglePause));
        saveItem = game.add(item("Save...", this::saveGame));
        game.add(item("Load...", this::loadGame));
        game.addSeparator();
        game.add(item("Exit", this::exit));
        // a Pause és a Save csak futó játék közben aktív
        game.addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                pauseItem.setEnabled(controller.isRunning());
                saveItem.setEnabled(controller.isRunning());
            }

            @Override
            public void menuDeselected(MenuEvent e) { }

            @Override
            public void menuCanceled(MenuEvent e) { }
        });

        JMenu scores = new JMenu("Scores");
        scores.add(item("High scores", this::showHighScores));

        JMenu help = new JMenu("Help");
        help.add(item("Controls", this::showControls));

        JMenuBar bar = new JMenuBar();
        bar.add(game);
        bar.add(scores);
        bar.add(help);
        return bar;
    }

    private JMenuItem item(String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(e -> action.run());
        return item;
    }

    public void showMenu() {
        controller.pause();
        showView(menuPanel);
    }

    public void startNewGame(String playerName, String mapName) {
        if (mapName == null) {
            showError("No map found in the maps folder.");
            return;
        }
        try {
            GameMap map = mapManager.load(mapName);
            controller.start(new GameModel(map, playerName, mapName));
            showView(gamePanel);
        } catch (IOException | IllegalArgumentException e) {
            showError("Could not load map '" + mapName + "': " + e.getMessage());
        }
    }

    public void saveGame() {
        if (!controller.isRunning()) {
            return;
        }
        controller.pause();
        JFileChooser chooser = createChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().endsWith("." + SaveManager.EXTENSION)) {
                file = new File(file.getPath() + "." + SaveManager.EXTENSION);
            }
            try {
                saveManager.save(controller.getModel(), file);
                JOptionPane.showMessageDialog(this, "Game saved.");
            } catch (IOException e) {
                showError("Could not save the game: " + e.getMessage());
            }
        }
        gamePanel.requestFocusInWindow();
    }

    public void loadGame() {
        controller.pause();
        JFileChooser chooser = createChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                GameModel model = saveManager.load(chooser.getSelectedFile());
                model.setPaused(true);
                controller.start(model);
                showView(gamePanel);
            } catch (IOException e) {
                showError("Could not load the game: " + e.getMessage());
            }
        }
        gamePanel.requestFocusInWindow();
    }

    public void showHighScores() {
        controller.pause();
        scorePanel.update(scoreBoard.getEntries());
        showView(scorePanel);
    }

    private void gameOver() {
        Timer delay = new Timer(GAME_OVER_DELAY_MS, e -> {
            recordScore(controller.getModel());
            showHighScores();
        });
        delay.setRepeats(false);
        delay.start();
    }

    private void recordScore(GameModel model) {
        if (!scoreBoard.qualifies(model.getScore())) {
            return;
        }
        try {
            scoreBoard.add(new ScoreEntry(model.getPlayerName(), model.getScore(), model.getLevel(),
                    model.getMapName(), LocalDate.now()));
        } catch (IOException e) {
            showError("Could not save the high scores: " + e.getMessage());
        }
    }

    private void showControls() {
        controller.pause();
        JOptionPane.showMessageDialog(this, CONTROLS_TEXT, "Controls", JOptionPane.INFORMATION_MESSAGE);
        gamePanel.requestFocusInWindow();
    }

    private void exit() {
        if (controller.isRunning()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "A game is in progress. Unsaved progress will be lost. Exit?",
                    "Exit", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        System.exit(0);
    }

    private void showView(JPanel view) {
        setContentPane(view);
        pack();
        setLocationRelativeTo(null);
        view.requestFocusInWindow();
    }

    private JFileChooser createChooser() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setFileFilter(new FileNameExtensionFilter("Pac-Man save (*.pacsave)", SaveManager.EXTENSION));
        return chooser;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
