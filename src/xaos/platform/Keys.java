package xaos.platform;

import org.lwjgl.input.Keyboard;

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

    private Keys() {
    }

    public static String getName(int key) {
        return Keyboard.getKeyName(key);
    }

    /**
     * @return the key with this name, or NONE
     */
    public static int getKey(String name) {
        return Keyboard.getKeyIndex(name);
    }
}
