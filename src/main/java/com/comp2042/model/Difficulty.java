package com.comp2042.model;

/**
 * The difficult levels the player can choose in the menu
 * <p>
 * Each level keeps its own setting: the name shown in the menu, how fast the snake moves, whether it can wrap around
 * the edges, and a short description. This replaced the old letter codes ('E', 'N', 'H'), so invalid difficulty cannot
 * be passed by mistake
 *
 * @author Tanay Hilesh Shah
 */
public enum Difficulty {

    /**
     * The easiest level
     */
    EASY("Easy", 8.5, true, "You can wrap around walls. Normal Speed."),

    /**
     * The original game.
     */
    NORMAL("Normal", 8.5, false, "You cannot wrap around walls. Normal Speed."),

    /**
     * The fastest level
     */
    HARD("Hard", 13, false, "You cannot wrap around walls. Fast");

    private final String name;
    private final double speed;
    private final boolean noBorder;
    private final String description;

    /**
     * Sets up a difficulty with all of its settings
     * @param name          the name shown in the menu
     * @param speed         how many moves the snake can make per second
     * @param noBorder      {@code true} if the snake wraps around the edges instead of dying
     * @param description    a short explanation shown under the menu
     */
    Difficulty(String name, double speed, boolean noBorder, String description){
        this.name = name;
        this.speed = speed;
        this.noBorder = noBorder;
        this.description = description;
    }

    /**
     * Gets how fast the snake moves on this difficulty
     * @return moves per second
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Checks whether the snake wraps around hte edges instead of dying
     * @return  {@code true} if the walls wrap
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Gets a short explanation shown under the difficulty menu
     * @return  the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the name shown in the menu, such as 'Normal'
     * @return  the display name
     */
    public String getName(){return name;}

    /**
     * Returns the display name, so the dropdown menu shows 'Normal' rather than {@code NORMAL}
     * @return the display name
     */
    @Override
    public String toString(){
        return getName();
    }
}
