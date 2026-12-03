package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameMapTest {

    private static final List<String> VALID = List.of(
            "#######",
            "#P.o..#",
            "#.-#.##",
            " GGGG  ",
            "#######"
    );

    private GameMap map;

    @BeforeEach
    void setUp() {
        map = new GameMap(VALID);
    }

    @Test
    void loadsValidMap() {
        assertEquals(5, map.getRows());
        assertEquals(7, map.getColumns());
        assertEquals(new Cell(1, 1), map.getPacmanStart());
        assertEquals(4, map.getGhostStarts().size());
        assertEquals(6, map.getRemainingDots());   // 5 sima + 1 erőpötty
    }

    @Test
    void unevenLinesThrow() {
        List<String> bad = List.of("#####", "#P..", "#GGGG", "#####");
        assertThrows(IllegalArgumentException.class, () -> new GameMap(bad));
    }

    @Test
    void wrongGhostCountThrows() {
        List<String> bad = List.of("######", "#P.GG#", "#G.-.#", "######");
        assertThrows(IllegalArgumentException.class, () -> new GameMap(bad));
    }

    @Test
    void doorIsWalkableOnlyForGhosts() {
        Cell door = new Cell(2, 2);
        assertFalse(map.isWalkable(door, new Pacman(map.getPacmanStart())));
        assertTrue(map.isWalkable(door, new Blinky(map.getGhostStarts().get(0))));
    }

    @Test
    void eatingDotGivesPointsAndEmptiesTile() {
        Cell dot = new Cell(2, 1);
        assertEquals(GameMap.DOT_POINTS, map.eatAt(dot));
        assertEquals(TileType.EMPTY, map.getTile(dot));
        assertEquals(5, map.getRemainingDots());
    }
}
