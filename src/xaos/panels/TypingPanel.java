package xaos.panels;

import java.awt.Rectangle;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import xaos.main.Game;
import xaos.utils.ColorGL;
import xaos.utils.Messages;
import xaos.utils.PanelStyle;
import xaos.utils.UtilFont;
import xaos.utils.Utils;
import xaos.utils.UtilsGL;

public class TypingPanel {

    public static final int MAX_CHARS = 48;

    public static final int TYPE_NONE = 0;
    public static final int TYPE_RENAME_GROUP = 1;
    public static final int TYPE_REDEFINE_KEYS = 2;
    public static final int TYPE_SAVEGAME_NAME = 3;
    public static final int TYPE_RENAME_JOB_GROUP = 4;
    public static final int TYPE_ADD_SERVER = 5;
    public static final int TYPE_ADD_TEXT_TO_ITEM = 6;

    public static int TYPING_TYPE;
    public static int TYPING_PARAMETER;

    private static final int WIDTH = 440;
    private static final int PADDING = 16;
    private static final int LINE_HEIGHT = UtilFont.MAX_HEIGHT + 8;
    private static final int FIELD_HEIGHT = UtilFont.MAX_HEIGHT + 14;
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_HEIGHT = UtilFont.MAX_HEIGHT + 10;

    // Text and data
    private static String title;
    private static String oldText;
    private static String newText;

    private static String subTitle;

    public TypingPanel(String title, String oldText, int type, int parameter) {
        setTitle(title);
        setOldText(oldText);
        setNewText(new String());
        setSubTitle(null);

        TYPING_TYPE = type;
        TYPING_PARAMETER = parameter;
    }

    /**
     * The panel is always in the middle of the window
     */
    private static Rectangle getPanel() {
        int iHeight = 2 * PADDING + 2 * LINE_HEIGHT + FIELD_HEIGHT + PADDING + BUTTON_HEIGHT;
        return new Rectangle((UtilsGL.getWidth() - WIDTH) / 2, (UtilsGL.getHeight() - iHeight) / 2, WIDTH, iHeight);
    }

    private static Rectangle getConfirmButton() {
        Rectangle panel = getPanel();
        return new Rectangle(panel.x + panel.width - PADDING - BUTTON_WIDTH, panel.y + panel.height - PADDING - BUTTON_HEIGHT, BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    private static Rectangle getCancelButton() {
        Rectangle button = getConfirmButton();
        if (hasConfirmButton()) {
            button.translate(-BUTTON_WIDTH - PADDING / 2, 0);
        }
        return button;
    }

    /**
     * A new key is set as soon as it's pressed
     */
    private static boolean hasConfirmButton() {
        return TYPING_TYPE != TYPE_REDEFINE_KEYS;
    }

    public static int whereIsMouse(int mouseX, int mouseY) {
        if (getCancelButton().contains(mouseX, mouseY)) {
            return UIPanel.MOUSE_TYPING_PANEL_CLOSE;
        } else if (hasConfirmButton() && getConfirmButton().contains(mouseX, mouseY)) {
            return UIPanel.MOUSE_TYPING_PANEL_CONFIRM;
        }

        return getPanel().contains(mouseX, mouseY) ? UIPanel.MOUSE_TYPING_PANEL : UIPanel.MOUSE_NONE;
    }

    public static void render() {
        int mousePanel = whereIsMouse(UtilsGL.getMouseX(), UtilsGL.getMouseY());
        Rectangle panel = getPanel();
        int iLeft = panel.x + PADDING;
        int iRight = panel.x + panel.width - PADDING;
        int iField = panel.y + PADDING + 2 * LINE_HEIGHT;

        PanelStyle.renderPanel(panel.x, panel.y, panel.width, panel.height);
        UtilsGL.fillRect(iLeft, iField, iRight, iField + FIELD_HEIGHT, PanelStyle.COLOR_BORDER, 1);
        UtilsGL.fillRect(iLeft + 1, iField + 1, iRight - 1, iField + FIELD_HEIGHT - 1, ColorGL.BLACK, 0.7f);

        // The end of the text stays in view
        String sText = getNewText();
        while (UtilFont.getWidth(sText) > iRight - iLeft - 2 * PADDING) {
            sText = sText.substring(1);
        }
        if (System.currentTimeMillis() % 1000 < 600) {
            int iCursor = iLeft + PADDING / 2 + UtilFont.getWidth(sText) + 1;
            UtilsGL.fillRect(iCursor, iField + 6, iCursor + 1, iField + FIELD_HEIGHT - 6, PanelStyle.COLOR_TEXT, 1);
        }

        renderButton(getCancelButton(), mousePanel == UIPanel.MOUSE_TYPING_PANEL_CLOSE);
        if (hasConfirmButton()) {
            renderButton(getConfirmButton(), mousePanel == UIPanel.MOUSE_TYPING_PANEL_CONFIRM);
        }

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, Game.TEXTURE_FONT_ID);
        GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        UtilsGL.glBegin(GL11.GL_QUADS);
        UtilsGL.drawString(getTitle(), iLeft, panel.y + PADDING, PanelStyle.COLOR_TITLE);
        if (getSubTitle() != null) {
            UtilsGL.drawString(getSubTitle(), iLeft, panel.y + PADDING + LINE_HEIGHT, PanelStyle.COLOR_BAD);
        } else {
            UtilsGL.drawString(getOldText(), iLeft, panel.y + PADDING + LINE_HEIGHT, PanelStyle.COLOR_INFO);
        }
        UtilsGL.drawString(sText, iLeft + PADDING / 2, iField + (FIELD_HEIGHT - UtilFont.MAX_HEIGHT) / 2, PanelStyle.COLOR_TEXT);
        drawCentered(Messages.getString("CommandPanel.2"), getCancelButton()); //$NON-NLS-1$
        if (hasConfirmButton()) {
            drawCentered(Messages.getString("TypingPanel.2"), getConfirmButton()); //$NON-NLS-1$
        }
        UtilsGL.glEnd();
    }

    private static void renderButton(Rectangle button, boolean hovered) {
        int iRight = button.x + button.width;
        int iBottom = button.y + button.height;
        UtilsGL.fillRect(button.x, button.y, iRight, iBottom, PanelStyle.COLOR_BORDER, 1);
        UtilsGL.fillRect(button.x + 1, button.y + 1, iRight - 1, iBottom - 1, ColorGL.BLACK, hovered ? 0.4f : 0.75f);
    }

    private static void drawCentered(String text, Rectangle button) {
        UtilsGL.drawString(text, button.x + (button.width - UtilFont.getWidth(text)) / 2, button.y + (button.height - UtilFont.MAX_HEIGHT) / 2, PanelStyle.COLOR_TEXT);
    }

    /**
     * Añade un caracter al texto y retorna true en caso de que ya haya
     * terminado.
     *
     * @param key
     * @return
     */
    public static boolean keyPressed(int key) {
        return keyPressed(key, Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT));
    }

    /**
     * Añade un caracter al texto y retorna true en caso de que ya haya
     * terminado.
     *
     * @param key
     * @param shift
     * @return
     */
    public static boolean keyPressed(int key, boolean shift) {
        if (TYPING_TYPE == TYPE_REDEFINE_KEYS) {
            if (key == Keyboard.KEY_ESCAPE) {
                return true;
            }
            if (key == Keyboard.KEY_LSHIFT || key == Keyboard.KEY_RSHIFT) {
                return false;
            }

            setNewText(Integer.toString(key));
            return true;
        }

        if (key == Keyboard.KEY_BACK || key == Keyboard.KEY_DELETE) {
            if (getNewText().length() > 0) {
                setNewText(getNewText().substring(0, getNewText().length() - 1));
            }
        } else if (key == Keyboard.KEY_ESCAPE) {
            setNewText(getOldText());
            return true;
        } else if (key == Keyboard.KEY_RETURN) {
            String sNewName = getNewText().trim();
            setNewText(sNewName);

            if (getNewText().length() == 0) {
                setNewText(getOldText());
            }
            return true;
        } else {
            // Teclas normales
            if (getNewText().length() < MAX_CHARS) {
                String sChar = getKeyString(key, shift);
                if (sChar != null) {
                    if (sChar.equals(" ")) { //$NON-NLS-1$
                        // Si ya tenía un espacio al final pasamos de éste
                        if (getNewText().length() > 0) {
                            if (getNewText().charAt(getNewText().length() - 1) != ' ') {
                                setNewText(getNewText() + sChar);
                            }
                        }
                    } else {
                        setNewText(getNewText() + sChar);
                    }
                }
            }
        }

        return false;
    }

    public static String getKeyString(int key, boolean shift) {
        switch (key) {
            case Keyboard.KEY_SPACE:
                return " "; //$NON-NLS-1$
            case Keyboard.KEY_A:
                return (shift) ? "A" : "a"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_B:
                return (shift) ? "B" : "b"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_C:
                return (shift) ? "C" : "c"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_D:
                return (shift) ? "D" : "d"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_E:
                return (shift) ? "E" : "e"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_F:
                return (shift) ? "F" : "f"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_G:
                return (shift) ? "G" : "g"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_H:
                return (shift) ? "H" : "h"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_I:
                return (shift) ? "I" : "i"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_J:
                return (shift) ? "J" : "j"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_K:
                return (shift) ? "K" : "k"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_L:
                return (shift) ? "L" : "l"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_M:
                return (shift) ? "M" : "m"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_N:
                return (shift) ? "N" : "n"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_O:
                return (shift) ? "O" : "o"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_P:
                return (shift) ? "P" : "p"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_Q:
                return (shift) ? "Q" : "q"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_R:
                return (shift) ? "R" : "r"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_S:
                return (shift) ? "S" : "s"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_T:
                return (shift) ? "T" : "t"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_U:
                return (shift) ? "U" : "u"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_V:
                return (shift) ? "V" : "v"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_W:
                return (shift) ? "W" : "w"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_X:
                return (shift) ? "X" : "x"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_Y:
                return (shift) ? "Y" : "y"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_Z:
                return (shift) ? "Z" : "z"; //$NON-NLS-1$ //$NON-NLS-2$

            case Keyboard.KEY_0:
                return (shift) ? "" + Keyboard.getEventCharacter() : "0"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_1:
                return (shift) ? "" + Keyboard.getEventCharacter() : "1"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_2:
                return (shift) ? "" + Keyboard.getEventCharacter() : "2"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_3:
                return (shift) ? "" + Keyboard.getEventCharacter() : "3"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_4:
                return (shift) ? "" + Keyboard.getEventCharacter() : "4"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_5:
                return (shift) ? "" + Keyboard.getEventCharacter() : "5"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_6:
                return (shift) ? "" + Keyboard.getEventCharacter() : "6"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_7:
                return (shift) ? "" + Keyboard.getEventCharacter() : "7"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_8:
                return (shift) ? "" + Keyboard.getEventCharacter() : "8"; //$NON-NLS-1$ //$NON-NLS-2$
            case Keyboard.KEY_9:
                return (shift) ? "" + Keyboard.getEventCharacter() : "9"; //$NON-NLS-1$ //$NON-NLS-2$

            // Server chars
            case Keyboard.KEY_SLASH:
            case Keyboard.KEY_DIVIDE:
                if (TYPING_TYPE == TYPE_ADD_SERVER) {
                    return "/"; //$NON-NLS-1$
                }
            case Keyboard.KEY_PERIOD:
                if (TYPING_TYPE == TYPE_ADD_SERVER) {
                    return "."; //$NON-NLS-1$
                }
        }

        return null;
    }

    public static String getTitle() {
        return title;
    }

    public static void setTitle(String title) {
        TypingPanel.title = title;
    }

    public static String getOldText() {
        return oldText;
    }

    public static void setOldText(String oldText) {
        TypingPanel.oldText = oldText;
    }

    public static String getNewText() {
        return newText;
    }

    public static void setNewText(String newText) {
        TypingPanel.newText = newText;

        // En el caso de que esté pòniendo el nombre de una partida, miraremos que no exista en disco
        if (TYPING_TYPE == TYPE_SAVEGAME_NAME) {
            if (Utils.existsSavegame(getNewText())) {
                setSubTitle(Messages.getString("TypingPanel.1")); //$NON-NLS-1$
            } else {
                setSubTitle(null);
            }
        }
    }

    public static void setSubTitle(String subTitle) {
        TypingPanel.subTitle = subTitle;
    }

    public static String getSubTitle() {
        return subTitle;
    }
}
