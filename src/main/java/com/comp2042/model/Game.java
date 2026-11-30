package com.comp2042.model;

import javafx.scene.paint.Color;

/**
 * Holds the settings and running score for one game.
 * <p>
 * It keeps two different counts. {@code score} is how many coins have been eaten, which decides when the board if full
 * and the game is won. {@code scorePoints} is the total shown to the player, where some coins are worth more than
 * others. It also stores the chosen difficulty and map and the board size
 *
 * @author Tanay Hilesh Shah
 */
public class Game {
    private Color color = Color.web("feffe4");
    private int width;
    private int height;

    /**
     * Coins eaten so far; the game is won when this reaches {@code coinsToWin}
     */
    private int score;

    /**
     * How many coins it takes to fill the board after walls and obstacles
     */
    private int coinsToWin;

    /**
     * The starting value of {@code coinsToWin}; restored every new game
     */
    private int initialCoinsToWin;
    private double cellSize;

    /**
     * The points total shown to the player
     */
    private int scorePoints;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;
    private final Difficulty difficulty;
    private final GameMap map;

    /**
     * Sets up a game on the open map (no walls)
     * @param x             board width in cells
     * @param y             board height in cells
     * @param powerUp       {@code true} if special coins can appear
     * @param difficulty    the difficulty being played
     */
    public Game(int x, int y, boolean powerUp, Difficulty difficulty){
        this(x, y, powerUp, difficulty, GameMap.OPEN);
    }

    /**
     * Sets up a game on the chosen map
     * <p>
     * The number of coins needed to win is every free cell on the board
     * @param x             board width in cells
     * @param y             board height in cells
     * @param powerUp       {@code true} if special coins can appear
     * @param difficulty    the difficulty being played
     * @param map           the map, whose walls are taken into account
     * @throws IllegalArgumentException if a map with walls is used on a board that isn't the size the maps are drawn for
     */
    public Game(int x, int y, boolean powerUp, Difficulty difficulty, GameMap map) {
        if (!map.getWalls().isEmpty() && (x != GameMap.size || y != GameMap.size)){
            throw new IllegalArgumentException("Maps are drawn for a " + GameMap.size + "x" + GameMap.size + " board");
        }

        this.difficulty = difficulty;
        this.map = map;
        this.powerUp = powerUp;
        width = x;
        height = y;
        initialCoinsToWin = x * y - 2 - map.getWalls().size();
        coinsToWin = initialCoinsToWin;

        speed = difficulty.getSpeed();
        noBorder = difficulty.isNoBorder();

        if (height > 50) {
            cellSize = 10;
        } else {
            cellSize = 20;
        }
    }

    /**
     * Checks whether the board has been filled
     * @return {@code true} once enough coins have been eaten to win
     */
    public boolean gameWon() {
        return score == coinsToWin;
    }

    /**
     * Counts one more coin eaten
     */
    public void incScore() {
        score++;
    }

    /**
     * Lowers the number of coins needed to win, after obstacles take up free cells. Without this, a board with obstacles
     * could never be filled
     * @param obstacleCount how many obstacles are just added
     */
    public void reduceCoinsToWin(int obstacleCount) {
        this.coinsToWin -= obstacleCount;
    }

    /**
     * Gets the board width
     * @return the width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the board height
     * @return the height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Resets the coin count and points for a restart and puts the coinsToWin to its intial value
     */
    public void resetScore() {
        score = 0;
        scorePoints = 0;
        coinsToWin = initialCoinsToWin;
    }

    /**
     * Gets the boards background color
     * @return teh background color
     */
    public Color getColor() {
        return color;
    }

    /**
     * Gets how big one grid cell is on screen.
     * @return the cell size in pixels
     */
    public double getCellSize() {
        return cellSize;
    }

    /**
     * Add a coin's points to the total shown to the player
     * @param n the points to add
     */
    public void addPoints(int n) {
        scorePoints += n;
    }

    /**
     * Gets the points total shown to the player
     * @return  the current points
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Checks whether the special coins are turned on
     * @return {@code true} if power ups can appear
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Gets the normal speed for this game's difficulty
     * @return moves per second
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Checks whether the snake can wrap around edges on a given difficulty
     * @return {@code true} if the walls wrap
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Gets how many coins are still needed in total to fill the board
     * @return the number of coins needed to win
     */
    public int getCoinsToWin() {
        return coinsToWin;
    }

    /**
     * Gets the difficulty being played
     * @return the difficulty
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Gets the mao being played
     * @return the map
     */
    public GameMap getMap() {
        return map;
    }
}