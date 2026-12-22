package xaos.platform;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.badlogic.gdx.Input;

/**
 * Numbers and names of the keys. The options file holds the names, so they must stay the same.
 */
public final class Keys {

    public static final int NONE = 0;
    public static final int ESCAPE = 1;
    public static final int NUM_1 = 2;
    public static final int NUM_2 = 3;
    public static final int NUM_3 = 4;
    public static final int NUM_4 = 5;
    public static final int NUM_5 = 6;
    public static final int NUM_6 = 7;
    public static final int NUM_7 = 8;
    public static final int NUM_8 = 9;
    public static final int NUM_9 = 10;
    public static final int NUM_0 = 11;
    public static final int BACK = 14;
    public static final int Q = 16;
    public static final int W = 17;
    public static final int E = 18;
    public static final int R = 19;
    public static final int T = 20;
    public static final int Y = 21;
    public static final int U = 22;
    public static final int I = 23;
    public static final int O = 24;
    public static final int P = 25;
    public static final int RETURN = 28;
    public static final int LCONTROL = 29;
    public static final int A = 30;
    public static final int S = 31;
    public static final int D = 32;
    public static final int F = 33;
    public static final int G = 34;
    public static final int H = 35;
    public static final int J = 36;
    public static final int K = 37;
    public static final int L = 38;
    public static final int LSHIFT = 42;
    public static final int Z = 44;
    public static final int X = 45;
    public static final int C = 46;
    public static final int V = 47;
    public static final int B = 48;
    public static final int N = 49;
    public static final int M = 50;
    public static final int PERIOD = 52;
    public static final int SLASH = 53;
    public static final int RSHIFT = 54;
    public static final int SPACE = 57;
    public static final int F5 = 63;
    public static final int F6 = 64;
    public static final int RCONTROL = 157;
    public static final int DIVIDE = 181;
    public static final int UP = 200;
    public static final int PRIOR = 201;
    public static final int LEFT = 203;
    public static final int RIGHT = 205;
    public static final int DOWN = 208;
    public static final int NEXT = 209;
    public static final int DELETE = 211;

    private static final int COUNT = 256;

    private static final String[] names = new String[COUNT];
    private static final Map<String, Integer> keys = new HashMap<String, Integer>();

    /** Our keys by the number that libGDX has for them */
    private static final int[] libraryKeys = new int[Input.Keys.MAX_KEYCODE + 1];

    static {
        add(NONE, "NONE"); //$NON-NLS-1$
        add(1, "ESCAPE", Input.Keys.ESCAPE); //$NON-NLS-1$
        add(2, "1", Input.Keys.NUM_1); //$NON-NLS-1$
        add(3, "2", Input.Keys.NUM_2); //$NON-NLS-1$
        add(4, "3", Input.Keys.NUM_3); //$NON-NLS-1$
        add(5, "4", Input.Keys.NUM_4); //$NON-NLS-1$
        add(6, "5", Input.Keys.NUM_5); //$NON-NLS-1$
        add(7, "6", Input.Keys.NUM_6); //$NON-NLS-1$
        add(8, "7", Input.Keys.NUM_7); //$NON-NLS-1$
        add(9, "8", Input.Keys.NUM_8); //$NON-NLS-1$
        add(10, "9", Input.Keys.NUM_9); //$NON-NLS-1$
        add(11, "0", Input.Keys.NUM_0); //$NON-NLS-1$
        add(12, "MINUS", Input.Keys.MINUS); //$NON-NLS-1$
        add(13, "EQUALS", Input.Keys.EQUALS); //$NON-NLS-1$
        add(14, "BACK", Input.Keys.BACKSPACE); //$NON-NLS-1$
        add(15, "TAB", Input.Keys.TAB); //$NON-NLS-1$
        add(16, "Q", Input.Keys.Q); //$NON-NLS-1$
        add(17, "W", Input.Keys.W); //$NON-NLS-1$
        add(18, "E", Input.Keys.E); //$NON-NLS-1$
        add(19, "R", Input.Keys.R); //$NON-NLS-1$
        add(20, "T", Input.Keys.T); //$NON-NLS-1$
        add(21, "Y", Input.Keys.Y); //$NON-NLS-1$
        add(22, "U", Input.Keys.U); //$NON-NLS-1$
        add(23, "I", Input.Keys.I); //$NON-NLS-1$
        add(24, "O", Input.Keys.O); //$NON-NLS-1$
        add(25, "P", Input.Keys.P); //$NON-NLS-1$
        add(26, "LBRACKET", Input.Keys.LEFT_BRACKET); //$NON-NLS-1$
        add(27, "RBRACKET", Input.Keys.RIGHT_BRACKET); //$NON-NLS-1$
        add(28, "RETURN", Input.Keys.ENTER); //$NON-NLS-1$
        add(29, "LCONTROL", Input.Keys.CONTROL_LEFT); //$NON-NLS-1$
        add(30, "A", Input.Keys.A); //$NON-NLS-1$
        add(31, "S", Input.Keys.S); //$NON-NLS-1$
        add(32, "D", Input.Keys.D); //$NON-NLS-1$
        add(33, "F", Input.Keys.F); //$NON-NLS-1$
        add(34, "G", Input.Keys.G); //$NON-NLS-1$
        add(35, "H", Input.Keys.H); //$NON-NLS-1$
        add(36, "J", Input.Keys.J); //$NON-NLS-1$
        add(37, "K", Input.Keys.K); //$NON-NLS-1$
        add(38, "L", Input.Keys.L); //$NON-NLS-1$
        add(39, "SEMICOLON", Input.Keys.SEMICOLON); //$NON-NLS-1$
        add(40, "APOSTROPHE", Input.Keys.APOSTROPHE); //$NON-NLS-1$
        add(41, "GRAVE", Input.Keys.GRAVE); //$NON-NLS-1$
        add(42, "LSHIFT", Input.Keys.SHIFT_LEFT); //$NON-NLS-1$
        add(43, "BACKSLASH", Input.Keys.BACKSLASH); //$NON-NLS-1$
        add(44, "Z", Input.Keys.Z); //$NON-NLS-1$
        add(45, "X", Input.Keys.X); //$NON-NLS-1$
        add(46, "C", Input.Keys.C); //$NON-NLS-1$
        add(47, "V", Input.Keys.V); //$NON-NLS-1$
        add(48, "B", Input.Keys.B); //$NON-NLS-1$
        add(49, "N", Input.Keys.N); //$NON-NLS-1$
        add(50, "M", Input.Keys.M); //$NON-NLS-1$
        add(51, "COMMA", Input.Keys.COMMA); //$NON-NLS-1$
        add(52, "PERIOD", Input.Keys.PERIOD); //$NON-NLS-1$
        add(53, "SLASH", Input.Keys.SLASH); //$NON-NLS-1$
        add(54, "RSHIFT", Input.Keys.SHIFT_RIGHT); //$NON-NLS-1$
        add(55, "MULTIPLY", Input.Keys.NUMPAD_MULTIPLY); //$NON-NLS-1$
        add(56, "LMENU", Input.Keys.ALT_LEFT); //$NON-NLS-1$
        add(57, "SPACE", Input.Keys.SPACE); //$NON-NLS-1$
        add(58, "CAPITAL", Input.Keys.CAPS_LOCK); //$NON-NLS-1$
        add(59, "F1", Input.Keys.F1); //$NON-NLS-1$
        add(60, "F2", Input.Keys.F2); //$NON-NLS-1$
        add(61, "F3", Input.Keys.F3); //$NON-NLS-1$
        add(62, "F4", Input.Keys.F4); //$NON-NLS-1$
        add(63, "F5", Input.Keys.F5); //$NON-NLS-1$
        add(64, "F6", Input.Keys.F6); //$NON-NLS-1$
        add(65, "F7", Input.Keys.F7); //$NON-NLS-1$
        add(66, "F8", Input.Keys.F8); //$NON-NLS-1$
        add(67, "F9", Input.Keys.F9); //$NON-NLS-1$
        add(68, "F10", Input.Keys.F10); //$NON-NLS-1$
        add(69, "NUMLOCK", Input.Keys.NUM_LOCK); //$NON-NLS-1$
        add(70, "SCROLL", Input.Keys.SCROLL_LOCK); //$NON-NLS-1$
        add(71, "NUMPAD7", Input.Keys.NUMPAD_7); //$NON-NLS-1$
        add(72, "NUMPAD8", Input.Keys.NUMPAD_8); //$NON-NLS-1$
        add(73, "NUMPAD9", Input.Keys.NUMPAD_9); //$NON-NLS-1$
        add(74, "SUBTRACT", Input.Keys.NUMPAD_SUBTRACT); //$NON-NLS-1$
        add(75, "NUMPAD4", Input.Keys.NUMPAD_4); //$NON-NLS-1$
        add(76, "NUMPAD5", Input.Keys.NUMPAD_5); //$NON-NLS-1$
        add(77, "NUMPAD6", Input.Keys.NUMPAD_6); //$NON-NLS-1$
        add(78, "ADD", Input.Keys.NUMPAD_ADD); //$NON-NLS-1$
        add(79, "NUMPAD1", Input.Keys.NUMPAD_1); //$NON-NLS-1$
        add(80, "NUMPAD2", Input.Keys.NUMPAD_2); //$NON-NLS-1$
        add(81, "NUMPAD3", Input.Keys.NUMPAD_3); //$NON-NLS-1$
        add(82, "NUMPAD0", Input.Keys.NUMPAD_0); //$NON-NLS-1$
        add(83, "DECIMAL", Input.Keys.NUMPAD_DOT); //$NON-NLS-1$
        add(87, "F11", Input.Keys.F11); //$NON-NLS-1$
        add(88, "F12", Input.Keys.F12); //$NON-NLS-1$
        add(100, "F13", Input.Keys.F13); //$NON-NLS-1$
        add(101, "F14", Input.Keys.F14); //$NON-NLS-1$
        add(102, "F15", Input.Keys.F15); //$NON-NLS-1$
        add(103, "F16", Input.Keys.F16); //$NON-NLS-1$
        add(104, "F17", Input.Keys.F17); //$NON-NLS-1$
        add(105, "F18", Input.Keys.F18); //$NON-NLS-1$
        add(112, "KANA"); //$NON-NLS-1$
        add(113, "F19", Input.Keys.F19); //$NON-NLS-1$
        add(121, "CONVERT"); //$NON-NLS-1$
        add(123, "NOCONVERT"); //$NON-NLS-1$
        add(125, "YEN"); //$NON-NLS-1$
        add(141, "NUMPADEQUALS", Input.Keys.NUMPAD_EQUALS); //$NON-NLS-1$
        add(144, "CIRCUMFLEX"); //$NON-NLS-1$
        add(145, "AT"); //$NON-NLS-1$
        add(146, "COLON"); //$NON-NLS-1$
        add(147, "UNDERLINE"); //$NON-NLS-1$
        add(148, "KANJI"); //$NON-NLS-1$
        add(149, "STOP"); //$NON-NLS-1$
        add(150, "AX"); //$NON-NLS-1$
        add(151, "UNLABELED"); //$NON-NLS-1$
        add(156, "NUMPADENTER", Input.Keys.NUMPAD_ENTER); //$NON-NLS-1$
        add(157, "RCONTROL", Input.Keys.CONTROL_RIGHT); //$NON-NLS-1$
        add(167, "SECTION"); //$NON-NLS-1$
        add(179, "NUMPADCOMMA"); //$NON-NLS-1$
        add(181, "DIVIDE", Input.Keys.NUMPAD_DIVIDE); //$NON-NLS-1$
        add(183, "SYSRQ", Input.Keys.PRINT_SCREEN); //$NON-NLS-1$
        add(184, "RMENU", Input.Keys.ALT_RIGHT); //$NON-NLS-1$
        add(196, "FUNCTION"); //$NON-NLS-1$
        add(197, "PAUSE", Input.Keys.PAUSE); //$NON-NLS-1$
        add(199, "HOME", Input.Keys.HOME); //$NON-NLS-1$
        add(200, "UP", Input.Keys.UP); //$NON-NLS-1$
        add(201, "PRIOR", Input.Keys.PAGE_UP); //$NON-NLS-1$
        add(203, "LEFT", Input.Keys.LEFT); //$NON-NLS-1$
        add(205, "RIGHT", Input.Keys.RIGHT); //$NON-NLS-1$
        add(207, "END", Input.Keys.END); //$NON-NLS-1$
        add(208, "DOWN", Input.Keys.DOWN); //$NON-NLS-1$
        add(209, "NEXT", Input.Keys.PAGE_DOWN); //$NON-NLS-1$
        add(210, "INSERT", Input.Keys.INSERT); //$NON-NLS-1$
        add(211, "DELETE", Input.Keys.FORWARD_DEL); //$NON-NLS-1$
        add(218, "CLEAR"); //$NON-NLS-1$
        add(219, "LMETA", Input.Keys.SYM); //$NON-NLS-1$
        add(220, "RMETA"); //$NON-NLS-1$
        add(221, "APPS", Input.Keys.MENU); //$NON-NLS-1$
        add(222, "POWER"); //$NON-NLS-1$
        add(223, "SLEEP"); //$NON-NLS-1$
    }

    private Keys() {
    }

    private static void add(int key, String name) {
        names[key] = name;
        keys.put(name, key);
    }

    private static void add(int key, String name, int libraryKey) {
        add(key, name);
        libraryKeys[libraryKey] = key;
    }

    /**
     * @return the key that libGDX has this number for, or NONE
     */
    static int fromLibrary(int libraryKey) {
        return libraryKey >= 0 && libraryKey < libraryKeys.length ? libraryKeys[libraryKey] : NONE;
    }

    /**
     * @param symbol a letter or a punctuation mark
     * @return the key that has it, or NONE
     */
    static int fromSymbol(String symbol) {
        switch (symbol) {
            case ",": //$NON-NLS-1$
                return getKey("COMMA"); //$NON-NLS-1$
            case ".": //$NON-NLS-1$
                return PERIOD;
            case "/": //$NON-NLS-1$
                return SLASH;
            case ";": //$NON-NLS-1$
                return getKey("SEMICOLON"); //$NON-NLS-1$
            case "'": //$NON-NLS-1$
                return getKey("APOSTROPHE"); //$NON-NLS-1$
            default:
                return symbol.matches("[a-zA-Z]") ? getKey(symbol.toUpperCase(Locale.ROOT)) : NONE; //$NON-NLS-1$
        }
    }

    /**
     * @return the name of a key, or null if there is no such key
     */
    public static String getName(int key) {
        return key >= 0 && key < COUNT ? names[key] : null;
    }

    /**
     * @return the key with this name, or NONE
     */
    public static int getKey(String name) {
        Integer key = keys.get(name);
        return key != null ? key : NONE;
    }
}
