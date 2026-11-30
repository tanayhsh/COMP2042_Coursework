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

public class ViewManager {

    private static final String mainMenuFXML = "/resources/views/MainMenu.fxml";
    private static final String FONT_FOLDER = "/resources/views/res/";

    private final Stage primaryStage;
    private AnchorPane root;

    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    public ViewManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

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

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
        gameStage.setFullScreenExitHint("Press - to exit full screen");
    }

    public Stage getGameStage() {
        return gameStage;
    }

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
