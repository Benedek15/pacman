package model;

public class Pinky extends Ghost {
    private static final long serialVersionUID = 1L;

    public Pinky(Cell startCell) {
        super("Pinky", "pink", startCell);
    }

    @Override
    public Cell calcGoalCell(GameModel model) {
        return aheadCell(model, 4);
    }

    @Override
    public Cell scatterCell(GameMap map) {
        return new Cell(0, 0);   // bal felső sarok
    }
}
