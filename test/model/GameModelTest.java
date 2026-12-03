package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameModelTest {

    private static final List<String> LINES = List.of(
            "###########",
            "#P..o.....#",
            "#.###-###.#",
            "#.#GG GG#.#",
            "#.#######.#",
            "#.........#",
            "###########"
    );

    private GameModel model;
    private Pacman pacman;

    @BeforeEach
    void setUp() {
        model = new GameModel(new GameMap(LINES), "Tester", "Test");
        pacman = model.getPacman();
        while (model.isShowingReady()) {   // a „READY!” várakozás kihagyása
            model.tick();
        }
    }

    @Test
    void eatingDotGives10Points() {
        pacman.setPosition(2.5, 1.5);
        model.tick();
        assertEquals(10, model.getScore());
    }

    @Test
    void powerPelletFrightensGhosts() {
        pacman.setPosition(4.5, 1.5);
        model.tick();
        assertEquals(50, model.getScore());
        for (Ghost ghost : model.getGhosts()) {
            assertEquals(GhostMode.FRIGHTENED, ghost.getMode());
        }
    }

    @Test
    void normalGhostTakesLife() {
        model.getBlinky().setPosition(pacman.getX(), pacman.getY());
        model.tick();
        assertEquals(2, model.getLives());
    }

    @Test
    void losingLastLifeEndsGame() {
        for (int i = 0; i < 3; i++) {
            while (model.isShowingReady()) {
                model.tick();
            }
            model.getBlinky().setPosition(pacman.getX(), pacman.getY());
            model.tick();
        }
        assertTrue(model.isGameOver());
    }
}
