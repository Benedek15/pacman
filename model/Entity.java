package model;

import java.io.Serializable;

public abstract class Entity implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;

    private final String color;
    private double x;
    private double y;
    private final double startX;
    private final double startY;
    private double speed;
    private Direction direction = Direction.LEFT;

    protected Entity(String name, String color, Cell startCell) {
        this.name = name;
        this.color = color;
        startX = startCell.getX() + 0.5;   // a mező közepe
        startY = startCell.getY() + 0.5;
        x = startX;
        y = startY;
    }

    public String getName() { return name; }
    public String getColor() { return color; }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public void setPosition(double x, double y) { this.x = x; this.y = y; }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }

    public Cell getCell() {
        return new Cell((int) Math.floor(x), (int) Math.floor(y));
    }

    public Cell getStartCell() {
        return new Cell((int) Math.floor(startX), (int) Math.floor(startY));
    }

    public void resetPosition() {
        x = startX;
        y = startY;
    }

    public boolean canPassDoor() {
        return false;
    }

    public boolean isAtCenter() {
        double cx = Math.floor(x) + 0.5;
        double cy = Math.floor(y) + 0.5;
        return Math.abs(x - cx) < speed / 2 && Math.abs(y - cy) < speed / 2;
    }

    public void snapToCenter() {
        x = Math.floor(x) + 0.5;
        y = Math.floor(y) + 0.5;
    }

    public void move() {
        x += direction.getDx() * speed;
        y += direction.getDy() * speed;
    }
}
