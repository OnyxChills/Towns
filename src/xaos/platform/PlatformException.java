package xaos.platform;

/**
 * The system could not do what the game asked for, such as changing the size of the window
 */
public final class PlatformException extends Exception {

    private static final long serialVersionUID = 1L;

    PlatformException(String message) {
        super(message);
    }

    PlatformException(Throwable cause) {
        super(cause);
    }
}
