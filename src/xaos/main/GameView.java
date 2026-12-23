package xaos.main;

import xaos.data.CaravanData;
import xaos.utils.ColorGL;
import xaos.utils.Point3DShort;

/**
 * What the game rules tell the outside: the panels and the sound. The rules only
 * know this, through GameEvents, and not who shows or plays it.
 */
public interface GameView {

    /** What a message is about. The panel has one tab for each, in this order. */
    enum MessageType {
        ANNOUNCEMENT, COMBAT, HEROES, SYSTEM
    }

    /**
     * A new world starts, so nothing from the previous one counts any more
     */
    void worldCreated();

    /**
     * @param color of the text, or null
     * @param place where it happened, or null
     * @param entityID who it is about, or GameEvents.NO_ENTITY
     */
    void showMessage(MessageType type, String text, ColorGL color, Point3DShort place, int entityID);

    /**
     * @param sound a name in audio.ini
     */
    void playSound(String sound);

    /**
     * Plays a sound that can only be heard while the player looks at that level of the map
     */
    void playSound(String sound, int level);

    boolean hasSound(String sound);

    /**
     * Something changed on this level, that can be seen from the levels above too
     */
    void levelChanged(int level);

    /**
     * The goods or the prices of the caravan changed
     */
    void caravanChanged(CaravanData caravan);

    void caravanLeft();

    /**
     * It is time to save the town
     *
     * @param text to show meanwhile
     */
    void autosave(String text);
}
