package model;

public class Blinky extends Ghost {
    private static final long serialVersionUID = 1L;

    public Blinky(Cell startCell) {
        super("Blinky", "red", startCell);
    }

    @Override
    public Cell calcGoalCell(GameModel model) {
        return model.getPacman().getCell();
    }

    @Override
    public Cell scatterCell(GameMap map) {
        return new Cell(map.getColumns() - 1, 0);   // jobb felső sarok
    }
}
