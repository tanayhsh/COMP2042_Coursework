package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.*;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.RedCoin;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Runs the main menu, where the player can choose a map and a difficulty for that map, turn power ups on or off, and
 * start a game
 * <p>
 * The menu's layout lives off the code in {@code MainMenu.fxml}; this class only handles what happens when the player
 * uses it. The dropdown menu are filled straight from the {@link Difficulty} and {@link GameMap} enums, so any map can
 * have any difficulty.
 *
 * @author Tanay Hilesh Shah
 */
public class MainMenuController {

    /**
     * board width
     */
    private static final int X_VALUE = 20;
    /**
     * board height
     */
    private static final int Y_VALUE = 20;

    @FXML private ComboBox<Difficulty> cmb_difficulty;
    @FXML private ComboBox<GameMap> cmb_map;
    @FXML private Label lbl_difficultyInfo;
    @FXML private Label lbl_mapInfo;
    @FXML private CheckBox chk_powerUp;
    @FXML private Label lbl_best;

    private Scene gameScene;

    private ViewManager viewManager = Main.getViewManager();

    /**
     * Creates the menu controller. JavaFX calls this automatically when it loads {@code MainMenu.fxml}
     */
    public MainMenuController(){
    }

    /**
     * Fills the dropdown menu and picks the choices picked by the player. JavaFX calls this automatically once the FXML
     * has loaded
     * <p>
     * The text under the dropdowns is refreshed per map per difficulty. Personal best is also updated to show the
     * personal best per map per difficulty
     */
    @FXML
    private void initialize(){
        cmb_difficulty.getItems().setAll(Difficulty.values());
        cmb_difficulty.setValue(Difficulty.NORMAL);
        cmb_difficulty.setOnAction(event -> updateInfo());

        cmb_map.getItems().setAll(GameMap.values());
        cmb_map.setValue(GameMap.OPEN);
        cmb_map.setOnAction(event -> updateInfo());

        updateInfo();

        viewManager.getPrimaryStage().setOnShown(event -> updateInfo());
    }

    /**
     * Gets the difficulty currently chosen in the dropdown menu
     * @return the selected difficulty
     */
    private Difficulty selectedDifficulty(){
        return cmb_difficulty.getValue();
    }

    /**
     * Gets the map currently chosen in the dropdown menu
     * @return the selected map
     */
    private GameMap selectedMap(){
        return cmb_map.getValue();
    }

    /**
     * Starts the game with the chosen difficulty and the chosen map. Called by the Start Button which opens the game
     * window and hides the menu
     */
    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        launchSnake(gameStage, selectedDifficulty(), chk_powerUp.isSelected(), selectedMap());
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    /**
     * Builds everything a new game need and integrates it
     * @param gameStage     the window the where the game is shown
     * @param difficulty    the chosen difficulty
     * @param powerUp       whether power up coins appear or not
     * @param map           the chosen map
     */
    private void launchSnake(Stage gameStage, Difficulty difficulty, boolean powerUp, GameMap map) {
        Game game = new Game(X_VALUE, Y_VALUE, powerUp, difficulty, map);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        obstacle.setWalls(game.getMap().getWalls());
        Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new RedCoin(game.getWidth(), game.getHeight(), snake, obstacle);

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snake, coin, game, gameView, obstacle, gameStage, Main.getHighScore(), Main :: saveHighScore);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getCellSize(), game.getHeight() * game.getCellSize());

        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snake, coin, obstacle);
        gameView.attachTo(gamePane);
    }

    /**
     * Updates the information under the dropdown menus in the main menu: it shows a description of the chosen map,
     * a description of  the chosen difficulty and the personal best for that map on that difficulty
     */
    private void updateInfo(){
        Difficulty difficulty = selectedDifficulty();
        GameMap map = selectedMap();
        lbl_difficultyInfo.setText(difficulty.getDescription());
        lbl_mapInfo.setText(map.getDescription());
        lbl_best.setText("Personal Best: " + Main.getHighScore().getBest(difficulty, map));
    }
}