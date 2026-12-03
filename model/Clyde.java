package model;

public class Clyde extends Ghost {
    private static final long serialVersionUID = 1L;

    private static final double SHY_DISTANCE = 8;

    public Clyde(Cell startCell) {
        super("Clyde", "orange", startCell);
    }

    @Override
    public Cell calcGoalCell(GameModel model) {
        Cell pCell = model.getPacman().getCell();
        if (pCell.distanceTo(getCell()) > SHY_DISTANCE) {
            return pCell;
        }
        return scatterCell(model.getMap());
    }

    @Override
    public Cell scatterCell(GameMap map) {
        return new Cell(0, map.getRows() - 1);   // bal alsó sarok
    }
}
