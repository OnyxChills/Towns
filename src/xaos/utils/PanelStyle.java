package xaos.utils;

import java.awt.Color;

/**
 * Look of the menus and tooltips. They are drawn without any art file.
 */
public final class PanelStyle {

    /** Empty space around the text of a tooltip */
    public static final int TOOLTIP_PADDING_X = 7;
    public static final int TOOLTIP_PADDING_Y = 5;

    public static final ColorGL COLOR_BORDER = new ColorGL(0.55f, 0.45f, 0.30f);
    public static final ColorGL COLOR_HOVER = new ColorGL(0.85f, 0.66f, 0.36f);
    public static final ColorGL COLOR_TITLE = new ColorGL(0.93f, 0.78f, 0.50f);
    public static final ColorGL COLOR_TEXT = new ColorGL(0.94f, 0.91f, 0.85f);
    public static final ColorGL COLOR_INFO = new ColorGL(0.68f, 0.64f, 0.58f);

    private static final ColorGL COLOR_BACKGROUND = new ColorGL(0.11f, 0.10f, 0.09f);
    private static final ColorGL COLOR_DISABLED = new ColorGL(0.50f, 0.47f, 0.43f);
    private static final ColorGL COLOR_GOOD = new ColorGL(0.60f, 0.82f, 0.45f);
    private static final ColorGL COLOR_WARNING = new ColorGL(0.95f, 0.62f, 0.32f);
    private static final ColorGL COLOR_BAD = new ColorGL(0.94f, 0.42f, 0.36f);

    private static final ColorGL GREEN_DARKER = new ColorGL(Color.GREEN.darker());
    private static final ColorGL YELLOW_DARKER = new ColorGL(Color.YELLOW.darker());
    private static final ColorGL COLOR_GOOD_DARKER = new ColorGL(0.52f, 0.72f, 0.40f);
    private static final ColorGL COLOR_TITLE_DARKER = new ColorGL(0.78f, 0.67f, 0.44f);

    private static final int SHADOW = 3;

    private PanelStyle() {
    }

    /**
     * Draws the shadow, border and background of a panel, with the corners cut
     */
    public static void renderPanel(int x, int y, int width, int height) {
        int x1 = x + width;
        int y1 = y + height;
        UtilsGL.fillRect(x + SHADOW, y1, x1 + SHADOW, y1 + SHADOW, ColorGL.BLACK, 0.35f);
        UtilsGL.fillRect(x1, y + SHADOW, x1 + SHADOW, y1, ColorGL.BLACK, 0.35f);

        UtilsGL.fillRect(x + 1, y + 1, x1 - 1, y1 - 1, COLOR_BACKGROUND, 0.95f);
        UtilsGL.fillRect(x + 2, y, x1 - 2, y + 1, COLOR_BORDER, 1);
        UtilsGL.fillRect(x + 2, y1 - 1, x1 - 2, y1, COLOR_BORDER, 1);
        UtilsGL.fillRect(x, y + 2, x + 1, y1 - 2, COLOR_BORDER, 1);
        UtilsGL.fillRect(x1 - 1, y + 2, x1, y1 - 2, COLOR_BORDER, 1);
        // Corners
        UtilsGL.fillRect(x + 1, y + 1, x + 2, y + 2, COLOR_BORDER, 1);
        UtilsGL.fillRect(x1 - 2, y + 1, x1 - 1, y + 2, COLOR_BORDER, 1);
        UtilsGL.fillRect(x + 1, y1 - 2, x + 2, y1 - 1, COLOR_BORDER, 1);
        UtilsGL.fillRect(x1 - 2, y1 - 2, x1 - 1, y1 - 1, COLOR_BORDER, 1);
    }

    /**
     * Draws the panel of a tooltip
     *
     * @param x X of the text
     * @param y Y of the text
     * @param width Width of the text
     * @param height Height of the text
     */
    public static void renderTooltipPanel(int x, int y, int width, int height) {
        renderPanel(x - TOOLTIP_PADDING_X, y - TOOLTIP_PADDING_Y, width + 2 * TOOLTIP_PADDING_X, height + 2 * TOOLTIP_PADDING_Y);
    }

    /**
     * @return the closest position to start a tooltip text that keeps its panel inside the window
     */
    public static int keepInside(int position, int size, int padding, int windowSize) {
        return Math.max(padding, Math.min(position, windowSize - size - padding));
    }

    /**
     * @return a softer version of the plain colors of the game. Other colors don't change
     */
    public static ColorGL soften(ColorGL color) {
        if (color == null || isSameColor(color, ColorGL.WHITE) || (color.r == 1 && color.g == 1 && color.b == 1)) {
            return COLOR_TEXT;
        }
        if (isSameColor(color, ColorGL.YELLOW)) {
            return COLOR_TITLE;
        }
        if (isSameColor(color, ColorGL.LIGHT_GRAY)) {
            return COLOR_INFO;
        }
        if (isSameColor(color, ColorGL.GRAY)) {
            return COLOR_DISABLED;
        }
        if (isSameColor(color, ColorGL.GREEN)) {
            return COLOR_GOOD;
        }
        if (isSameColor(color, ColorGL.ORANGE)) {
            return COLOR_WARNING;
        }
        if (isSameColor(color, ColorGL.RED)) {
            return COLOR_BAD;
        }
        if (isSameColor(color, GREEN_DARKER)) {
            return COLOR_GOOD_DARKER;
        }
        if (isSameColor(color, YELLOW_DARKER)) {
            return COLOR_TITLE_DARKER;
        }
        return color;
    }

    private static boolean isSameColor(ColorGL color, ColorGL other) {
        return color.r == other.r && color.g == other.g && color.b == other.b;
    }
}
