package com.comp2042.model.coin;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/**
 * The parts of the game the coin's effects are allowed to change.
 * <p>
 * Coins use this instead of talking to the game controller. It offers only the things need, so the coin can't reach
 * anything else (like pausing or muting). They don't depend on the game controller. This also allows the coin effects
 * to be tested with a fake version of this interface
 *
 * @author Tanay Hilesh Shah
 * @see Coin#applyEffect(CoinEffectContext)
 */
public interface CoinEffectContext {

    /**
     * Gets the snake, for effects that change how it moves (like wrapping through edges)
     * @return the current snake
     */
    Snake getSnake();

    /**
     * Gets the walls and the obstacles, for the silver coin
     * @return the board's obstacles
     */
    Obstacle getObstacle();

    /**
     * Gets the game, for effects that change the score or how many coins are needed to win
     * @return the current game
     */
    Game getGame();

    /**
     * Speeds up the game adding speed to the current difficulty's speed, until the next coin is eaten
     * @param bonus extra moves per second
     */
    void setSpeedBonus(double bonus);
}
