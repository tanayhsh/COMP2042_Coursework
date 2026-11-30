package com.comp2042.model.coin;

import com.comp2042.model.CoinType;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/**
 * This is the standard coin, worth 5 points and has no special effect.
 *
 * @author Tanay Hilesh Shah
 */
public class RedCoin extends Coin{

    /**
     * Places a red coin on a random free cell
     * @param width     board width in cells
     * @param height    board height in cells
     * @param snake     snake, so the coin isn't placed on the snake
     * @param obstacle  walls and obstacles, so the coin isn't placed on them
     */
    public RedCoin(int width, int height, Snake snake, Obstacle obstacle){
        super(width, height, snake, obstacle);
    }

    /**
     * Gets the points for eating a red coin
     * @return 5
     */
    @Override
    public int getPoints(){
        return 5;
    }

    /**
     * Identifies this as a red coin, so view draws the right image
     * @return {@link CoinType#RED}
     */
    @Override
    public CoinType getType() {
        return CoinType.RED;
    }
}

