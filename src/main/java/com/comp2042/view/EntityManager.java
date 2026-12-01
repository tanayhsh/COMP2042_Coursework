package com.comp2042.view;

import com.comp2042.model.CoinType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.EnumMap;
import java.util.Map;

/**
 * Loads and holds every image used to draw the snake and the coins
 * <p>
 * All the images are loaded once, when the game starts, and reused every frame. Keeping them here, rather than inside
 * {@code Snake} or the coin classes, means the game rules don't depend on JavaFX, which allows those classes to be unit
 * tested without opening a window
 *
 * @author Tanay Hilesh Shah
 */
public class EntityManager {

    private static final String RESOURCE = "resources/views/res/";

    private final ImageView head = new ImageView(new Image(RESOURCE + "snakehead.png"));
    private final ImageView body = new ImageView(new Image(RESOURCE + "snakebody.png"));
    private final ImageView turn = new ImageView(new Image(RESOURCE + "snaketurnleft.png"));
    private final ImageView tail = new ImageView(new Image(RESOURCE + "snaketail.png"));

    /**
     * One image per coin type, looked up by coin's {@link CoinType}
     */
    private final Map<CoinType, Image> coinImages = new EnumMap<>(CoinType.class);

    /**
     * Loads every coin image
     */
    public EntityManager(){
        coinImages.put(CoinType.RED, new Image(RESOURCE +"redcoin.png"));
        coinImages.put(CoinType.GOLD, new Image(RESOURCE +"goldcoin.png"));
        coinImages.put(CoinType.BLUE, new Image(RESOURCE +"bluecoin.png"));
        coinImages.put(CoinType.RAINBOW, new Image(RESOURCE + "rainbowcoin.png"));
        coinImages.put(CoinType.SILVER, new Image(RESOURCE + "silvercoin.png"));
    }

    /**
     * Get the image used for the snake's head
     * @return the head image, which the view rotates to face the right way
     */
    public ImageView getHead() {
        return head;
    }

    /**
     * Gets the image used for a straight segment of the snake's body
     * @return the straight body image
     */
    public ImageView getBody() {
        return body;
    }

    /**
     * Gets the image used where the snake's body turns
     * @return the turn image
     */
    public ImageView getTurn() {
        return turn;
    }

    /**
     * Gets the image used for the end of the snake's tail
     * @return the tail image
     */
    public ImageView getTail() {
        return tail;
    }

    /**
     * Gets the picture for a type of coin
     * @param type the kind of coin to draw
     * @return the matching coin image
     */
    public Image getCoinImages(CoinType type) {
        return coinImages.get(type);
    }
}
