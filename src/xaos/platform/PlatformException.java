package xaos.platform;

/**
 * The system could not do what the game asked for, such as opening a window
 */
public final class PlatformException extends Exception {

    private static final long serialVersionUID = 1L;

    PlatformException(Throwable cause) {
        super(cause);
    }
}
