package com.comp2042.view;

import javafx.scene.media.AudioClip;

import java.net.URL;

/**
 * Plays the game's sound effects and keeps track if the sound is muted or not
 * <p>
 * The coin sound is loaded once the game starts and reused everytime, so playing it is instant, Keeping audio in its
 * own class means the controller only has to say "a coin was eaten", and the rules of the game never deal with sound
 * @author Tanay Hilesh Shah
 */
public class Sound {

    /**
     * Where the coin sound is stored
     */
    private static final String coinSound = "/resources/views/res/coinSound.wav";

    private final AudioClip coinClip;
    private boolean muted = false;

    /**
     * Loads the coin sound
     * @throws IllegalArgumentException if the sound file can't be found, so the problem is obvious straight away
     *                                  instead of the game having no sound
     */
    public Sound(){
        URL location = Sound.class.getResource(coinSound);
        if (location == null){
            throw new IllegalStateException("Coin sound not found at: " + coinSound);
        }
        coinClip = new AudioClip(location.toExternalForm());
    }

    /**
     * Plays the coin sound, unless sound is muted
     */
    public void playCoin(){
        if (!muted){
            coinClip.play();
        }
    }

    /**
     * Switches sound off if it's on, or back on it if it's off
     * @return {@code true} if the sound is now muted,  so the view can show or hide MUTED
     */
    public boolean toggleMute(){
        muted = !muted;
        return muted;
    }
}
