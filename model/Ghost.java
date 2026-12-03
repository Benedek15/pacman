package model;

// A szellemek közös őse; a leszármazottak csak a célmezőben (és színben) térnek el.
public abstract class Ghost extends Entity {
    private static final long serialVersionUID = 1L;

    public static final double NORMAL_SPEED = 1.0 / 12;
    public static final double FAST_SPEED = 1.0 / 10;
    public static final double FRIGHTENED_SPEED = 1.0 / 16;
    public static final double EATEN_SPEED = 1.0 / 5;

    private boolean inHouse = true;
    private GhostMode mode = GhostMode.SCATTER;

    protected Ghost(String name, String color, Cell startCell) {
        super(name, color, startCell);
        setSpeed(NORMAL_SPEED);
    }

    public boolean isInHouse() { return inHouse; }
    public void setInHouse(boolean inHouse) { this.inHouse = inHouse; }

    public GhostMode getMode() { return mode; }
    public void setMode(GhostMode mode) { this.mode = mode; }

    @Override
    public void resetPosition() {
        super.resetPosition();
        inHouse = true;
    }

    @Override
    public boolean canPassDoor() {
        return inHouse || mode == GhostMode.EATEN;
    }

    // Pac-Man előtt num mezővel lévő mező.
    protected Cell aheadCell(GameModel model, int num) {
        Cell pCell = model.getPacman().getCell();
        Direction pDir = model.getPacman().getDirection();
        return new Cell(pCell.getX() + pDir.getDx() * num, pCell.getY() + pDir.getDy() * num);
    }

    // Üldöző módban a célmező.
    public abstract Cell calcGoalCell(GameModel model);

    // Szóródó módban a célmező: a szellem saját sarka.
    public abstract Cell scatterCell(GameMap map);
}
