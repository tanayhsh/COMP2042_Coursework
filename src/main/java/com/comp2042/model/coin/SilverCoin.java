package com.comp2042.model.coin;

import com.comp2042.model.CoinType;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.Game;

import java.util.Random;

/**
 * A coin worth 5 points that spawns a random number of obstacles on random points on the map.
 * <p>
 * The obstacles stay till the game is restarted. Only one batch can be on the board per game: {@link CoinFactory} won't
 * spawn another silver coin while silver obstacles are already spawned on the map. Map walls don't count towards this
 *
 * @author Tanay Hilesh Shah
 */
public class SilverCoin extends Coin{

    private static final Random random = new Random();

    /**
     * Places a silver coin on a random free cell
     * @param width     board width in cells
     * @param height    board height in cells
     * @param snake     snake, so the coin isn't placed on the snake
     * @param obstacle  walls and obstacles, so the coin isn't placed on them
     */
    public SilverCoin(int width, int height, Snake snake, Obstacle obstacle){
        super(width, height, snake, obstacle);
    }

    /**
     * Gets the points for eating a silver coin
     * @return 5
     */
    @Override
    public int getPoints(){
        return 5;
    }

    /**
     * Identifies this as a silver coin, so view draws the right image
     * @return {@link CoinType#SILVER}
     */
    @Override
    public CoinType getType() {
        return CoinType.SILVER;
    }

    /**
     * Adds a random number of obstacles to the board
     * <p>
     * The obstacles never land on the snake, walls this coin, or right in front of the coins head. Each obstacle
     * takes away a free cell, so it also reduces the number of coins needed to win
     * @param context gives access to the game, the snake and the obstacles
     */
    @Override
    public void applyEffect(CoinEffectContext context){
        Game game = context.getGame();
        int amount = random.nextInt(game.getWidth() * game.getHeight() / 20) + 3;
        int added = context.getObstacle().newObstacles(context.getSnake(), this, amount);
        game.reduceCoinsToWin(added);
    }
}


