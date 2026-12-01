package com.comp2042.model;

/**
 * The four ways the snake can move
 * <p>
 * Each direction knows how far it moves the snake across the grid and which way to turn the entities. This replaces the
 * old letter codes
 *
 * @author Tanay Hilesh Shah
 */
public enum Direction {
    /**
     * Up one row
     */
    UP(0, -1, 0),

    /**
     * Down one row
     */
    DOWN(0, 1, 180),

    /**
     * Left one column
     */
    LEFT(-1, 0, 270),

    /**
     * Right one column
     */
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int angle;

    /**
     * Sets up a direction eith how it moves and how its drawn
     * @param dx        how many columns one move shifts the snake (-1, 0 or 1)
     * @param dy        how many rows one move shifts the snake (-1, 0 or 1)
     * @param angle     how far to rotate the entities, in degrees
     */
    Direction(int dx, int dy, int angle){
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    /**
     * Gets the sideways step for one move
     * @return  -1 for left, 0 for moving up or down, 1 for right
     */
    public int getDx() {
        return dx;
    }

    /**
     * Gets the up-down step for one move
     * @return -1 for up, 0 for moving sideways, 1 for down
     */
    public int getDy() {
        return dy;
    }

    /**
     * Gets the angle the head should be turned to when facing this way
     * @return teh rotation in degrees
     */
    public int getAngle() {
        return angle;
    }

    /**
     * Checks whether another direction points straight back the other way. The game uses this to stop the snake from
     * reversing into its own body
     * @param other the direction to compare with
     * @return {@code true} of they point in opposite directions
     */
    public boolean isOpposite(Direction other){
        return dx == -other.dx && dy == -other.dy;
    }
}
