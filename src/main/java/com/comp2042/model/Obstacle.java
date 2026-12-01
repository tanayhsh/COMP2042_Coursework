package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Keeps track of everything on the board the snake can crash into other than its own body.
 * <p>
 * There are two kinds, kept in separate lists because they behave differently:
 * <ul>
 *     <li><b>walls</b> come from the chosen map and stay there the whole game even after a restart</li>
 *     <li><b>obstacles</b> are added by silver coins and are cleared when the game restarts</li>
 * </ul>
 * The rest of the game only needs to ask {@link #isBlocked(Point)}, which checks both. Every getter returns copies, so
 * nothing outside this class can move or remove an obstacle
 *
 * @author Tanay Hilesh Shah
 */
public class Obstacle {

    /**
     * Obstacle never appears this many moves or fewer from the snake's head
     */
    private static final int SAFE_DIST = 3;

    /**
     * Once this many spawned obstacles exist then no more are added.
     */
    private static final int MAX_SPAWNED = 50;
    private Color color = Color.BLACK;

    /**
     * Walls form the map; permanent
     */
    private final List<Point> walls = new ArrayList<>();

    /**
     * Obstacles from the silver coin, cleared on restart
     */
    private final List<Point> spawned = new ArrayList<>();
    private int x;
    private int y;

    /**
     * Sets up an empty board of the given size, not walls or obstacles yet
     * @param x board width in cells
     * @param y board height in cells
     */
    public Obstacle(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Adds a batch of obstacles at random free cells
     * <p>
     * An obstacle never lands on the snake, on a coin, a wall, another obstacle or within {@value #SAFE_DIST} moves of
     * the snake's head, so the player has time to react
     * @param snake  the snake, so obstacles avoid it
     * @param coin   the coin, so obstacles avoid it
     * @param amount how many obstacles to add
     * @return how many were actually added (0 if the limit is reached)
     */
    public int newObstacles(Snake snake, Coin coin, int amount) {
        if (spawned.size() > MAX_SPAWNED) {
            return 0;
        }
        Random rnd = new Random();
        Point p;
        for (int i = 0; i < amount; i++) {
            do {
                p = new Point(rnd.nextInt(x), rnd.nextInt(y));                      // removed + 1 to match the grid
            } while (coin.getPos().equals(p) || snake.getBody().contains(p)
                    || snake.getHead().equals(p)
                    || isBlocked(p)                                         
                    || tooCLoseToHead(p, snake.getHead()));
            spawned.add(p);
        }
        return amount;
    }

    /**
     * Checks whether a cel lis too near the snake's head for an obstacle.
     * Distance is counted in moves (up/down plus left/right), since the snake cannot move diagonally
     * @param p     the cells to check
     * @param head  the head of the snake
     * @return  {@code true} if teh cell isw within the safe distance
     */
    private boolean tooCLoseToHead(Point p, Point head) {
        return Math.abs(p.x - head.x) + Math.abs(p.y - head.y) <= SAFE_DIST;
    }

    /**
     * Gets the color used to draw the spawned obstacles
     * @return the obstacle color
     */
    public Color getColor() {
        return color;
    }

    /**
     * Gets every wall and spawned obstacles together
     * @return a new list containing copies of all of them
     */
    public List<Point> getObstacles() {
        List<Point> all = copyOf(walls);
        all.addAll(copyOf(spawned));
        return all;
    }

    /**
     * Clears the spawned obstacles for a restart. The map walls stay
     */
    public void reset() {
        spawned.clear();
    }

    /**
     * Replaces the walls with a map's layout, used when a game starts
     * @param newWalls the wall positions from the chosen map
     */
    public void setWalls(List<Point> newWalls) {
        walls.clear();
        for (Point wall : newWalls) {
            addWall(wall);
        }
    }

    /**
     * Adds a single wall. Stores a copy, so changing the point afterward has no effects
     * @param wall where to place the wall
     */
    public void addWall(Point wall) {
        walls.add(new Point(wall));
    }

    /**
     * Checks whether a cell has a wall or a spawned obstacle in it. Used for collisions and for placing coins
     * @param cell the cell to check
     * @return {@code true} if something is there
     */
    public boolean isBlocked(Point cell){
        return walls.contains(cell) || spawned.contains(cell);
    }

    /**
     * Checks whether any silver coin obstacles have spawned. Map walls don't count, so silver coins can still appear on
     * maps with walls
     * @return {@code true} if there are spawned obstacles
     */
    public boolean hasSpawned(){
        return !spawned.isEmpty();
    }

    /**
     * Gets a map's walls
     * @return a new list of copies
     */
    public List<Point> getWalls(){
        return copyOf(walls);
    }

    /**
     * Gets the obstacles added by silver coins
     * @return  a new list of copies
     */
    public List<Point> getSpawned(){
        return copyOf(spawned);
    }

    /**
     * Makes a copy of a lost of points, copying each point too
     * @param points    the points to copy
     * @return          a new list with new points
     */
    private static List<Point> copyOf(List<Point> points){
        List<Point> copy = new ArrayList<>();
        for (Point p : points){
            copy.add(new Point(p));
        }
        return copy;
    }
}