package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameModel implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int TICKS_PER_SECOND = 60;
    private static final int START_LIVES = 3;
    private static final int READY_TICKS = 2 * TICKS_PER_SECOND;
    private static final int FLASH_TICKS = 2 * TICKS_PER_SECOND;
    private static final int SCATTER_TICKS = 7 * TICKS_PER_SECOND;
    private static final int CHASE_TICKS = 20 * TICKS_PER_SECOND;
    private static final int FIRST_GHOST_POINTS = 200;
    private static final int FAST_GHOST_LEVEL = 3;

    private GameMap map;
    private Pacman pacman;
    private final List<Ghost> ghosts = new ArrayList<>();
    private final String playerName;
    private final String mapName;
    private int score = 0;
    private int lives = START_LIVES;
    private int level = 1;
    private boolean gameOver = false;
    private boolean paused = false;

    private int readyTicks;
    private int flashTicks;
    private GhostMode phase;
    private int phaseTicks;
    private int frightenedTicks;
    private int ghostsEaten;
    private final Random random = new Random();

    public GameModel(GameMap map, String playerName, String mapName) {
        this.playerName = playerName;
        this.mapName = mapName;
        setUpLevel(map);
    }

    public GameMap getMap() { return map; }
    public Pacman getPacman() { return pacman; }
    public List<Ghost> getGhosts() { return ghosts; }
    public Ghost getBlinky() { return ghosts.get(0); }

    public int getScore() { return score; }
    public int getLives() { return lives; }
    public int getLevel() { return level; }
    public String getPlayerName() { return playerName; }
    public String getMapName() { return mapName; }

    public boolean isGameOver() { return gameOver; }
    public boolean isPaused() { return paused; }
    public void setPaused(boolean paused) { this.paused = paused; }

    public boolean isShowingReady() { return readyTicks > 0; }

    public boolean isLevelComplete() { return map.getRemainingDots() == 0; }

    public int getFlashTicks() { return flashTicks; }

    public boolean isReadyForNextLevel() { return flashTicks >= FLASH_TICKS; }

    public void nextLevel(GameMap freshMap) {
        level++;
        setUpLevel(freshMap);
    }

    public void tick() {
        if (gameOver || paused) {
            return;
        }
        if (readyTicks > 0) {
            readyTicks--;
            return;
        }
        if (isLevelComplete()) {
            flashTicks++;
            return;
        }
        updatePhase();
        movePacman();
        eat();
        for (Ghost ghost : ghosts) {
            moveGhost(ghost);
        }
        checkCollisions();
    }

    private void setUpLevel(GameMap newMap) {
        map = newMap;
        flashTicks = 0;
        pacman = new Pacman(map.getPacmanStart());
        ghosts.clear();
        List<Cell> starts = map.getGhostStarts();
        ghosts.add(new Blinky(starts.get(0)));
        ghosts.add(new Pinky(starts.get(1)));
        ghosts.add(new Inky(starts.get(2)));
        ghosts.add(new Clyde(starts.get(3)));
        resetRound();
    }

    private void resetRound() {
        pacman.resetPosition();
        pacman.setDirection(Direction.LEFT);
        pacman.setNextDirection(null);
        for (Ghost ghost : ghosts) {
            ghost.resetPosition();
            ghost.setMode(GhostMode.SCATTER);
            ghost.setSpeed(normalGhostSpeed());
        }
        phase = GhostMode.SCATTER;
        phaseTicks = 0;
        frightenedTicks = 0;
        readyTicks = READY_TICKS;
    }

    private void updatePhase() {
        if (frightenedTicks > 0) {
            frightenedTicks--;
            if (frightenedTicks == 0) {
                setModeOfActiveGhosts(GhostMode.FRIGHTENED, phase);
            }
            return;   // ijedt idő alatt a szakaszidő áll
        }
        phaseTicks++;
        int limit = phase == GhostMode.SCATTER ? SCATTER_TICKS : CHASE_TICKS;
        if (phaseTicks >= limit) {
            GhostMode old = phase;
            phase = phase == GhostMode.SCATTER ? GhostMode.CHASE : GhostMode.SCATTER;
            phaseTicks = 0;
            setModeOfActiveGhosts(old, phase);
        }
    }

    private void setModeOfActiveGhosts(GhostMode from, GhostMode to) {
        for (Ghost ghost : ghosts) {
            if (ghost.getMode() == from) {
                ghost.setMode(to);
            }
        }
    }

    private void movePacman() {
        Direction next = pacman.getNextDirection();
        if (next != null && next == pacman.getDirection().opposite()) {
            pacman.setDirection(next);   // visszafordulni bármikor lehet
        }
        if (pacman.isAtCenter()) {
            pacman.snapToCenter();
            Cell here = pacman.getCell();
            if (next != null && canGo(pacman, here, next)) {
                pacman.setDirection(next);
            }
            if (!canGo(pacman, here, pacman.getDirection())) {
                return;   // falnak ütközött, áll
            }
        }
        pacman.move();
        wrapPosition(pacman);
    }

    private void eat() {
        int points = map.eatAt(pacman.getCell());
        score += points;
        if (points == GameMap.POWER_PELLET_POINTS) {
            frightenedTicks = frightenedDuration();
            ghostsEaten = 0;
            for (Ghost ghost : ghosts) {
                if (ghost.getMode() != GhostMode.EATEN) {
                    ghost.setMode(GhostMode.FRIGHTENED);
                }
            }
        }
    }

    private int frightenedDuration() {
        return Math.max(2, 7 - level) * TICKS_PER_SECOND;
    }

    private void moveGhost(Ghost ghost) {
        if (ghost.isAtCenter()) {
            ghost.snapToCenter();
            Cell here = ghost.getCell();
            if (map.getTile(here) == TileType.DOOR) {
                ghost.setInHouse(false);
            }
            if (ghost.getMode() == GhostMode.EATEN && here.equals(ghost.getStartCell())) {
                ghost.setMode(phase);   // visszaért a házba, újra játékban
                ghost.setInHouse(true);
            }
            ghost.setSpeed(ghostSpeed(ghost));
            ghost.setDirection(nextGhostDirection(ghost, here));
        }
        ghost.move();
        wrapPosition(ghost);
    }

    private Direction nextGhostDirection(Ghost ghost, Cell here) {
        if (ghost.getMode() == GhostMode.EATEN) {
            return chooseDirection(ghost, here, ghost.getStartCell());
        }
        if (ghost.isInHouse()) {
            return chooseDirection(ghost, here, map.getDoor());
        }
        if (ghost.getMode() == GhostMode.FRIGHTENED) {
            return randomDirection(ghost, here);
        }
        if (ghost.getMode() == GhostMode.SCATTER) {
            return chooseDirection(ghost, here, ghost.scatterCell(map));
        }
        return chooseDirection(ghost, here, ghost.calcGoalCell(this));
    }

    private double ghostSpeed(Ghost ghost) {
        switch (ghost.getMode()) {
            case EATEN:      return Ghost.EATEN_SPEED;
            case FRIGHTENED: return Ghost.FRIGHTENED_SPEED;
            default:         return normalGhostSpeed();
        }
    }

    private double normalGhostSpeed() {
        return level >= FAST_GHOST_LEVEL ? Ghost.FAST_SPEED : Ghost.NORMAL_SPEED;
    }

    private Direction chooseDirection(Ghost ghost, Cell here, Cell goal) {
        Direction best = null;
        double bestDist = Double.MAX_VALUE;
        for (Direction d : allowedDirections(ghost, here)) {
            double dist = neighbor(here, d).distanceTo(goal);
            if (dist < bestDist) {
                bestDist = dist;
                best = d;
            }
        }
        return best != null ? best : ghost.getDirection().opposite();   // zsákutca
    }

    private Direction randomDirection(Ghost ghost, Cell here) {
        List<Direction> options = allowedDirections(ghost, here);
        if (options.isEmpty()) {
            return ghost.getDirection().opposite();
        }
        return options.get(random.nextInt(options.size()));
    }

    private List<Direction> allowedDirections(Ghost ghost, Cell here) {
        List<Direction> result = new ArrayList<>();
        for (Direction d : Direction.values()) {
            if (d != ghost.getDirection().opposite() && canGo(ghost, here, d)) {
                result.add(d);
            }
        }
        return result;
    }

    private void checkCollisions() {
        for (Ghost ghost : ghosts) {
            double dx = ghost.getX() - pacman.getX();
            double dy = ghost.getY() - pacman.getY();
            if (Math.sqrt(dx * dx + dy * dy) >= 0.5) {
                continue;
            }
            if (ghost.getMode() == GhostMode.FRIGHTENED) {
                ghostsEaten++;
                score += FIRST_GHOST_POINTS * (1 << (ghostsEaten - 1));   // 200, 400, 800, 1600
                ghost.setMode(GhostMode.EATEN);
            } else if (ghost.getMode() != GhostMode.EATEN) {
                loseLife();
                return;
            }
        }
    }

    private void loseLife() {
        lives--;
        if (lives <= 0) {
            gameOver = true;
        } else {
            resetRound();
        }
    }

    private boolean canGo(Entity e, Cell from, Direction d) {
        return map.isWalkable(neighbor(from, d), e);
    }

    private Cell neighbor(Cell from, Direction d) {
        return map.wrap(new Cell(from.getX() + d.getDx(), from.getY() + d.getDy()));
    }

    private void wrapPosition(Entity e) {
        int cols = map.getColumns();
        if (e.getX() < 0) {
            e.setX(e.getX() + cols);
        } else if (e.getX() >= cols) {
            e.setX(e.getX() - cols);
        }
    }
}
