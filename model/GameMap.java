package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GameMap implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int DOT_POINTS = 10;
    public static final int POWER_PELLET_POINTS = 50;
    private static final int GHOST_COUNT = 4;

    private final TileType[][] tiles;
    private Cell pacmanStart;
    private final List<Cell> ghostStarts = new ArrayList<>();
    private Cell door;
    private int remainingDots;

    // Felépíti a pályát a pályafájl soraiból.
    public GameMap(List<String> lines) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("The map file is empty.");
        }
        int rows = lines.size();
        int cols = lines.get(0).length();
        tiles = new TileType[rows][cols];

        for (int row = 0; row < rows; row++) {
            String line = lines.get(row);
            if (line.length() != cols) {
                throw new IllegalArgumentException("Line " + (row + 1) + " has a different length.");
            }
            for (int col = 0; col < cols; col++) {
                tiles[row][col] = parseTile(line.charAt(col), row, col);
            }
        }

        if (pacmanStart == null) {
            throw new IllegalArgumentException("The map must contain exactly 1 'P'.");
        }
        if (ghostStarts.size() != GHOST_COUNT) {
            throw new IllegalArgumentException("The map must contain exactly " + GHOST_COUNT + " 'G'.");
        }
        if (door == null) {
            throw new IllegalArgumentException("The map must contain a ghost house door '-'.");
        }
    }

    // Egy karakterből mezőtípust készít; a P, G és ajtó helyét feljegyzi.
    private TileType parseTile(char c, int row, int col) {
        switch (c) {
            case '#':
                return TileType.WALL;
            case '.':
                remainingDots++;
                return TileType.DOT;
            case 'o':
                remainingDots++;
                return TileType.POWER_PELLET;
            case ' ':
                return TileType.EMPTY;
            case '-':
                door = new Cell(col, row);
                return TileType.DOOR;
            case 'P':
                if (pacmanStart != null) {
                    throw new IllegalArgumentException("The map must contain exactly 1 'P'.");
                }
                pacmanStart = new Cell(col, row);
                return TileType.EMPTY;
            case 'G':
                ghostStarts.add(new Cell(col, row));
                return TileType.EMPTY;
            default:
                throw new IllegalArgumentException(
                        "Unknown character '" + c + "' in line " + (row + 1) + ", column " + (col + 1) + ".");
        }
    }

    public Cell getPacmanStart() { return pacmanStart; }
    public List<Cell> getGhostStarts() { return ghostStarts; }
    public Cell getDoor() { return door; }

    public int getRows() { return tiles.length; }
    public int getColumns() { return tiles[0].length; }

    public TileType getTile(Cell c) {
        return tiles[c.getY()][c.getX()];
    }

    public int getRemainingDots() { return remainingDots; }

    public boolean isWalkable(Cell c, Entity e) {
        TileType t = getTile(c);
        return t != TileType.WALL && (t != TileType.DOOR || e.canPassDoor());
    }

    public int eatAt(Cell c) {
        TileType t = getTile(c);
        if (t == TileType.DOT || t == TileType.POWER_PELLET) {
            tiles[c.getY()][c.getX()] = TileType.EMPTY;
            remainingDots--;
            return t == TileType.DOT ? DOT_POINTS : POWER_PELLET_POINTS;
        }
        return 0;
    }

    public Cell wrap(Cell c) {
        int cols = getColumns();
        return new Cell((c.getX() + cols) % cols, c.getY());
    }
}
