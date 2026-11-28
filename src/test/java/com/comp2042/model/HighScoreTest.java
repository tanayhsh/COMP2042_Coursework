package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HighScoreTest {

    private HighScore score;

    @BeforeEach
    void setup(){
        score = new HighScore();
    }

    @Test
    void everyDifficultyStartsAtZero(){
        for (Difficulty difficulty: Difficulty.values()){
            for(GameMap map : GameMap.values()){
                assertEquals(0, score.getBest(difficulty, map));
            }
        }
    }

    @Test
    void higherScoreChangesBestScoreValue(){
        assertTrue(score.submit(Difficulty.NORMAL, GameMap.OPEN, 40));
        assertEquals(40, score.getBest(Difficulty.NORMAL, GameMap.OPEN));
    }

    @Test
    void lowerOrEqualDoesntChangeBestScoreValue(){
        score.submit(Difficulty.NORMAL, GameMap.OPEN, 40);
        assertFalse(score.submit(Difficulty.NORMAL, GameMap.OPEN, 25));
        assertFalse(score.submit(Difficulty.NORMAL, GameMap.OPEN, 40));
        assertEquals(40, score.getBest(Difficulty.NORMAL, GameMap.OPEN));
    }

    @Test
    void scoringZeroHasNoEffectOnBestScore(){
        assertFalse(score.submit(Difficulty.EASY, GameMap.OPEN, 0));
    }

    @Test
    void differentDifficultyGotDifferentBestScores(){
        score.submit(Difficulty.EASY, GameMap.OPEN, 100);
        score.submit(Difficulty.NORMAL, GameMap.OPEN, 50);
        score.submit(Difficulty.HARD ,GameMap.OPEN, 30);
        assertEquals(100, score.getBest(Difficulty.EASY, GameMap.OPEN));
        assertEquals(50, score.getBest(Difficulty.NORMAL, GameMap.OPEN));
        assertEquals(30, score.getBest(Difficulty.HARD, GameMap.OPEN));
    }

    @Test
    void negativeValueIsTreatedAsZero(){
        score.setBest(Difficulty.NORMAL, GameMap.OPEN, -5);
        assertEquals(0, score.getBest(Difficulty.NORMAL, GameMap.OPEN));
    }

    @Test
    void differentMapsGotDifferentHighScores(){
        score.submit(Difficulty.NORMAL, GameMap.OPEN, 20);
        score.submit(Difficulty.NORMAL, GameMap.MAZE, 25);
        assertEquals(20, score.getBest(Difficulty.NORMAL, GameMap.OPEN));
        assertEquals(25, score.getBest(Difficulty.NORMAL, GameMap.MAZE));
        assertEquals(0, score.getBest(Difficulty.NORMAL, GameMap.BOX));
    }
}
