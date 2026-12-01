package com.comp2042;

import com.comp2042.model.HighScore;
import com.comp2042.savedata.HighScoreFile;
import com.comp2042.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * This is the starting point of the game
 * <p>
 * It opens the main menu and holds the whole app shares: the window manager and the high scores. The high scores are
 * loaded once the game starts, and saved again whenever a new record is set
 *
 * @author Tanay Hilesh Shah
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * high score file in the players home folder
     */
    private static final HighScoreFile highScoreFile = HighScoreFile.inUserHome();

    /**
     * The high scores, loaded from the file when the game starts. This must come after {@code highScoreFile}, because
     * Java sets up static fields in order
     */
    private static final HighScore highScore = highScoreFile.load();

    /**
     * Creates the app. JavaFX calls this automatically when the game  is launched
     */
    public Main(){
    }

    /**
     * Called by JavaFX when the app starts: sets up the window manager and shows the main menu
     * @param primaryStage the window JavaFX creates for the app
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager(primaryStage);
        viewManager.initializeMainMenu();
    }

    /**
     * Launches the game
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Gets the window manager, used to switch between the menu and the game
     * @return the shared view manager
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }

    /**
     * Gets the high scores shared by the menu and every game
     * @return the high scores
     */
    public static HighScore getHighScore(){
        return highScore;
    }

    /**
     * Saves the current high scores to the file, so they are kept after the game closes
     */
    public static void saveHighScore(){
        highScoreFile.save(highScore);
    }
}