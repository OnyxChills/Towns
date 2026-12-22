package xaos.platform;

import java.nio.ByteBuffer;

import org.lwjgl.glfw.GLFW;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Window;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.glutils.HdpiMode;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.GdxRuntimeException;

/**
 * The window of the game. Sizes are in screen pixels.
 */
public final class Window {

    /** What the window shows */
    public interface Content {

        /**
         * The window is open, and drawing and sound can be used
         */
        void onOpen();

        /**
         * Handles the input, and draws the next frame
         */
        void onFrame();

        /**
         * Draws the current state again, while the player drags an edge of the window
         */
        void onResize();
    }

    /** Sounds that can play at the same time */
    private static final int MAX_SOUNDS = 64;

    private static int width;
    private static int height;
    private static boolean resized;
    private static Cursor cursor;

    private Window() {
    }

    /**
     * Opens the window, and stays here until the player closes it
     *
     * @param icon a square picture, 4 bytes (RGBA) per pixel
     */
    public static void open(String title, ByteBuffer icon, int width, int height, boolean fullscreen, Content content) {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle(title);
        if (fullscreen) {
            configuration.setFullscreenMode(Lwjgl3ApplicationConfiguration.getDisplayMode());
        } else {
            configuration.setWindowedMode(width, height);
        }
        configuration.setBackBufferConfig(8, 8, 8, 0, 24, 0, 0);
        configuration.setHdpiMode(HdpiMode.Pixels);
        configuration.useVsync(true);
        configuration.setAudioConfig(MAX_SOUNDS, 512, 9);

        new Lwjgl3Application(new Application(content, icon), configuration);
    }

    private static final class Application extends ApplicationAdapter {

        private final Content content;
        private final ByteBuffer icon;

        private boolean opened = false;
        private boolean inFrame = false;
        private boolean sizeChanging = false;

        Application(Content content, ByteBuffer icon) {
            this.content = content;
            this.icon = icon;
        }

        @Override
        public void create() {
            width = Gdx.graphics.getWidth();
            height = Gdx.graphics.getHeight();
            setIcon(icon);
            Input.listen();
            Renderer.open();
            inFrame = true;
            content.onOpen();
            inFrame = false;
            opened = true;
        }

        @Override
        public void resize(int newWidth, int newHeight) {
            updateSize();
            sizeChanging = opened;
        }

        @Override
        public void render() {
            // The library calls this right after resize() while the size changes, even in the middle of a frame
            boolean changing = sizeChanging;
            sizeChanging = false;
            if (inFrame) {
                return;
            }

            inFrame = true;
            Renderer.clear();
            if (changing) {
                content.onResize();
            } else {
                content.onFrame();
            }
            Renderer.flush();
            inFrame = false;
        }
    }

    private static Lwjgl3Window getWindow() {
        return ((Lwjgl3Graphics) Gdx.graphics).getWindow();
    }

    private static void setIcon(ByteBuffer icon) {
        int size = (int) Math.sqrt(icon.remaining() / 4);
        Pixmap image = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        image.getPixels().put(icon.duplicate()).flip();
        getWindow().setIcon(image);
        image.dispose();
    }

    public static int getWidth() {
        return width;
    }

    public static int getHeight() {
        return height;
    }

    /**
     * Can be used before the window is open
     */
    public static int getDesktopWidth() {
        return Lwjgl3ApplicationConfiguration.getDisplayMode().width;
    }

    /**
     * Can be used before the window is open
     */
    public static int getDesktopHeight() {
        return Lwjgl3ApplicationConfiguration.getDisplayMode().height;
    }

    /**
     * Also leaves fullscreen
     */
    public static void setSize(int width, int height) throws PlatformException {
        if (!Gdx.graphics.setWindowedMode(width, height)) {
            throw new PlatformException("The window can't be " + width + " x " + height); //$NON-NLS-1$ //$NON-NLS-2$
        }
        updateSize();
    }

    public static boolean isFullscreen() {
        return Gdx.graphics.isFullscreen();
    }

    public static void setFullscreen() throws PlatformException {
        DisplayMode desktop = Gdx.graphics.getDisplayMode();
        if (!Gdx.graphics.setFullscreenMode(desktop)) {
            throw new PlatformException("No fullscreen at " + desktop); //$NON-NLS-1$
        }
        updateSize();
    }

    private static void updateSize() {
        int newWidth = Gdx.graphics.getWidth();
        int newHeight = Gdx.graphics.getHeight();
        // A minimized window has no size
        if (newWidth > 0 && newHeight > 0 && (newWidth != width || newHeight != height)) {
            width = newWidth;
            height = newHeight;
            resized = true;
        }
    }

    /**
     * @return true if the size changed since the last call
     */
    public static boolean wasResized() {
        boolean result = resized;
        resized = false;
        return result;
    }

    /**
     * @return true if the mouse is over the window
     */
    static boolean isHovered() {
        return GLFW.glfwGetWindowAttrib(getWindow().getWindowHandle(), GLFW.GLFW_HOVERED) == GLFW.GLFW_TRUE;
    }

    /**
     * Shows no more than this many frames per second
     */
    public static void setMaxFps(int fps) {
        Gdx.graphics.setForegroundFPS(fps);
    }

    /**
     * Shows what was drawn before the frame ends, for example before something that takes long
     */
    public static void showNow() {
        Renderer.flush();
        GLFW.glfwSwapBuffers(getWindow().getWindowHandle());
        // Tells the system that the game still works
        GLFW.glfwPollEvents();
        Renderer.clear();
    }

    /**
     * Changes the mouse cursor, which points with its top left corner
     *
     * @param pixels ARGB, row by row from the top
     */
    public static void setCursor(int width, int height, int[] pixels) throws PlatformException {
        // The library wants powers of two
        Pixmap image = new Pixmap(MathUtils.nextPowerOfTwo(width), MathUtils.nextPowerOfTwo(height), Pixmap.Format.RGBA8888);
        image.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = pixels[y * width + x];
                image.drawPixel(x, y, (argb << 8) | (argb >>> 24));
            }
        }

        try {
            Cursor previous = cursor;
            cursor = Gdx.graphics.newCursor(image, 0, 0);
            Gdx.graphics.setCursor(cursor);
            if (previous != null) {
                previous.dispose();
            }
        } catch (GdxRuntimeException e) {
            throw new PlatformException(e);
        } finally {
            image.dispose();
        }
    }
}
