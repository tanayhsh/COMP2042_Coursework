package com.comp2042.model.coin;

import com.comp2042.model.CoinType;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.awt.Point;
import java.util.Random;

/**
 * This is the base for every coin the snake can eat
 * <p>
 * A coin sits on one grid cell, picked at random that isn't occupied the snake, wall or an obstacle. Coins have their
 * own value and have different effects.
 * The class is abstract, so every coin in play has to be a specific type
 */
public abstract class Coin {

    /**
     * one shared random generator
     */
    private static final Random random = new Random();
    private final Point pos;

    /**
     * Places the coin in a random cell that isn't occupied by the snake , wall or an obstacle
     * @param width     board width in cells
     * @param height    board height in cells
     * @param snake     snake so the coin isn't placed on it
     * @param obstacle  obstacle so the coin isn't placed on it
     */
    protected Coin(int width, int height, Snake snake, Obstacle obstacle) {
        Point p;
        do {
            p = new Point(random.nextInt(width), random.nextInt(height));
        } while (snake.getHead().equals(p)
                || snake.getBody().contains(p)
                || obstacle.isBlocked(p));
        pos = p;
    }

    /**
     * Gets where the coin is on the board
     * @return the coin's position
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Gets how mny points the coin is worth when eaten
     * @return the coin's points
     */
    public abstract int getPoints();

    /**
     * Gets what kind of coin this is, so the view manager knows what to draw
     * @return the coin's type
     */
    public abstract CoinType getType();

    /**
     * Applies the coin's special effect after its eaten
     * <p>
     * By default, coins have no effect; power up coins override this. The context gives coins only what they need
     * (snake, game, obstacle and speed), so they never depend on the controller
     * @param context access to the parts of the game the coin's effects can change
     */
    public void applyEffect(CoinEffectContext context){
    }
}