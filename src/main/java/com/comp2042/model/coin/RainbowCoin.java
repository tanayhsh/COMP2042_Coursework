package com.comp2042.model.coin;

import com.comp2042.model.CoinType;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/**
 * A power up coin that is worth 5 points; it speeds up the game until the next coin is eaten
 *
 * @author Tanay Hilesh Shah
 */
public class RainbowCoin extends Coin{

    /**
     * Places a rainbow coin on a random free cell
     * @param width     board width in cells
     * @param height    board height in cells
     * @param snake     snake, so the coin isn't placed on the snake
     * @param obstacle  walls and obstacles, so the coin isn't placed on them
     */
    public RainbowCoin(int width, int height, Snake snake, Obstacle obstacle){
        super(width, height, snake, obstacle);
    }

    /**
     * Gets the points for eating a rainbow coin
     * @return 5
     */
    @Override
    public int getPoints(){
        return 5;
    }

    /**
     * Identifies this as a rainbow coin, so view draws the right image
     * @return {@link CoinType#RAINBOW}
     */
    @Override
    public CoinType getType() {
        return CoinType.RAINBOW;
    }

    /**
     * Gets how much faster the game runs after the game is eaten
     * @return  5 extra moves per second
     */
    public double getSpeedBonus(){
        return 5;
    }

    /**
     * Speeds up the game by {@link #getSpeedBonus()} on top of the difficulty's normal speed
     * @param context used to change the game speed
     */
    @Override
    public void applyEffect(CoinEffectContext context){
        context.setSpeedBonus(getSpeedBonus());
    }
}
