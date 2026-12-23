package xaos.main;

import xaos.data.CaravanData;
import xaos.main.GameView.MessageType;
import xaos.utils.ColorGL;
import xaos.utils.Point3DShort;

/**
 * Where the game rules report what happens. Without a view nobody listens, and
 * the rules work the same.
 */
public final class GameEvents {

    public static final int NO_ENTITY = -1;

    // Sounds of audio.ini that the rules use
    public static final String SOUND_MINE = "fxmine"; //$NON-NLS-1$
    public static final String SOUND_EAT = "fxeat"; //$NON-NLS-1$
    public static final String SOUND_BUILDING = "fxbuilding"; //$NON-NLS-1$
    public static final String SOUND_DEAD = "fxdead"; //$NON-NLS-1$
    public static final String SOUND_NEW_IMMIGRANTS = "fxnewimmigrants"; //$NON-NLS-1$
    public static final String SOUND_NEW_HERO = "fxnewhero"; //$NON-NLS-1$
    public static final String SOUND_CARAVAN = "fxcaravan"; //$NON-NLS-1$

    private static GameView view;

    private GameEvents() {
    }

    public static void setView(GameView newView) {
        view = newView;
    }

    public static void worldCreated() {
        if (view != null) {
            view.worldCreated();
        }
    }

    public static void message(MessageType type, String text) {
        message(type, text, null, null, NO_ENTITY);
    }

    public static void message(MessageType type, String text, ColorGL color) {
        message(type, text, color, null, NO_ENTITY);
    }

    public static void message(MessageType type, String text, ColorGL color, Point3DShort place) {
        message(type, text, color, place, NO_ENTITY);
    }

    public static void message(MessageType type, String text, ColorGL color, Point3DShort place, int entityID) {
        if (view != null) {
            view.showMessage(type, text, color, place, entityID);
        }
    }

    public static void sound(String sound) {
        if (view != null) {
            view.playSound(sound);
        }
    }

    /**
     * A sound that can only be heard while the player looks at that level of the map
     */
    public static void sound(String sound, int level) {
        if (view != null) {
            view.playSound(sound, level);
        }
    }

    /**
     * @return false if a sound that the data files name is missing
     */
    public static boolean hasSound(String sound) {
        return view == null || view.hasSound(sound);
    }

    public static void levelChanged(int level) {
        if (view != null) {
            view.levelChanged(level);
        }
    }

    public static void caravanChanged(CaravanData caravan) {
        if (view != null) {
            view.caravanChanged(caravan);
        }
    }

    public static void caravanLeft() {
        if (view != null) {
            view.caravanLeft();
        }
    }

    public static void autosave(String text) {
        if (view != null) {
            view.autosave(text);
        }
    }
}
