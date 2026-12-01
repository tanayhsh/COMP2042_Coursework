package com.comp2042.savedata;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMap;
import com.comp2042.model.HighScore;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Saves valid high scores to a file and loads them back, so they're kept in between games.
 * <p>
 * Scores are stored as simple {@code KEY = value} lines, eg {@code NORMAL.PILLARS = 20}. This class only deals with
 * the file; rules about what counts as a record is in {@link HighScore}
 * <p>
 * Problems are handled gently: a missing file just means no score yet, a damaged line is skipped, and if saving fails
 * a warning is printed out and the game carries on
 *
 * @author Tanay Hilesh Shah
 */
public class HighScoreFile {

    private final Path path;

    /**
     * Sets up saving and loading for a specific file. Tests use this with a temporary folder so real records remain
     * untouched.
     * @param path the file to read and write from
     */
    public HighScoreFile(Path path){
        this. path = path;
    }

    /**
     * Gets the file the game uses: {@code .snakegame/highscores.properties} inside the player folder home. Using the
     * home folder means it will work on any computer, with no paths written to code
     * @return a high score file in the user's home folder
     */
    public static HighScoreFile inUserHome(){
        return new HighScoreFile(Path.of(System.getProperty("user.home"), ".snakegame", "highscores.properties"));
    }

    /**
     * Loads the saved high scores
     * <p>
     *  If there's no file every high score starts at zero. Lines that aren't valid numbers are ignored.
     * @return the saved score, or all zero is there is none
     */
    public HighScore load(){
        HighScore score = new HighScore();
        if (!Files.exists(path)){
            return score;
        }

        Properties saved = new Properties();
        try (Reader reader = Files.newBufferedReader(path)){
            saved.load(reader);
        } catch (IOException e){
            System.err.println("Could not read high scores from " + path + ": " + e.getMessage());
            return score;
        }

        for (Difficulty difficulty : Difficulty.values()){
            for (GameMap map : GameMap.values()){
                String value = saved.getProperty(HighScore.key(difficulty, map));
                if (value == null && map == GameMap.OPEN) {
                    value = saved.getProperty(difficulty.name());
                }
                if (value == null) continue;
                try{
                    score.setBest(difficulty, map, Integer.parseInt(value.trim()));
                } catch (NumberFormatException e){
                    // damaged entry; keep 0
                }
            }
        }
        return score;
    }

    /**
     * Saves every high score to the file, creating its folder if need be
     * <p>
     * If saving fails, a warning is printed instead of crashing
     * @param score the high score to save
     */
    public void save(HighScore score){
        Properties toSave = new Properties();
        for (Difficulty difficulty : Difficulty.values()){
            for (GameMap map : GameMap.values()){
                toSave.setProperty(HighScore.key(difficulty, map),
                        String.valueOf(score.getBest(difficulty, map)));
            }
        }
        try{
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)){
                toSave.store(writer, "Snake Game High Score");
            }
        } catch (IOException e){
            System.err.println("Could not save high score to " + path + ": " + e.getMessage());
        }
    }
}


