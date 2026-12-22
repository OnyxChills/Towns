package xaos.utils;

import org.lwjgl.opengl.Display;

import xaos.main.Game;

/**
 * Size of the interface and the map. The game lays everything out in its own
 * pixels, and each of those covers this many screen pixels.
 */
public final class UiScale {

    /** The size follows the height of the desktop */
    public static final int AUTO = 0;

    private static final int STEP = 50;
    private static final int MIN = 100;
    private static final int MAX = 400;
    /** Desktop height that looks right at 100% */
    private static final int BASE_HEIGHT = 1080;

    private static int setting = AUTO;
    private static float scale = 1;

    private UiScale() {
    }

    /**
     * @param percent AUTO, or a percentage
     */
    public static void setSetting(int percent) {
        setting = percent == AUTO ? AUTO : Math.max(MIN, Math.min(MAX, percent));
    }

    public static int getSetting() {
        return setting;
    }

    /**
     * Goes to the next size that fits in the window, and then back to AUTO
     */
    public static void nextSetting() {
        int next = setting == AUTO ? MIN : (setting / STEP + 1) * STEP;
        setting = next > getLargest(Display.getWidth(), Display.getHeight()) ? AUTO : next;
    }

    /**
     * Applies the setting to the current window
     *
     * @return true if the scale changed
     */
    public static boolean update() {
        int wanted = setting;
        if (wanted == AUTO) {
            wanted = Display.getDesktopDisplayMode().getHeight() * 100 / BASE_HEIGHT / STEP * STEP;
        }
        int percent = Math.max(MIN, Math.min(wanted, getLargest(Display.getWidth(), Display.getHeight())));

        float newScale = percent / 100f;
        boolean changed = newScale != scale;
        scale = newScale;
        return changed;
    }

    /**
     * The panels need a minimum size, so a small window limits the scale
     */
    private static int getLargest(int width, int height) {
        int fits = Math.min(width * 100 / Game.MIN_DISPLAY_WIDTH, height * 100 / Game.MIN_DISPLAY_HEIGHT);
        return Math.max(MIN, Math.min(MAX, fits / STEP * STEP));
    }

    public static float get() {
        return scale;
    }

    /**
     * @return the setting as shown in the options menu
     */
    public static String getText() {
        int percent = Math.round(scale * 100);
        return setting == AUTO ? Messages.getString("UiScale.0") + " (" + percent + "%)" : percent + "%"; //$NON-NLS-1$
    }
}
