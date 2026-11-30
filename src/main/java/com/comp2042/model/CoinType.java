package com.comp2042.model;

/**
 * The different kinds of coins in the game
 * <p>
 * Coins report their type instead of holding their own image,  so the model stays free of drawing code and view can
 * pick the matching picture. The type is also used to set how often each coin appears
 *
 * @author Tanay Hilesh Shah
 */
public enum CoinType {

    /**
     * See {@link com.comp2042.model.coin.RedCoin}
     */
    RED,

    /**
     * See {@link com.comp2042.model.coin.BlueCoin}
     */
    BLUE,

    /**
     * See {@link com.comp2042.model.coin.GoldCoin}
     */
    GOLD,

    /**
     * See {@link com.comp2042.model.coin.RainbowCoin}
     */
    RAINBOW,

    /**
     * See {@link com.comp2042.model.coin.SilverCoin}
     */
    SILVER
}
