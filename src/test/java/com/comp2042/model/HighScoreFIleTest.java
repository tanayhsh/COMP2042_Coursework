package com.comp2042.model;

import com.comp2042.savedata.HighScoreFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class HighScoreFIleTest {

    @TempDir
    Path tempDir;

    @Test
    void readAndWriteScoreProperly(){
        HighScoreFile file = new HighScoreFile(tempDir.resolve("scores.properties"));
        HighScore score = new HighScore();
        score.submit(Difficulty.EASY, GameMap.OPEN, 20);
        score.submit(Difficulty.HARD, GameMap.OPEN, 25);

        file.save(score);
        HighScore loaded = file.load();

        assertEquals(20, loaded.getBest(Difficulty.EASY, GameMap.OPEN));
        assertEquals(25, loaded.getBest(Difficulty.HARD, GameMap.OPEN));
        assertEquals(0, loaded.getBest(Difficulty.NORMAL, GameMap.OPEN));
    }

    @Test
    void startScoreAtZeroWhenFileMissing(){
        HighScore loaded = new HighScoreFile(tempDir.resolve("does-not-exist.properties")).load();
        for (Difficulty difficulty : Difficulty.values()){
            for (GameMap map : GameMap.values()){
                assertEquals(0, loaded.getBest(difficulty, map));
            }
        }
    }

    @Test
    void negativeScoresAreSkipped() throws IOException {
        Path path = tempDir.resolve("score.properties");
        Files.writeString(path, "EASY=abc\nNORMAL=20\nHARD=-3\n");

        HighScore loaded = new HighScoreFile(path).load();

        assertEquals(0, loaded.getBest(Difficulty.EASY, GameMap.OPEN));
        assertEquals(20, loaded.getBest(Difficulty.NORMAL, GameMap.OPEN));
        assertEquals(0, loaded.getBest(Difficulty.HARD, GameMap.OPEN));
    }

    @Test
    void createMissingFolderWhenSaving(){
        Path path = tempDir.resolve("nested/folder/scores.properties");
        new HighScoreFile(path).save(new HighScore());
        assertTrue(Files.exists(path));
    }

}
