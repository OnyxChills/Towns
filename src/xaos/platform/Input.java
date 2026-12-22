package xaos.platform;

import java.util.ArrayDeque;
import java.util.Queue;

import org.lwjgl.glfw.GLFW;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;

/**
 * Mouse and keyboard. Events come one at a time: nextMouseEvent() and
 * nextKeyEvent() go to the next one, and the getEvent methods tell about it.
 * Positions are in screen pixels from the top left of the window.
 */
public final class Input {

    /** One step of a mouse wheel */
    private static final int WHEEL_STEP = 120;

    private static final int NO_BUTTON = -1;

    private static final class MouseEvent {

        final int x;
        final int y;
        final int button;
        final boolean pressed;
        final int wheel;

        MouseEvent(int x, int y, int button, boolean pressed, int wheel) {
            this.x = x;
            this.y = y;
            this.button = button;
            this.pressed = pressed;
            this.wheel = wheel;
        }
    }

    private static final class KeyEvent {

        final int key;
        final boolean pressed;
        char character;

        KeyEvent(int key, boolean pressed) {
            this.key = key;
            this.pressed = pressed;
        }
    }

    private static final Queue<MouseEvent> mouseEvents = new ArrayDeque<MouseEvent>();
    private static final ArrayDeque<KeyEvent> keyEvents = new ArrayDeque<KeyEvent>();
    private static final boolean[] keysDown = new boolean[256];

    private static MouseEvent mouseEvent = new MouseEvent(0, 0, NO_BUTTON, false, 0);
    private static KeyEvent keyEvent = new KeyEvent(Keys.NONE, false);

    private Input() {
    }

    /**
     * Collects the events of the window from now on
     */
    static void listen() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean mouseMoved(int x, int y) {
                return mouseEvents.add(new MouseEvent(x, y, NO_BUTTON, false, 0));
            }

            @Override
            public boolean touchDragged(int x, int y, int pointer) {
                return mouseMoved(x, y);
            }

            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                return mouseEvents.add(new MouseEvent(x, y, button, true, 0));
            }

            @Override
            public boolean touchUp(int x, int y, int pointer, int button) {
                return mouseEvents.add(new MouseEvent(x, y, button, false, 0));
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                // libGDX counts down as positive
                return mouseEvents.add(new MouseEvent(getMouseX(), getMouseY(), NO_BUTTON, false, Math.round(-amountY * WHEEL_STEP)));
            }

            @Override
            public boolean keyDown(int key) {
                return addKeyEvent(key, true);
            }

            @Override
            public boolean keyUp(int key) {
                return addKeyEvent(key, false);
            }

            @Override
            public boolean keyTyped(char character) {
                // Follows the keyDown of the same key
                KeyEvent last = keyEvents.peekLast();
                if (last != null && last.pressed && last.character == 0) {
                    last.character = character;
                }
                return true;
            }
        });
    }

    private static boolean addKeyEvent(int libraryKey, boolean pressed) {
        int key = getKeyOfLayout(libraryKey);
        if (key != Keys.NONE) {
            keyEvents.add(new KeyEvent(key, pressed));
        }
        return true;
    }

    /**
     * The library tells where a key is on an American keyboard. This finds what
     * the key has on it on the keyboard in use, such as another letter.
     */
    private static int getKeyOfLayout(int libraryKey) {
        int key = Keys.fromLibrary(libraryKey);
        int position = getPosition(libraryKey);
        if (position != GLFW.GLFW_KEY_UNKNOWN) {
            String name = GLFW.glfwGetKeyName(position, 0);
            int named = name != null ? Keys.fromSymbol(name) : Keys.NONE;
            if (named != Keys.NONE) {
                return named;
            }
        }
        return key;
    }

    /**
     * @return the position of a key that can hold a letter, or GLFW_KEY_UNKNOWN
     */
    private static int getPosition(int libraryKey) {
        if (libraryKey >= com.badlogic.gdx.Input.Keys.A && libraryKey <= com.badlogic.gdx.Input.Keys.Z) {
            return GLFW.GLFW_KEY_A + libraryKey - com.badlogic.gdx.Input.Keys.A;
        }
        switch (libraryKey) {
            case com.badlogic.gdx.Input.Keys.SEMICOLON:
                return GLFW.GLFW_KEY_SEMICOLON;
            case com.badlogic.gdx.Input.Keys.APOSTROPHE:
                return GLFW.GLFW_KEY_APOSTROPHE;
            case com.badlogic.gdx.Input.Keys.COMMA:
                return GLFW.GLFW_KEY_COMMA;
            case com.badlogic.gdx.Input.Keys.PERIOD:
                return GLFW.GLFW_KEY_PERIOD;
            case com.badlogic.gdx.Input.Keys.SLASH:
                return GLFW.GLFW_KEY_SLASH;
            default:
                return GLFW.GLFW_KEY_UNKNOWN;
        }
    }

    public static int getMouseX() {
        return Gdx.input.getX();
    }

    public static int getMouseY() {
        return Gdx.input.getY();
    }

    /**
     * @param button 0 for the left button, 1 for the right one
     */
    public static boolean isMouseButtonDown(int button) {
        return Gdx.input.isButtonPressed(button);
    }

    public static boolean isMouseInsideWindow() {
        return Window.isHovered();
    }

    /**
     * @return false if there are no more events
     */
    public static boolean nextMouseEvent() {
        MouseEvent next = mouseEvents.poll();
        if (next == null) {
            return false;
        }
        mouseEvent = next;
        return true;
    }

    public static int getEventMouseX() {
        return mouseEvent.x;
    }

    public static int getEventMouseY() {
        return mouseEvent.y;
    }

    /**
     * @return 0 for the left button, 1 for the right one, or -1 if the event is not about a button
     */
    public static int getEventButton() {
        return mouseEvent.button;
    }

    public static boolean isEventButtonPressed() {
        return mouseEvent.pressed;
    }

    /**
     * @return above 0 if the wheel turned up, below 0 if it turned down
     */
    public static int getEventWheel() {
        return mouseEvent.wheel;
    }

    /**
     * @return false if there are no more events
     */
    public static boolean nextKeyEvent() {
        KeyEvent next = keyEvents.poll();
        if (next == null) {
            return false;
        }
        keyEvent = next;
        keysDown[next.key] = next.pressed;
        return true;
    }

    /**
     * @return one of the constants in Keys
     */
    public static int getEventKey() {
        return keyEvent.key;
    }

    public static boolean isEventKeyPressed() {
        return keyEvent.pressed;
    }

    public static char getEventCharacter() {
        return keyEvent.character;
    }

    /**
     * Tells what was down at the time of the current key event, so that Shift
     * counts for a letter even if both are up again by now
     *
     * @param key one of the constants in Keys
     */
    public static boolean isKeyDown(int key) {
        return key >= 0 && key < keysDown.length && keysDown[key];
    }

    public static boolean isShiftDown() {
        return isKeyDown(Keys.LSHIFT) || isKeyDown(Keys.RSHIFT);
    }

    public static boolean isControlDown() {
        return isKeyDown(Keys.LCONTROL) || isKeyDown(Keys.RCONTROL);
    }
}
