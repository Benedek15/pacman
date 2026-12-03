package files;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.time.LocalDate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScoreBoardManagerTest {

    private File file;

    @BeforeEach
    void setUp() throws Exception {
        file = File.createTempFile("highscores", ".dat");
        file.delete();   // nem létező fájllal indul
    }

    @AfterEach
    void tearDown() {
        file.delete();
    }

    private static ScoreEntry entry(String name, int score) {
        return new ScoreEntry(name, score, 1, "Small", LocalDate.of(2026, 11, 30));
    }

    @Test
    void entriesAreSortedByScore() throws Exception {
        ScoreBoardManager board = new ScoreBoardManager(file);
        board.add(entry("a", 100));
        board.add(entry("b", 300));
        board.add(entry("c", 200));
        assertEquals(300, board.getEntries().get(0).getScore());
        assertEquals(100, board.getEntries().get(2).getScore());
    }

    @Test
    void keepsOnlyTop10() throws Exception {
        ScoreBoardManager board = new ScoreBoardManager(file);
        for (int i = 1; i <= 12; i++) {
            board.add(entry("p" + i, i * 100));
        }
        assertEquals(10, board.getEntries().size());
        assertEquals(300, board.getEntries().get(9).getScore());
    }

    @Test
    void savedListCanBeReloaded() throws Exception {
        new ScoreBoardManager(file).add(entry("Beni", 4200));
        ScoreBoardManager reloaded = new ScoreBoardManager(file);
        assertEquals(1, reloaded.getEntries().size());
        assertEquals("Beni", reloaded.getEntries().get(0).getName());
    }
}
