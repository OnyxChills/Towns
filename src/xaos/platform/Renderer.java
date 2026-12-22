package xaos.platform;

import java.nio.ByteBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/**
 * Draws textured and plain rectangles. Everything the game shows goes through here.
 */
public final class Renderer {

    /** How the current color changes a texture */
    public enum Tint {
        /** The texture keeps its own colors */
        NONE,
        /** The color darkens the texture */
        MULTIPLY,
        /** The color lightens the texture */
        ADD
    }

    private Renderer() {
    }

    /**
     * Prepares the whole window for drawing, with (0, 0) at the top left
     *
     * @param width of the window, in screen pixels
     * @param height of the window, in screen pixels
     * @param scale screen pixels for each pixel of what is being drawn
     * @param depth the lowest z that is visible is -depth
     */
    public static void init(int width, int height, float scale, int depth) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DITHER);
        GL11.glDisable(GL11.GL_STENCIL_TEST);
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GL11.glDisable(GL11.GL_POINT_SMOOTH);
        GL11.glDisable(GL11.GL_POLYGON_SMOOTH);

        GL11.glViewport(0, 0, width, height);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glLoadIdentity();
        GL11.glOrtho(0, width / scale, height / scale, 0, -depth, 1);

        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glLoadIdentity();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    public static void clear() {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
    }

    /**
     * Starts a series of rectangles, 4 vertices each, that ends with end()
     */
    public static void begin(int texture, Tint tint) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        switch (tint) {
            case NONE:
                GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_REPLACE);
                break;
            case MULTIPLY:
                GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
                break;
            case ADD:
                GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL13.GL_COMBINE);
                GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_RGB, GL11.GL_ADD);
                break;
        }
        GL11.glBegin(GL11.GL_QUADS);
    }

    public static void end() {
        GL11.glEnd();
    }

    /**
     * Color of the next vertices. It stays until the next change.
     */
    public static void setColor(float red, float green, float blue, float opacity) {
        GL11.glColor4f(red, green, blue, opacity);
    }

    public static void vertex(float x, float y, float z, float texX, float texY) {
        GL11.glTexCoord2f(texX, texY);
        GL11.glVertex3f(x, y, z);
    }

    /**
     * Fills a rectangle with the current color, outside begin() and end()
     */
    public static void fillRect(float x0, float y0, float x1, float y1) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x0, y0);
        GL11.glVertex2f(x0, y1);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x1, y0);
        GL11.glEnd();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    /**
     * Enlarges what is drawn until popZoom()
     */
    public static void pushZoom(float zoom) {
        GL11.glPushMatrix();
        GL11.glScalef(zoom, zoom, 1);
    }

    public static void popZoom() {
        GL11.glPopMatrix();
    }

    /**
     * @param on true to hide what is behind something with a higher z
     */
    public static void setDepthTest(boolean on) {
        if (on) {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
        } else {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
        }
    }

    /**
     * Creates a texture, or replaces the one with this id
     *
     * @param pixels one byte per color, 3 or 4 per pixel
     * @param smooth true to blend the pixels when the texture is drawn smaller than it is
     */
    public static void loadTexture(int texture, int width, int height, boolean hasAlpha, ByteBuffer pixels, boolean smooth) {
        int format = getFormat(hasAlpha);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, smooth ? GL11.GL_LINEAR : GL11.GL_NEAREST);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, format, width, height, 0, format, GL11.GL_UNSIGNED_BYTE, pixels);
    }

    /**
     * Changes the pixels of an existing texture of the same size
     */
    public static void updateTexture(int texture, int width, int height, boolean hasAlpha, ByteBuffer pixels) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, width, height, getFormat(hasAlpha), GL11.GL_UNSIGNED_BYTE, pixels);
    }

    public static void deleteTexture(int texture) {
        GL11.glDeleteTextures(texture);
    }

    /**
     * @return the frame that is being drawn, 4 bytes (RGBA) per pixel, the lowest row first
     */
    public static ByteBuffer readPixels(int width, int height) {
        ByteBuffer pixels = BufferUtils.createByteBuffer(width * height * 4);
        GL11.glReadBuffer(GL11.GL_BACK);
        GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
        return pixels;
    }

    private static int getFormat(boolean hasAlpha) {
        return hasAlpha ? GL11.GL_RGBA : GL11.GL_RGB;
    }
}
