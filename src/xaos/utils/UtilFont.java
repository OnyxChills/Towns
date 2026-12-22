package xaos.utils;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.io.File;

import org.lwjgl.opengl.GL11;

import xaos.Towns;
import xaos.main.Game;
import xaos.property.PropertyFile;

/**
 * Draws the font into a texture at the exact size it has on screen, so text is
 * sharp at any interface scale.
 */
public final class UtilFont {

    /** Line height in game pixels. It doesn't depend on the interface scale */
    public static final int MAX_HEIGHT;
    /** Room to leave for the widest character */
    public static final int MAX_WIDTH = 16;

    private static final float FONT_SIZE = 13;
    private static final int LAST_CHAR = 0x20AC;
    /** Empty pixels around each character image */
    private static final int MARGIN = 2;

    private static final Font font = loadFont();
    private static final CharDef[] chars = new CharDef[LAST_CHAR + 1];
    private static TextureData texture;

    static {
        FontMetrics metrics = createGraphics(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB), font).getFontMetrics();
        MAX_HEIGHT = metrics.getAscent() + metrics.getDescent();

        FontRenderContext context = new FontRenderContext(null, true, true);
        for (int c = ' '; c <= LAST_CHAR; c++) {
            if (isSupported(c)) {
                chars[c] = new CharDef();
                chars[c].xAdvance = (float) font.getStringBounds(String.valueOf((char) c), context).getWidth();
            }
        }
    }

    private UtilFont() {
    }

    private static Font loadFont() {
        String sFontFile = Towns.getPropertiesString(PropertyFile.PROPERTY_FILE_GRAPHICS, "FONT_FILE"); //$NON-NLS-1$
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(sFontFile)).deriveFont(FONT_SIZE);
        } catch (Exception e) {
            Log.log(Log.LEVEL_ERROR, Messages.getString("UtilFont.0") + " " + sFontFile + ": " + e, "UtilFont"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
            return new Font(Font.SANS_SERIF, Font.PLAIN, 1).deriveFont(FONT_SIZE);
        }
    }

    /**
     * Latin letters, plus the usual punctuation and the euro sign
     */
    private static boolean isSupported(int c) {
        return (c >= ' ' && c <= '~') || (c >= 0xA0 && c <= 0x17F) || (c >= 0x2010 && c <= 0x2026) || c == LAST_CHAR;
    }

    private static Graphics2D createGraphics(BufferedImage image, Font graphicsFont) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setFont(graphicsFont);
        g.setColor(Color.WHITE);
        return g;
    }

    /**
     * Creates the font texture for the current interface scale
     */
    public static void createTexture() {
        if (texture != null) {
            UtilsGL.deleteTexture(texture);
        }

        Font scaledFont = font.deriveFont(FONT_SIZE * UiScale.get());
        int size = 256;
        BufferedImage image = drawChars(scaledFont, size);
        while (image == null) {
            size *= 2;
            image = drawChars(scaledFont, size);
        }

        texture = UtilsGL.loadTexture(UtilsGL.toImage(image), GL11.GL_MODULATE);
        Game.TEXTURE_FONT_ID = texture.getTextureID();
    }

    /**
     * @return null if the characters don't fit in an image of that size
     */
    private static BufferedImage drawChars(Font scaledFont, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createGraphics(image, scaledFont);
        FontMetrics metrics = g.getFontMetrics();
        float scale = UiScale.get();
        int height = metrics.getMaxAscent() + metrics.getMaxDescent() + MARGIN * 2;
        // The baseline is on a whole screen pixel, which keeps the letters crisp
        int baseline = Math.round(font.getLineMetrics("A", g.getFontRenderContext()).getAscent() * scale); //$NON-NLS-1$
        int x = 0, y = 0;

        try {
            for (int c = 0; c < chars.length; c++) {
                CharDef cd = chars[c];
                if (cd == null) {
                    continue;
                }

                GlyphVector glyph = scaledFont.createGlyphVector(g.getFontRenderContext(), new char[] {(char) c});
                Rectangle bounds = glyph.getPixelBounds(null, 0, 0);
                int width = bounds.width + MARGIN * 2;
                if (x + width > size) {
                    x = 0;
                    y += height;
                }
                if (width > size || y + height > size) {
                    return null;
                }

                g.drawGlyphVector(glyph, x + MARGIN - bounds.x, y + MARGIN + metrics.getMaxAscent());

                cd.xOffset = (bounds.x - MARGIN) / scale;
                cd.yOffset = (baseline - metrics.getMaxAscent() - MARGIN) / scale;
                cd.width = width / scale;
                cd.height = height / scale;
                cd.texX0 = (float) x / size;
                cd.texY0 = (float) y / size;
                cd.texX1 = (float) (x + width) / size;
                cd.texY1 = (float) (y + height) / size;
                x += width;
            }
        } finally {
            g.dispose();
        }
        return image;
    }

    /**
     * @return null if the font doesn't have the character
     */
    public static CharDef getCharDef(int charID) {
        return charID < chars.length ? chars[charID] : null;
    }

    public static int getWidth(String text) {
        float width = 0;
        for (int i = 0, n = text.length(); i < n; i++) {
            CharDef charDef = getCharDef(text.charAt(i));
            if (charDef != null) {
                width += charDef.xAdvance;
            }
        }

        return (int) Math.ceil(width);
    }

    /**
     * Returns the number of chars where the string has to be splitted It takes
     * account words
     *
     * @param sText Text
     * @param iWidth Max width
     * @return the number of chars where the string has to be splitted
     */
    public static int getMaxCharsByWidth(String sText, int iWidth) {
        if (sText.length() < 5 || getWidth(sText) <= iWidth) {
            return sText.length();
        }

        // No cabe, partimos por palabras
        int iIndexPrevious = 0;
        int iIndex = sText.indexOf(' ');
        while (iIndex != -1) {
            if (getWidth(sText.substring(0, iIndex)) <= iWidth) {
                iIndexPrevious = iIndex;
                if ((iIndexPrevious + 1) >= sText.length()) {
                    break;
                }
                iIndex = sText.substring(iIndexPrevious + 1).indexOf(' ');
                if (iIndex == -1) {
                    return iIndexPrevious;
                }
                iIndex += iIndexPrevious + 1;
            } else {
                if (iIndexPrevious > 0) {
                    return iIndexPrevious;
                } else {
                    break;
                }
            }
        }

        // Si llega aquí es que el primer espacio ya no cabe, partimos a saco
        iIndex = sText.indexOf(' ');
        if (iIndex == -1) {
            iIndex = sText.length() - 1;
        }

        for (int i = iIndex; i >= 1; i--) {
            if (getWidth(sText.substring(0, i)) <= iWidth) {
                return i;
            }
        }

        return -1;
    }
}
