package model;

public class Pacman extends Entity {
    private static final long serialVersionUID = 1L;

    public static final double SPEED = 1.0 / 10;

    private Direction nextDirection;

    public Pacman(Cell startCell) {
        super("Pacman", "yellow", startCell);
        setSpeed(SPEED);
    }

    public Direction getNextDirection() { return nextDirection; }
    public void setNextDirection(Direction d) { nextDirection = d; }
}
