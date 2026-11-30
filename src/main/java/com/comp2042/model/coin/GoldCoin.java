package com.comp2042.model.coin;

import com.comp2042.model.CoinType;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/**
 * A coin worth 15 points with no other effects
 * <p>
 * It doesn't just override {@link Coin#applyEffect(CoinEffectContext)}, so eating just adds the points
 *
 * @author Tanay Hilesh Shah
 */
public class GoldCoin extends Coin{

    /**
     * Places a gold coin on a random free cell
     * @param width     board width in cells
     * @param height    board height in cells
     * @param snake     snake, so the coin isn't placed on the snake
     * @param obstacle  walls and obstacles, so the coin isn't placed on them
     */
    public GoldCoin(int width, int height, Snake snake, Obstacle obstacle){
        super(width, height, snake, obstacle);
    }

    /**
     * Gets the points for eating a gold coin
     * @return 15
     */
    @Override
    public int getPoints(){
        return 15;
    }

    /**
     * Identifies this as a gold coin, so view draws the right image
     * @return {@link CoinType#GOLD}
     */
    @Override
    public CoinType getType() {
        return CoinType.GOLD;
    }
}

