package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.*;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.RedCoin;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;

    @FXML private ComboBox<Difficulty> cmb_difficulty;
    @FXML private ComboBox<GameMap> cmb_map;
    @FXML private Label lbl_difficultyInfo;
    @FXML private Label lbl_mapInfo;
    @FXML private CheckBox chk_powerUp;


    private Scene gameScene;

    private ViewManager viewManager = Main.getViewManager();

    @FXML
    private void initialize(){
        cmb_difficulty.getItems().setAll(Difficulty.values());
        cmb_difficulty.setValue(Difficulty.EASY);
        cmb_difficulty.setOnAction(event -> updateDifficultyInfo());

        cmb_map.getItems().setAll(GameMap.values());
        cmb_map.setValue(GameMap.OPEN);
        cmb_map.setOnAction(event -> updateMapInfo());

        updateDifficultyInfo();
        updateMapInfo();

        viewManager.getPrimaryStage().setOnShown(event -> updateDifficultyInfo());
    }

    private Difficulty selectedDifficulty(){
        return cmb_difficulty.getValue();
    }

    private GameMap selectedMap(){
        return cmb_map.getValue();
    }

    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        launchSnake(gameStage, selectedDifficulty(), chk_powerUp.isSelected(), selectedMap());
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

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

    public ViewManager getViewManager() {
        return viewManager;
    }

    private void updateDifficultyInfo(){
        Difficulty difficulty = selectedDifficulty();
        lbl_difficultyInfo.setText(difficulty.getDescription()
                + "     Personal Best: " + Main.getHighScore().getBest(difficulty));
    }

    private void updateMapInfo(){
        GameMap map = selectedMap();
        lbl_mapInfo.setText(map.getDescription());
    }
}
