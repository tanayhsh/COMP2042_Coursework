package com.comp2042.model.coin;

import com.comp2042.model.*;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Decides which coin appears next and creates it.
 * <p>
 * Each coin type has a weight, and the next coin is random in proportion to those weights. This replaced the chain of
 * numbered {@code if/else} checks.
 * <p>
 * A few rules adjust the odds: blue coins never spawn on easy and silver coins appear only while no silver obstacles
 * are on the board
 *
 * @author Tanay Hilesh Shah
 */
public class CoinFactory {

    private final Random random;

    /**
     * How likely each coin type is to spawn;; a higher number means the coin is more common
     */
    private final Map<CoinType, Integer> weight = new EnumMap<>(CoinType.class);

    /**
     * Sets up a factory for the given difficulty, using normal randomness
     * @param difficulty the difficulty being played, which affects the coin spawn rates
     */
    public CoinFactory(Difficulty difficulty){
        this(difficulty, new Random());
    }

    /**
     * Sets up a factory with a chosen random generator
     * @param difficulty    the difficulty being played, which affects the odds
     * @param random        the random generator to pick coins with
     */
    public CoinFactory(Difficulty difficulty, Random random){
        this.random = random;
        weight.put(CoinType.RED, 80);
        weight.put(CoinType.GOLD, 6);
        weight.put(CoinType.BLUE, difficulty.isNoBorder() ? 0 : 5);
        weight.put(CoinType.RAINBOW, 5);
        weight.put(CoinType.SILVER, 4);
    }

    /**
     * Creates the next coin on a random free cell
     * @param width         board width in cells
     * @param height        board height in cells
     * @param snake         snake, so the coin isn't places on it
     * @param obstacle      walls and obstacle, so the coin isn't placed on it
     * @param powerUps      whether special coins are allowed;  of not the new coin is always red
     * @return the new coin
     */
    public Coin create(int width, int height, Snake snake, Obstacle obstacle, boolean powerUps){
        CoinType type = powerUps
                ? pickType(obstacle.hasSpawned())
                : CoinType.RED;

        return switch (type){
            case GOLD -> new GoldCoin(width, height, snake, obstacle);
            case BLUE -> new BlueCoin(width, height, snake, obstacle);
            case RAINBOW-> new RainbowCoin(width, height, snake, obstacle);
            case SILVER -> new SilverCoin(width, height, snake, obstacle);
            default -> new RedCoin(width, height, snake, obstacle);
        };
    }

    /**
     * Picks a coin type at random, weighted by how common it should be.
     * <p>
     * It adds up the weight og all allowed types, rolls a number in that range, and walks through the types taking
     * each one's weight off the roll until it goes below zero. Left package private so tests can check the odds
     * @param obstacleExists whether silver obstacles are already on the board
     * @return  the chosen coin type
     */
    CoinType pickType(boolean obstacleExists){
        int total = 0;
        for(CoinType type: weight.keySet()){
            if(isEligible(type, obstacleExists)){
                total += weight.get(type);
            }
        }

        int roll = random.nextInt(total);
        for (CoinType type: weight.keySet()){
            if(!isEligible(type, obstacleExists)) continue;
            roll -= weight.get(type);
            if (roll < 0){
                return type;
            }
        }
        return CoinType.RED;
    }

    /**
     * Checks whether a coin type is allowed to appear right now
     * @param type              the coin type to check
     * @param obstacleExists    whether silver obstacles are already on the board
     * @return  {@code false} if the coin type has no chance on the chosen difficulty, or if its silver and silver
     *          obstacles already exist
     */
    private boolean isEligible(CoinType type, boolean obstacleExists){
        if (weight.get(type) == 0) return false;
        return !(type == CoinType.SILVER && obstacleExists);
    }
}
