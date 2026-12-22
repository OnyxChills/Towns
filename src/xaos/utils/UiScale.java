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
     * @return 0 for AUTO, 1 for the smallest size, and so on
     */
    public static int getStep() {
        return setting == AUTO ? 0 : (setting - MIN) / STEP + 1;
    }

    public static void setStep(int step) {
        setSetting(getPercent(step));
    }

    /**
     * @return the step of the largest size that fits in the window
     */
    public static int getLargestStep() {
        return (getLargest(Display.getWidth(), Display.getHeight()) - MIN) / STEP + 1;
    }

    private static int getPercent(int step) {
        return step == 0 ? AUTO : MIN + (step - 1) * STEP;
    }

    /**
     * Applies the setting to the current window
     *
     * @return true if the scale changed
     */
    public static boolean update() {
        float newScale = getShownPercent(setting) / 100f;
        boolean changed = newScale != scale;
        scale = newScale;
        return changed;
    }

    /**
     * @param percent AUTO, or a percentage
     * @return the percentage that this setting gives in the current window
     */
    private static int getShownPercent(int percent) {
        int wanted = percent == AUTO ? Display.getDesktopDisplayMode().getHeight() * 100 / BASE_HEIGHT / STEP * STEP : percent;
        return Math.max(MIN, Math.min(wanted, getLargest(Display.getWidth(), Display.getHeight())));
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
     * @return the size as shown in the options menu
     */
    public static String getText(int step) {
        return step == 0 ? Messages.getString("UiScale.0") + " (" + getShownPercent(AUTO) + "%)" : getPercent(step) + "%"; //$NON-NLS-1$
    }
}
