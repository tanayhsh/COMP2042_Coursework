package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.*;
import java.util.List;

/**
 * Draws the game and its on-screen messages
 * <p>
 * Each frame it paints on the board, coin, snake and the obstacles onto a canvas. It also owns the labels (score,
 * game over, paused, etc) and handles switchingto fullscreen. It never makes the game decisions itself: the controller
 * tells it what to show
 *
 * @author Tanay Hilesh Shah
 */
public class GameView {

    private Canvas gridCanvas;
    private GraphicsContext gc;

    private Label gameOverLabel;
    private Label gameWonLabel;
    private Label scoreLabel;
    private Label pausedLabel;
    private Label mutedLabel;
    private Label newHighScoreLabel;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private Game game;

    /**
     * The window's starting width and height, used to scale to fullscreen
     */
    private double initX;
    private double initY;

    /**
     * How much bigger everything is drawn in fullscreen (1 in a normal window)
     */
    private double fullScale = 1;
    private boolean fullSize = false;

    /**
     * Remembers where the snake turned, and which way, so the corner entity can be drawn
     */
    private final int[][] turnArray;
    private final EntityManager entity = new EntityManager();
    private int bestScore;

    /**
     * Color for the obstacles added by silver coins, so they are not the same color as the walls
     */
    private static final Color spawn_colour = Color.web("#555555");

    /**
     * Sets up a view for a given game, with room to track turns on every cell
     * @param game the game bi=eing shown
     */
    public GameView(Game game) {
        this.game = game;
        this.turnArray = new int[game.getWidth()][game.getHeight()];
    }

    /**
     * Created the canvas and all the labels, and draws the first frame. Must be called before
     * {@link #attachTo(StackPane)}
     * @param scene     the scene the game is shown in, it sets the canvas size
     * @param snake     the snake to draw
     * @param coin      the first coin
     * @param obstacle  the walls and obstacles
     */
    public void makeScene(Scene scene, Snake snake, Coin coin, Obstacle obstacle) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(gameScene.getWidth(), gameScene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snake, obstacle);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setVisible(true);

        pausedLabel = new Label("Paused");
        pausedLabel.setStyle("-fx-font-size: 16; -fx-background-color: rgba(255,255,255,0.8); -fx-background-radius: 6; -fx-padding: 2 8 2 8;");
        pausedLabel.setVisible(false);

        mutedLabel = new Label("Muted");
        mutedLabel.setStyle("-fx-font-size: 16; -fx-background-color: rgba(255,255,255,0.8); -fx-background-radius: 6; -fx-padding: 2 8 2 8;");
        mutedLabel.setVisible(false);

        newHighScoreLabel = new Label("NEW HIGH SCORE");
        newHighScoreLabel.setStyle("-fx-font-size: 24; -fx-text-fill: #d4a017;");
        newHighScoreLabel.setVisible(false);

        updateScoreLabel();
    }

    /**
     * Shows or hides the PAUSED message
     * @param paused {@code true} to show it
     */
    public void showPaused(boolean paused) {
        pausedLabel.setVisible(paused);
    }

    /**
     * Shows or hides the MUTED message
     * @param muted {@code true} to show it
     */
    public void showMuted(boolean muted) {
        mutedLabel.setVisible(muted);
    }

    /**
     * Switches between fullscreen and a normal window, scaling the board and text to fit
     * @param fullScreen        {@code true} for fullscreen, {@code false} for normal window
     * @param primaryStage      the game window
     * @param obstacle          the walls and obstacles, to redraw
     * @param snake             the snake, to redraw
     * @param coin              the coin, to redraw
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snake, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double heightScale = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double widthScale = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullSize) {
            fullScale = Math.min(heightScale, widthScale);
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullSize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullSize = false;
        }

        String bigLabel = fullScreen ? "fx-font-size 50;" : "fx-font-size: 15";
        String scoreSize = fullScreen ? "fx-font-size 35;" : "fx-font-size: 14";
        gameOverLabel.setStyle(bigLabel);
        gameWonLabel.setStyle(bigLabel);
        scoreLabel.setStyle(scoreSize);

        drawGrid(coin, snake, obstacle);
    }

    /**
     * Draws one full frame: the background, the coin, the snake, then the walls and silver coin obstacles in different
     * colors
     * @param coin          the coin to draw
     * @param snake         the snake to draw
     * @param obstacle      the wall and obstacle to redraw
     */
    public void drawGrid(Coin coin, Snake snake, Obstacle obstacle) {
        gc.setFill(game.getColor());
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(entity.getCoinImages(coin.getType()), (coin.getPos().x * game.getCellSize()) * fullScale, (coin.getPos().y * game.getCellSize()) * fullScale, game.getCellSize() * fullScale - 3 * fullScale, game.getCellSize() * fullScale - 3 * fullScale);

        List<Point> body = snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            drawBody(snake, body, body.get(i), i);
        }

        drawHead(snake);

        gc.setFill(obstacle.getColor());
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * game.getCellSize() * fullScale, point.y * game.getCellSize() * fullScale, game.getCellSize() * fullScale, game.getCellSize() * fullScale);
        }

        gc.setFill(spawn_colour);
        for (Point point : obstacle.getSpawned()) {
            gc.fillRect(point.x * game.getCellSize() * fullScale, point.y * game.getCellSize() * fullScale, game.getCellSize() * fullScale, game.getCellSize() * fullScale);
        }
    }

    /**
     * Draws the snake's head, turned to face the way its moving.
     * @param snake the snake whose head to redraw
     */
    private void drawHead(Snake snake) {
        entity.getHead().setRotate(snake.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = entity.getHead().snapshot(params, null);
        gc.drawImage(rotatedImage, (snake.getHead().x * game.getCellSize()) * fullScale, (snake.getHead().y * game.getCellSize()) * fullScale, game.getCellSize() * fullScale, game.getCellSize() * fullScale);
    }

    /**
     * Draws one piece of the snake's body
     * <p>
     * It picks the right entity for the piece: the tail at the end, a body turn, or a straight piece and rotates them
     * to match. Once the tail has passed the turn, that corner is forgotten
     * @param snake     the snake being redrawn
     * @param body      the snake's body, fetched once per frame
     * @param point     where this piece is
     * @param index     the piece's position is the body (0 is the tail)
     */
    private void drawBody(Snake snake, List<Point> body, Point point, int index) {
        Image rotatedImage;
        if (body.size() <= 1) {
            entity.getTail().setRotate(snake.getSnakeDir());
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = entity.getTail().snapshot(params, null);
        } else if (index == 0) {
            int rotateTail = tailRotation(body.get(0), body.get(1));
            entity.getTail().setRotate(rotateTail);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = entity.getTail().snapshot(params, null);
        } else if (index > 0 && (turnArray[(int) body.get(index).getX()][(int) body.get(index).getY()] != 0)) {
            entity.getTurn().setRotate(90 * turnArray[(int) body.get(index).getX()][(int) body.get(index).getY()]);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = entity.getTurn().snapshot(params, null);
        } else {
            entity.getBody().setRotate(snake.getBodyDir(index));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = entity.getBody().snapshot(params, null);
        }

        if (turnArray[(int) body.get(0).getX()][(int) body.get(0).getY()] != 0) {
            turnArray[(int) body.get(0).getX()][(int) body.get(0).getY()] = 0;
        }

        gc.drawImage(rotatedImage, (point.x * game.getCellSize()) * fullScale, (point.y * game.getCellSize()) * fullScale, game.getCellSize() * fullScale, game.getCellSize() * fullScale);
    }

    /**
     * Remembers a turn at the snake's current head position, so a corner piece is drawn there as the body passes.
     * The number stored (1 to 4) says which corner turns; 0 means no turn
     * @param snake the snake that is turning
     * @param from  the direction that the snake was moving
     * @param to    the direction its turning to
     */
    public void turnDir(Snake snake, KeyCode from, KeyCode to) {

        int x = snake.getHead().x;
        int y = snake.getHead().y;

        if ((from == KeyCode.LEFT && to == KeyCode.UP) || (from == KeyCode.DOWN && to == KeyCode.RIGHT)) {
            turnArray[x][y] = 2;
        } else if ((from == KeyCode.LEFT && to == KeyCode.DOWN) || (from == KeyCode.UP && to == KeyCode.RIGHT)) {
            turnArray[x][y] = 3;
        } else if ((from == KeyCode.RIGHT && to == KeyCode.UP) || (from == KeyCode.DOWN && to == KeyCode.LEFT)) {
            turnArray[x][y] = 1;
        } else if ((from == KeyCode.UP && to == KeyCode.LEFT) || (from == KeyCode.RIGHT && to == KeyCode.DOWN)) {
            turnArray[x][y] = 4;
        } else turnArray[x][y] = 0;
    }

    /**
     * Shows GAME OVER when the snake has died, and hides it again after a restart
     * @param snake     the snake to check
     */
    public void gameOver(Snake snake) {
        if (snake.isDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snake.isDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    /**
     * Shows YOU WON! once the board is filled, and hides it again after a restart
     */
    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    /**
     * Updates the score text at the bottom with the current points and the best score
     */
    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints() + "    Personal Best: " + bestScore);
    }

    /**
     * Sets the best score shown next to the current score
     * @param best the best score for this difficulty and map
     */
    public void setBestScore(int best){
        bestScore = best;
        if (scoreLabel != null) {
            updateScoreLabel();
        }
    }

    /**
     * Shows or hides the NEW HIGH SCORE! message
     * @param show {@code true} to show it
     */
    public void showNewHighScore(boolean show){
        newHighScoreLabel.setVisible(show);
    }

    /**
     * Forgets every remembered turn, so a restarted game has no left-over turn pieces
     */
    public void resetTurns() {
        for (int[] coloumn : turnArray) {
            java.util.Arrays.fill(coloumn, 0);
        }
    }

    /**
     * Adds the canvas and all the labels to the window and outs each label in its place: messages at the top, score
     * at the bottom, MUTED in the corner
     * @param pane the pane tht fills the game window
     */
    public void attachTo(StackPane pane) {
        pane.getChildren().addAll(gridCanvas, gameOverLabel, gameWonLabel, scoreLabel, pausedLabel, mutedLabel, newHighScoreLabel);
        pane.setPadding(new Insets(20));
        StackPane.setAlignment(gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(scoreLabel, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(pausedLabel, Pos.CENTER);
        StackPane.setAlignment(mutedLabel, Pos.TOP_RIGHT);
        StackPane.setAlignment(newHighScoreLabel, Pos.CENTER);
    }

    /**
     * Works out which way the tail entity should point: away from the next piece of the body
     * <p>
     * Pieces on opposite edges of the board count as neighbors, so the tail stays correct while the snake wraps
     * through a border. We keep it static so it can be tested in its own
     * @param tail  the tail's position
     * @param next  the body piece just infront of the tail
     * @return the tail's rotation i degrees (0, 90, 180 or 270)
     */
    public static int tailRotation(Point tail, Point next) {
        int dx = next.x - tail.x;
        int dy = next.y - tail.y;

        if (Math.abs(dx) > 1) {
            dx = -Integer.signum(dx);
        }
        if (Math.abs(dy) > 1) {
            dy = -Integer.signum(dy);
        }

        if (dy == -1) return 0;
        if (dy == 1) return 180;
        if (dx == -1) return 270;
        return 90;
    }
}
