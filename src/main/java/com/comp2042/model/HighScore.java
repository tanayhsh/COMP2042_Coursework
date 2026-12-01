package com.comp2042.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Keeps the best score for every combination of difficulty and map
 * <p>
 * Each combination has its own record. This class only decides what counts as a new record; saving and loading are
 * handled by {@link com.comp2042.savedata.HighScoreFile}
 *
 * @author Tanay Hilesh Shah
 */
public class HighScore {

    /**
     * Best score for each combination, keyed like {@code "NORMAL.PILLARS"}
     */
    private final Map<String, Integer> best = new HashMap<>();

    /**
     * Start every difficulty and map combination at 0. New difficulties or maps get a record automatically
     */
    public HighScore(){
        for (Difficulty difficulty: Difficulty.values()){
            for (GameMap map : GameMap.values()){
                best.put(key(difficulty, map), 0);
            }
        }
    }

    /**
     * Gets the best score for a difficulty and map
     * @param difficulty    the difficulty played
     * @param map           the map played
     * @return  the best score, or 0 is nothing has been scored yet
     */
    public int getBest(Difficulty difficulty, GameMap map){
        return  best.get(key(difficulty, map));
    }

    /**
     * Records a finished game's score, keeping only if it beats the current best score.
     * Equaling the best score doesn't count as a new record
     * @param difficulty    the difficulty played
     * @param map           the map played
     * @param score         the score when the game ended
     * @return  {@code true} if this is a new best score
     */
    public boolean submit(Difficulty difficulty, GameMap map, int score){
        if (score > getBest(difficulty, map)){
            best.put(key(difficulty, map), score);
            return true;
        }
        return false;
    }

    /**
     * Sets a best score directly, used when loading saved scores. Negative (values form a damaged file) are treated
     * ad zero
     * @param difficulty    the difficulty played
     * @param map           the map played
     * @param score         the saved best score
     */
    public void setBest(Difficulty difficulty, GameMap map,int score){
        best.put(key(difficulty, map), Math.max(0, score));
    }

    /**
     * Builds the key for the difficulty and map, such as {@code "NORMAL.PILLARS"}.
     * <p>
     * It uses the fixed enum names rather than the menu names, so renaming a map or difficulty in the menu never breaks
     * an existing save file
     * @param difficulty    the difficulty
     * @param map           the map
     * @return  the key used here in the save file
     */
    public static String key(Difficulty difficulty, GameMap map){
        return difficulty.name() + "." + map.name();
    }
}
