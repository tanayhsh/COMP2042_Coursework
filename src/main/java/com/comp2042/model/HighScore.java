package com.comp2042.model;

import java.util.HashMap;
import java.util.Map;

public class HighScore {

    private final Map<String, Integer> best = new HashMap<>();

    public HighScore(){
        for (Difficulty difficulty: Difficulty.values()){
            for (GameMap map : GameMap.values()){
                best.put(key(difficulty, map), 0);
            }
        }
    }

    public int getBest(Difficulty difficulty, GameMap map){
        return  best.get(key(difficulty, map));
    }

    public boolean submit(Difficulty difficulty, GameMap map, int score){
        if (score > getBest(difficulty, map)){
            best.put(key(difficulty, map), score);
            return true;
        }
        return false;
    }

    public void setBest(Difficulty difficulty, GameMap map,int score){
        best.put(key(difficulty, map), Math.max(0, score));
    }

    public static String key(Difficulty difficulty, GameMap map){
        return difficulty.name() + "." + map.name();
    }
}
