package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GhostTest {

    private static List<String> bigMap() {
        String[] rows = new String[20];
        for (int i = 0; i < 20; i++) {
            rows[i] = (i == 0 || i == 19) ? "####################" : "#..................#";
        }
        rows[1] = "#P.................#";
        rows[2] = "#GGGG..............#";
        rows[3] = "#-.................#";
        return List.of(rows);
    }

    private GameModel model;
    private Pacman pacman;

    @BeforeEach
    void setUp() {
        model = new GameModel(new GameMap(bigMap()), "Tester", "Test");
        pacman = model.getPacman();
        pacman.setPosition(10, 10);
        pacman.setDirection(Direction.RIGHT);
    }

    @Test
    void blinkyTargetsPacman() {
        assertEquals(new Cell(10, 10), model.getGhosts().get(0).calcGoalCell(model));
    }

    @Test
    void pinkyTargetsFourTilesAhead() {
        assertEquals(new Cell(14, 10), model.getGhosts().get(1).calcGoalCell(model));
    }

    @Test
    void inkyUsesBlinkysPosition() {
        model.getBlinky().setPosition(8, 14);
        assertEquals(new Cell(16, 6), model.getGhosts().get(2).calcGoalCell(model));
    }
}
