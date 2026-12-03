package files;

import java.io.Serializable;
import java.time.LocalDate;

public class ScoreEntry implements Serializable, Comparable<ScoreEntry> {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int score;
    private final int level;
    private final String mapName;
    private final LocalDate date;

    public ScoreEntry(String name, int score, int level, String mapName, LocalDate date) {
        this.name = name;
        this.score = score;
        this.level = level;
        this.mapName = mapName;
        this.date = date;
    }

    public String getName() { return name; }
    public int getScore() { return score; }
    public int getLevel() { return level; }
    public String getMapName() { return mapName; }
    public LocalDate getDate() { return date; }

    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(other.score, score);
    }
}
