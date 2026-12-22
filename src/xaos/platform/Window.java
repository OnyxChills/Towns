package xaos.platform;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

/**
 * The window of the game. Sizes are in screen pixels.
 */
public final class Window {

    private Window() {
    }

    /**
     * @param icon a square picture, 4 bytes (RGBA) per pixel
     */
    public static void open(String title, ByteBuffer icon, int width, int height, boolean fullscreen) throws PlatformException {
        try {
            Display.setDisplayMode(fullscreen ? getFullscreenMode() : new DisplayMode(width, height));
            Display.setResizable(true);
            Display.setFullscreen(fullscreen);
            Display.setVSyncEnabled(true);
            Display.setTitle(title);
            Display.setIcon(new ByteBuffer[] {icon});
            Display.create();
        } catch (LWJGLException e) {
            throw new PlatformException(e);
        }
    }

    public static void close() {
        Display.destroy();
    }

    public static int getWidth() {
        return Display.getWidth();
    }

    public static int getHeight() {
        return Display.getHeight();
    }

    public static int getDesktopWidth() {
        return Display.getDesktopDisplayMode().getWidth();
    }

    public static int getDesktopHeight() {
        return Display.getDesktopDisplayMode().getHeight();
    }

    /**
     * Also leaves fullscreen
     */
    public static void setSize(int width, int height) throws PlatformException {
        try {
            Display.setDisplayMode(new DisplayMode(width, height));
        } catch (LWJGLException e) {
            throw new PlatformException(e);
        }
    }

    public static boolean isFullscreen() {
        return Display.isFullscreen();
    }

    public static void setFullscreen() throws PlatformException {
        try {
            Display.setDisplayModeAndFullscreen(getFullscreenMode());
        } catch (LWJGLException e) {
            throw new PlatformException(e);
        }
    }

    /**
     * @return true if the size changed since the last frame
     */
    public static boolean wasResized() {
        return Display.wasResized();
    }

    public static boolean isCloseRequested() {
        return Display.isCloseRequested();
    }

    /**
     * Shows what was drawn, and waits so that there are no more than this many frames per second
     */
    public static void showFrame(int fps) {
        Display.update();
        Display.sync(fps);
    }

    /**
     * @return width and height of the largest mouse cursor that the system can show
     */
    public static int getMaxCursorSize() {
        return Cursor.getMaxCursorSize();
    }

    /**
     * Changes the mouse cursor, which points with its top left corner
     *
     * @param pixels ARGB, row by row from the top
     */
    public static void setCursor(int width, int height, int[] pixels) throws PlatformException {
        // The library wants the lowest row first
        IntBuffer buffer = BufferUtils.createIntBuffer(width * height);
        for (int y = height - 1; y >= 0; y--) {
            buffer.put(pixels, y * width, width);
        }
        buffer.rewind();

        try {
            Cursor previous = Mouse.setNativeCursor(new Cursor(width, height, 0, height - 1, 1, buffer, null));
            if (previous != null) {
                previous.destroy();
            }
        } catch (LWJGLException e) {
            throw new PlatformException(e);
        }
    }

    /**
     * @return the mode with the size of the desktop, if possible with its colors and frequency too
     */
    private static DisplayMode getFullscreenMode() throws LWJGLException {
        DisplayMode desktop = Display.getDesktopDisplayMode();
        DisplayMode best = null;
        for (DisplayMode mode : Display.getAvailableDisplayModes()) {
            if (mode.getWidth() != desktop.getWidth() || mode.getHeight() != desktop.getHeight()) {
                continue;
            }
            if (mode.getBitsPerPixel() == desktop.getBitsPerPixel() && mode.getFrequency() == desktop.getFrequency()) {
                return mode;
            }
            if (best == null || (mode.getFrequency() >= best.getFrequency() && mode.getBitsPerPixel() > best.getBitsPerPixel())) {
                best = mode;
            }
        }
        return best != null ? best : desktop;
    }
}
