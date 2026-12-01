package com.comp2042.model;

import com.comp2042.model.coin.Coin;

import java.awt.*;
import java.util.ArrayList;

/**
 * The player's snake: where it is, what way it faces, and whether it's still alive
 * <p>
 * The snake is stored as a head plus a list of the body segments, ordered from the tail first to the segment just
 * behind the head. Each move adds a segment where the head was and moves the head forward; the tail is then moved
 * unless a coin is eaten, which is how the snake grows.
 * <p>
 * This class only handles teh rules (moving, wrapping, crashing). It does no drawing, so it can be tested without
 * opening a window
 *
 * @author Tanay Hilesh Shah
 */
public class Snake {
    private boolean dead = false;
    private final Point head = new Point();

    /**
     * Body segments from the tail (index 0) to just behind the head
     */
    private final ArrayList<Point> body = new ArrayList<>();
    private final int gx;
    private final int gy;

    /**
     * Set by tge blue coin: the snake can pass through the edges until the next coin
     */
    private boolean ignoreBorders = false;

    /**
     * Set by the difficulty: Can wrap through edges on EASY
     */
    private boolean noBorder;
    private Obstacle obstacle;


    /**
     * Angle the head is first facing
     */
    private int snakeDir = 270;

    /**
     * The snake needs at least this many cells to run a part into itself other than its tail
     */
    private static final int MIN_LENGTH_TO_HIT_SELF = 5;

    /**
     * Places a two cell snake in the middle of the board , facing left
     * @param x         the width in cells
     * @param y         the height in cells
     * @param noBorder  {@code true} if the edges wrap on this difficulty
     * @param obstacle  the wall and obstacles the snake can crash into
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Moves the snake one cell in the given direction
     * <p>
     * At the edge it either wraps around or it dies, depending on the difficulty and any blue coin effect. It also dies
     * if it lands on a wall, an obstacle or its own body. When a move kills the snake, the head stays where it was and
     * keeps its old direction so it still lines up with the body when drawn
     * @param dir direction to move
     */
    public void move(Direction dir){
        Point previous = new Point(head);
        int previousDir = snakeDir;
        body.add(new Point(head));
        snakeDir = dir.getAngle();
        head.translate(dir.getDx(), dir.getDy());

        if (isOutOfBounds()){
            if (ignoreBorders || noBorder){
                wrap();
            } else {
                head.setLocation(previous);
                dead = true;
            }
        }

        // checked after any wrapped so the snake can never land on an obstacle
        if (!dead && obstacle.isBlocked(head)){
            head.setLocation(previous);
            dead = true;
        }

        // if the head moved back because of death, undo the segment
        // added at the start of this move so there's no overlap
        if (dead && head.equals(previous)){
            body.remove(body.size() - 1);
            snakeDir = previousDir;
        }

        if (body.size() >= MIN_LENGTH_TO_HIT_SELF && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }


    /**
     * Gets the angle to draw a straight body segment at
     * @param bodyCount     the segment's position in the body (0 to its tail)
     * @return 270 for a sideways segment, 0 for an up/down movement and one for the tail
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    /**
     * Finishes a move by checking for a coin. If the head isn't on the coin, the tail is removed so the snake stays the
     * same length; if it is, the tail is kept, so the snake grows by one
     * @param coin  the coin on the board
     * @return {@code true} if the head is on the coin
     */
    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    /**
     * Checks whether the head has gone off the edge of the board
     * @return {@code true} if the head is outside the board
     */
    private boolean isOutOfBounds() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    /**
     * Moves the head to the opposite side of the board. {@code Math.floorMod} handles every direction, eg -1 becomes
     * the last column location
     */
    private void wrap(){
        head.setLocation(Math.floorMod(head.x, gx), Math.floorMod(head.y, gy));
    }

    /**
     * Checks whether the head is on one of the body segments
     * @return {@code true} if the head overlaps the body
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Gets the body segments, from the tail to just before the head
     * @return a copy, so the snake cannot be changed from the outside
     */
    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * Gets the position of the head
     * @return a copy of the head's position
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Checks whether the snake has crashed or not
     * @return {@code true} if the snake is dead
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * Turns wrapping through the edges on or off. Used by the blue coin and the EASY difficulty, if by the blue coin
     * it's turned off after the next coin is eaten
     * @param ign {@code true} to let the snake pass through the edges
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * Gets the angle the head should be drawn at.
     * @return the head's rotation in degrees
     */
    public int getSnakeDir() {
        return snakeDir;
    }
}
