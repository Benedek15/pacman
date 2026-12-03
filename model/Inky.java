package model;

public class Inky extends Ghost {
    private static final long serialVersionUID = 1L;

    public Inky(Cell startCell) {
        super("Inky", "cyan", startCell);
    }

    @Override
    public Cell calcGoalCell(GameModel model) {
        Cell ahead = aheadCell(model, 2);
        Cell blinky = model.getBlinky().getCell();
        int dx = ahead.getX() - blinky.getX();
        int dy = ahead.getY() - blinky.getY();
        return new Cell(ahead.getX() + dx, ahead.getY() + dy);
    }

    @Override
    public Cell scatterCell(GameMap map) {
        return new Cell(map.getColumns() - 1, map.getRows() - 1);   // jobb alsó sarok
    }
}
