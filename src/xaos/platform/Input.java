package xaos.platform;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Mouse and keyboard. Events come one at a time: nextMouseEvent() and
 * nextKeyEvent() go to the next one, and the getEvent methods tell about it.
 * Positions are in screen pixels from the top left of the window.
 */
public final class Input {

    private Input() {
    }

    public static int getMouseX() {
        return Mouse.getX();
    }

    public static int getMouseY() {
        return Window.getHeight() - Mouse.getY() - 1;
    }

    public static boolean isMouseButtonDown(int button) {
        return Mouse.isButtonDown(button);
    }

    public static boolean isMouseInsideWindow() {
        return Mouse.isInsideWindow();
    }

    /**
     * @return false if there are no more events
     */
    public static boolean nextMouseEvent() {
        return Mouse.next();
    }

    public static int getEventMouseX() {
        return Mouse.getEventX();
    }

    public static int getEventMouseY() {
        return Window.getHeight() - Mouse.getEventY() - 1;
    }

    /**
     * @return 0 for the left button, 1 for the right one, or -1 if the event is not about a button
     */
    public static int getEventButton() {
        return Mouse.getEventButton();
    }

    public static boolean isEventButtonPressed() {
        return Mouse.getEventButtonState();
    }

    /**
     * @return above 0 if the wheel turned up, below 0 if it turned down
     */
    public static int getEventWheel() {
        return Mouse.getEventDWheel();
    }

    /**
     * @return false if there are no more events
     */
    public static boolean nextKeyEvent() {
        return Keyboard.next();
    }

    /**
     * @return one of the constants in Keys
     */
    public static int getEventKey() {
        return Keyboard.getEventKey();
    }

    public static boolean isEventKeyPressed() {
        return Keyboard.getEventKeyState();
    }

    public static char getEventCharacter() {
        return Keyboard.getEventCharacter();
    }

    /**
     * @param key one of the constants in Keys
     */
    public static boolean isKeyDown(int key) {
        return Keyboard.isKeyDown(key);
    }

    public static boolean isShiftDown() {
        return isKeyDown(Keys.LSHIFT) || isKeyDown(Keys.RSHIFT);
    }

    public static boolean isControlDown() {
        return isKeyDown(Keys.LCONTROL) || isKeyDown(Keys.RCONTROL);
    }
}
