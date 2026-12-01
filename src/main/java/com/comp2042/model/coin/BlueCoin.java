package com.comp2042.model.coin;

import com.comp2042.model.CoinType;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/**
 * A power up coin that is worth 5 points and lets the snake wrap around the edges until the next coin is eaten.
 * <p>
 * It never appears on easy mode, where you can wrap around edges already
 *
 * @author Tanay Hilesh Shah
 */
public class BlueCoin extends Coin{

    /**
     * Place a blue coin on a random free cell
     * @param width     board width in number of cells
     * @param height    board height in number of cells
     * @param snake     uses the snake so coins are not placed under the snake
     * @param obstacle  uses obstacles so coins are not placed under the snake
     */
    public BlueCoin(int width, int height, Snake snake, Obstacle obstacle){
        super(width, height, snake, obstacle);
    }

    /**
     * Gets the points for eating a blue coin
     * @return 5
     */
    @Override
    public int getPoints(){
        return 5;
    }

    /**
     * Identifies this as a blue coin, so the view draws the right image
     * @return {@link CoinType#BLUE}
     */
    @Override
    public CoinType getType() {
        return CoinType.BLUE;
    }

    /**
     * Lets the snake wrap around edges
     * @param context gives access to the snake
     */
    @Override
    public void applyEffect(CoinEffectContext context){
        context.getSnake().ignoreBorders(true);
    }
}

