package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.*;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.CoinEffectContext;
import com.comp2042.model.coin.CoinFactory;
import com.comp2042.model.coin.RedCoin;
import com.comp2042.view.GameView;
import com.comp2042.view.Sound;
import com.comp2042.view.ViewManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Runs a single game: it moves the snake on a timer, reacts to key presses, and tells the view what to show
 * <p>
 * The model ({@link Snake}, {@link Game}, {@link Obstacle}) hold the rules, {@link GameView} does the drawing, and
 * this class connects the two. It also implements {@link CoinEffectContext}, which is how the coins apply their effects
 * on teh snake without needing to know about the controller itself.
 *
 * @author Tanay Hilesh Shah
 */
public class GameController implements CoinEffectContext{
    private Snake snake;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private Obstacle obstacle;

    /**
     * The direction the player has asked to move
     */
    private KeyCode key = KeyCode.LEFT;
    /**
     * The direction the snake moved on the last turn which is used to check if the turns are illegal or not
     */
    private KeyCode movedKey = KeyCode.LEFT;
    /**
     * Stops more than one turn executing between two turns
     */
    private boolean keyPressed = false;
    private boolean paused = false;

    private final CoinFactory coinFactory;
    private final Sound sound = new Sound();
    private final HighScore highScore;
    /**
     * Makes sure the game's score is only recorded once
     */
    private boolean scoreRecorded = false;

    /**
     * what to do when a new high score is set
     */
    private final Runnable onNewHighScore;

    /**
     *  Sets up a game with everything it needs
     *
     * @param snake             the players snake
     * @param coin              the first coin on the board
     * @param game              the score, difficulty and board size
     * @param gameView          it draws the game
     * @param obstacle          the permanent walls and the temporary silver coin obstacles
     * @param stage             used for full screen
     * @param highScore         the saved best score
     * @param onNewHighScore    run whenever the players score beats the current best score.
     */
    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage, HighScore highScore, Runnable onNewHighScore) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.coinFactory = new CoinFactory(game.getDifficulty());
        this.highScore = highScore;
        this.obstacle = obstacle;
        this.onNewHighScore = onNewHighScore;

        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
        gameView.setBestScore(highScore.getBest(game.getDifficulty(), game.getMap()));
    }

    /**
     * This is the games loop. Each keyframe is one move; The play rate is set to the difficulty's speed
     */
    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));

    /**
     * Plays one step on the game: moves the snake, handles eating a coin, checks for a win, then redraws everything
     */
    private void tick(){
        if (snake.isDead()) {
            return;
        } else {
            snake.move(toDirection(key));
            movedKey = key;

            if (!snake.isDead() && snake.ateCoin(coin)) {
                sound.playCoin();
                powerCoin();
                game.incScore();
                if (game.gameWon()) {
                    animation.stop();
                    gameView.drawGrid(coin, snake, obstacle);
                    gameView.gameWon();
                    gameView.updateScoreLabel();
                    recordScoreIfOver();
                    return;
                }
                newCoin();
            }

            keyPressed = false;

            gameView.drawGrid(coin, snake, obstacle);

            gameView.gameWon();
            gameView.gameOver(snake);
            gameView.updateScoreLabel();
            recordScoreIfOver();
        }
    }

    /**
     * Turns an arrow key into the matching {@link Direction}.
     * @param code  the key that was pressed
     * @return the direction for that key, or left for everything else
     */
    private static Direction toDirection(KeyCode code){
        switch (code){
            case UP:
                return Direction.UP;
            case DOWN:
                return Direction.DOWN;
            case RIGHT:
                return Direction.RIGHT;
            default:
                return Direction.LEFT;
        }
    }

    /**
     * Checks whether the game has finished, either by the snake dying or the board is full
     * @return  {@code true} if the game is over
     */
    private boolean isGameOver(){
        return snake.isDead() || game.gameWon();
    }

    /**
     * Responds to a key pressed during the game.
     * <p>
     * Arrow keys start the game and turn the snake, P pauses, M mutes, TAB restarts, ESC goes back to the main menu and
     * PLUS/MINUS toggle fullscreen
     * Arrows are ignored while the game is paused or once the game is over
     * @param event the key press from JavaFX
     */
    public void handle(KeyEvent event) {
        KeyCode code = event.getCode();
        if (code.isArrowKey() && !isGameOver() && !paused){
            boolean turning = valKey(code);

            if (turning || code == key){
                animation.play();
            }

            if (turning && !keyPressed){
                key = code;
                keyPressed = true;
                gameView.turnDir(snake, movedKey, key);
            }
        }

        if (event.getCode().equals(KeyCode.P)) {
            togglePaused();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
        }

        if (code == KeyCode.PLUS || code == KeyCode.ADD || code == KeyCode.EQUALS){
            gameView.scaleToFullscreen(true, stage, obstacle, snake, coin);
        }

        if (code == KeyCode.MINUS || code == KeyCode.SUBTRACT){
            gameView.scaleToFullscreen(false, stage, obstacle, snake, coin);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            animation.stop();
            paused = false;
            ViewManager viewManager = Main.getViewManager();
            viewManager.getPrimaryStage().show();
            viewManager.getGameStage().close();
        }

        if (event.getCode() == KeyCode.M){
            boolean muted = sound.toggleMute();
            gameView.showMuted(muted);
        }
    }

    /**
     * Checks whether an arrow key input is a proper 90-degree turn
     * <p>
     * It compares against the way teh snake last actually moved, not the last key pressed, so pressing two keys in quick
     * succession cant reverse the direction of the snake, into itself
     * @param newKey the key that was pressed
     * @return {@code true} if the next input direction is perpendicular to the current input direction
     */
    private boolean valKey(KeyCode newKey){
        if (!newKey.isArrowKey()) return false;
        
        Direction wanted = toDirection(newKey);
        Direction moved = toDirection(movedKey);
        
        return wanted != moved && !wanted.isOpposite(moved);
    }

    /**
     * Starts the same game from scratch (used by TAB). Permanent walls stays but temporary silver coin walls, the snake
     * and on screen messages are reset
     */
    private void reset() {

        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new RedCoin(game.getWidth(), game.getHeight(), snake, obstacle);

        animation.setRate(game.getSpeed());
        gameView.resetTurns();
        key = KeyCode.LEFT;
        movedKey = KeyCode.LEFT;
        keyPressed = false;
        paused = false;
        gameView.showPaused(false);
        game.resetScore();
        obstacle.reset();

        gameView.gameWon();
        gameView.gameOver(snake);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snake, obstacle);

        scoreRecorded = false;

        gameView.showNewHighScore(false);
    }

    /**
     * Applies effects of the coin that was just eating. Any effects from the previous coin are cleared first, then it
     * adds the current coins effects
     */
    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snake.ignoreBorders(false);

        coin.applyEffect(this);
        game.addPoints(coin.getPoints());
    }

    /**
     * Places the next coin, letting {@link CoinFactory} decide what kind it will be
     */
    private void newCoin() {
        coin = coinFactory.create(game.getWidth(), game.getHeight(), snake, obstacle, game.isPowerUp());
    }

    /**
     * Pauses ort resumes to game
     * Hides or shows the paused message
     * Only works during the game is being played
     */
    private void togglePaused(){
        if (isGameOver()){
            return;
        }
        if (paused){
            paused = false;
            animation.play();
        } else if (animation.getStatus() == Animation.Status.RUNNING) {
            paused = true;
            animation.pause();
        }
        gameView.showPaused(paused);
    }

    /**
     * Submits the score one the game ends. If the current score is higher than the high score then it is saved as the
     * new high score and the label NEW HIGH SCORE! is shown
     * Only runs once per game
     */
    private void recordScoreIfOver(){
        if  (scoreRecorded || !isGameOver()){
            return;
        }
        scoreRecorded = true;

        boolean newRecord = highScore.submit(game.getDifficulty(), game.getMap(), game.getScorePoints());
        if (newRecord){
            onNewHighScore.run();
        }
        gameView.setBestScore(highScore.getBest(game.getDifficulty(), game.getMap()));
        gameView.showNewHighScore(newRecord);
    }

    /**
     * Gives coins access to the snake, for effects like letting it pass through walls
     * @return the current snake
     */
    @Override
    public Snake getSnake() {
        return snake;
    }

    /**
     * Gives coins access to the game, for effects that change how many coins are needed to win the game
     * @return the current game
     */
    @Override
    public Game getGame() {
        return game;
    }

    /**
     * Gives coin access to the game, so silver coins can spawn more obstacles
     * @return the permanent walls and temporary silver coin walls
     */
    @Override
    public Obstacle getObstacle() {
        return obstacle;
    }

    /**
     * Speeds us the game by a given amount on top of the speed set by the difficulty
     * @param bonus extra moved per second
     */
    @Override
    public void setSpeedBonus(double bonus){
        animation.setRate(game.getSpeed() + bonus);
    }
}
