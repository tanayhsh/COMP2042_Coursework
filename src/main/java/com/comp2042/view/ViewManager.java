package com.comp2042.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * Looks after the game's two windows: the main menu and the game itself
 * <p>
 * It loads the menu from {@code MainMenu.fxml}, sets up the game window when a game starts, and loads the pixel fonts
 * before anything is shown. If the menu file is missing, it stops straight away with a clear message instead of
 * crashing later with a confusing error
 *
 * @author Tanay Hilesh Shah
 */
public class ViewManager {

    /**
     * main menu layout
     */
    private static final String mainMenuFXML = "/resources/views/MainMenu.fxml";
    /**
     * font files
     */
    private static final String FONT_FOLDER = "/resources/views/res/";

    private final Stage primaryStage;
    private AnchorPane root;

    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /**
     * Sets up the view manager using the window JavaFX creates when the app starts
     * @param primaryStage the window used for the main menu
     */
    public ViewManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    /**
     * Loads the fonts and the main menu, then shows the menu window
     * @throws IllegalArgumentException if the main menu files is missing or cant be loaded
     */
    public void initializeMainMenu() {
        loadFonts();
        URL location = ViewManager.class.getResource(mainMenuFXML);
        if (location == null){
            throw new IllegalStateException("Main menu FXML not found at " + mainMenuFXML);
        }
        try {
            FXMLLoader loader = new FXMLLoader(location);
            root = loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load main menu form " + mainMenuFXML);
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Gets the main menu window
     * @return the menu window
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Creates a fresh window for a game, with the title, icon and fullscreen hint
     */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
        gameStage.setFullScreenExitHint("Press - to exit full screen");
    }

    /**
     * Gets teh window game is shown in
     * @return the game window
     */
    public Stage getGameStage() {
        return gameStage;
    }

    /**
     * Loads the pixel fonts so the menu and gme text can use them
     * <p>
     * They're loaded in code rather than through the CSS file, because the CSS file failed to find them. If a font
     * cannot be loaded, a message says why and the game continues normally
     */
    private static void loadFonts() {
        for (String file : new String[] {"SFPixelate.ttf", "SFPixelateShaded-Bold.ttf"}) {
            try (InputStream in = ViewManager.class.getResourceAsStream(FONT_FOLDER + file)) {
                if (in == null) {
                    System.err.println("Font file not found: " + FONT_FOLDER + file);
                } else if (Font.loadFont(in, 12) == null) {
                    System.err.println("Font file found but could not be read: " + file);
                }
            } catch (IOException e) {
                System.err.println("Could not open font: " + file + " (" + e.getMessage() + ")");
            }
        }
    }
}
