package xaos.panels.menus;

import org.lwjgl.opengl.GL11;

import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.panels.MainPanel;
import xaos.tiles.Tile;
import xaos.utils.ColorGL;
import xaos.utils.Messages;
import xaos.utils.PanelStyle;
import xaos.utils.UtilFont;
import xaos.utils.Utils;
import xaos.utils.UtilsGL;

/**
 * A menu that opens over the map, or the main menu
 */
public class ContextMenu {

    private static final int PADDING = 6;
    /** Empty space at both sides of the text of a row */
    private static final int ROW_MARGIN = 10;
    private static final int ROW_HEIGHT = UtilFont.MAX_HEIGHT + 8;
    private static final int TITLE_HEIGHT = UtilFont.MAX_HEIGHT + 12;
    private static final int SEPARATOR_HEIGHT = 9;
    /** Space between a text and the value or the arrow at its right */
    private static final int VALUE_GAP = 24;
    private static final int ARROW_WIDTH = 4;
    private static final int MIN_WIDTH = 120;
    private static final int CENTERED_MIN_WIDTH = 240;


    private int x;
    private int y;
    private int width;
    private int height;

    private SmartMenu smartMenu;
    private boolean pauseMenu;
    /** Where a menu in the middle of the window starts, or -1 */
    private int top = -1;

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public SmartMenu getSmartMenu() {
        return smartMenu;
    }

    public void setSmartMenu(SmartMenu smartMenu) {
        this.smartMenu = smartMenu;

        resize();
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    /**
     * @param pauseMenu true for the menu of the Escape key. It pauses the game and
     * stays in the middle of the window
     */
    public void setPauseMenu(boolean pauseMenu) {
        this.pauseMenu = pauseMenu;
    }

    /**
     * Keeps the menu in the middle of the window, from left to right
     *
     * @param top Y to start at, if there is enough space
     */
    public void setTop(int top) {
        this.top = top;
    }

    public boolean isPauseMenu() {
        return pauseMenu;
    }

    public void render() {
        if (isPauseMenu()) {
            UtilsGL.fillRect(0, 0, UtilsGL.getWidth(), UtilsGL.getHeight(), ColorGL.BLACK, 0.45f);
        }
        renderPanel();

        int mouseX = UtilsGL.getMouseX();
        int mouseY = UtilsGL.getMouseY();
        int iHovered = getItemAt(mouseX - x, mouseY - y);

        // Backgrounds, lines and arrows
        int iY = y + getTop();
        for (int i = 0; i < smartMenu.getItems().size(); i++) {
            SmartMenu item = smartMenu.getItems().get(i);
            int iHeight = getRowHeight(i);
            if (iHeight == SEPARATOR_HEIGHT) {
                int iLine = iY + iHeight / 2;
                UtilsGL.fillRect(x + PADDING + ROW_MARGIN, iLine, x + width - PADDING - ROW_MARGIN, iLine + 1, PanelStyle.COLOR_BORDER, 0.45f);
            } else if (iHeight > 0) {
                if (i == iHovered && item.getType() != SmartMenu.TYPE_TEXT) {
                    UtilsGL.fillRect(x + PADDING, iY, x + width - PADDING, iY + iHeight, PanelStyle.COLOR_HOVER, 0.25f);
                    UtilsGL.fillRect(x + PADDING, iY, x + PADDING + 2, iY + iHeight, PanelStyle.COLOR_HOVER, 1);
                }
                if (item.getType() == SmartMenu.TYPE_MENU) {
                    int iArrowX = x + width - PADDING - ROW_MARGIN - ARROW_WIDTH;
                    int iMiddle = iY + iHeight / 2;
                    for (int j = 0; j < ARROW_WIDTH; j++) {
                        UtilsGL.fillRect(iArrowX + j, iMiddle - ARROW_WIDTH + j, iArrowX + j + 1, iMiddle + ARROW_WIDTH - j, PanelStyle.COLOR_TITLE, 1);
                    }
                }
            }
            iY += iHeight;
        }

        // Texts
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, Game.TEXTURE_FONT_ID);
        GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        UtilsGL.glBegin(GL11.GL_QUADS);
        if (hasTitle()) {
            UtilsGL.drawString(getLabel(smartMenu), x + PADDING + ROW_MARGIN, y + PADDING + (TITLE_HEIGHT - UtilFont.MAX_HEIGHT) / 2 - 2, PanelStyle.COLOR_TITLE);
        }
        iY = y + getTop();
        for (int i = 0; i < smartMenu.getItems().size(); i++) {
            SmartMenu item = smartMenu.getItems().get(i);
            if (getRowHeight(i) == ROW_HEIGHT) {
                int iTextY = iY + (ROW_HEIGHT - UtilFont.MAX_HEIGHT) / 2;
                UtilsGL.drawString(getLabel(item), x + PADDING + ROW_MARGIN, iTextY, getTextColor(item));
                String sValue = getValue(item);
                UtilsGL.drawString(sValue, x + width - PADDING - ROW_MARGIN - UtilFont.getWidth(sValue), iTextY, sValue.equals(Messages.getString("Utils.5")) ? PanelStyle.COLOR_INFO : PanelStyle.COLOR_TITLE); //$NON-NLS-1$
            }
            iY += getRowHeight(i);
        }
        UtilsGL.glEnd();

        if (iHovered != -1) {
            SmartMenu item = smartMenu.getItems().get(iHovered);
            if (item.getPrerequisites() != null && item.getPrerequisites().size() > 0) {
                MainPanel.renderMessages(mouseX, mouseY + Tile.TERRAIN_ICON_HEIGHT / 2, UtilsGL.getWidth(), UtilsGL.getHeight(), Tile.TERRAIN_ICON_WIDTH / 2, item.getPrerequisites(), item.getPrerequisitesColor());
            }
        }
    }

    private void renderPanel() {
        PanelStyle.renderPanel(x, y, width, height);
        if (hasTitle()) {
            int iLine = y + PADDING + TITLE_HEIGHT - 4;
            UtilsGL.fillRect(x + PADDING, iLine, x + width - PADDING, iLine + 1, PanelStyle.COLOR_BORDER, 1);
        }
    }

    private boolean hasTitle() {
        return smartMenu.getName() != null && smartMenu.getName().length() > 0;
    }

    /**
     * @return where the first row starts, from the top of the menu
     */
    private int getTop() {
        return PADDING + (hasTitle() ? TITLE_HEIGHT : 0);
    }

    private static boolean isSeparator(SmartMenu item) {
        return item.getType() == SmartMenu.TYPE_TEXT && (item.getName() == null || item.getName().length() == 0);
    }

    /**
     * Separators are only shown between two rows, and never twice in a row. Some
     * menus start with their own name, which is already in the title
     */
    private int getRowHeight(int index) {
        SmartMenu item = smartMenu.getItems().get(index);
        if (!isSeparator(item)) {
            boolean bIsTitle = index == 0 && item.getType() == SmartMenu.TYPE_TEXT && item.getName().equals(smartMenu.getName());
            return bIsTitle ? 0 : ROW_HEIGHT;
        }
        if (index == 0 || getRowHeight(index - 1) != ROW_HEIGHT) {
            return 0;
        }
        for (int i = index + 1; i < smartMenu.getItems().size(); i++) {
            if (!isSeparator(smartMenu.getItems().get(i))) {
                return SEPARATOR_HEIGHT;
            }
        }
        return 0;
    }

    private int getPanelHeight() {
        int iHeight = getTop() + PADDING;
        for (int i = 0; i < smartMenu.getItems().size(); i++) {
            iHeight += getRowHeight(i);
        }
        return iHeight;
    }

    /**
     * @param menuX X from the left of the menu
     * @param menuY Y from the top of the menu
     * @return the index of the item at that point, or -1
     */
    private int getItemAt(int menuX, int menuY) {
        if (menuX < 0 || menuX >= width || menuY < getTop()) {
            return -1;
        }
        int iY = getTop();
        for (int i = 0; i < smartMenu.getItems().size(); i++) {
            iY += getRowHeight(i);
            if (menuY < iY) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Some names end with the value of an option, such as "Music __MUSIC__"
     *
     * @return where the value starts, or -1
     */
    private static int getValueIndex(SmartMenu item) {
        String sName = item.getName();
        if (!item.isDynamic() || sName == null || !sName.endsWith("__")) { //$NON-NLS-1$
            return -1;
        }
        int iIndex = sName.indexOf("__"); //$NON-NLS-1$
        return iIndex > 0 && iIndex < sName.length() - 2 ? iIndex : -1;
    }

    private static String getLabel(SmartMenu item) {
        int iValue = getValueIndex(item);
        if (iValue != -1) {
            String sLabel = item.getName().substring(0, iValue).trim();
            return sLabel.endsWith(":") ? sLabel.substring(0, sLabel.length() - 1) : sLabel; //$NON-NLS-1$
        }
        return item.isDynamic() ? Utils.getDynamicString(item.getName()) : item.getName();
    }

    private static String getValue(SmartMenu item) {
        int iValue = getValueIndex(item);
        return iValue == -1 ? "" : Utils.getDynamicString(item.getName().substring(iValue)); //$NON-NLS-1$
    }

    /**
     * Softer versions of the colors that the game gives to the items
     */
    private ColorGL getTextColor(SmartMenu item) {
        ColorGL color = PanelStyle.soften(item.getColor());
        if (color == PanelStyle.COLOR_TEXT) {
            boolean bInfo = item.getType() == SmartMenu.TYPE_TEXT || CommandPanel.COMMAND_BACK.equals(item.getCommand()) || (!isPauseMenu() && CommandPanel.COMMAND_CLOSE_CONTEXT.equals(item.getCommand()));
            return bInfo ? PanelStyle.COLOR_INFO : color;
        }
        return color;
    }

    public void mousePressed(int x, int y) {
        setSmartMenu(smartMenu.itemPressed(getItemAt(x, y)));
    }

    public void resize() {
        if (getSmartMenu() == null) {
            return;
        }

        int iMaxHeight = MainPanel.renderHeight - 4 * UtilFont.MAX_HEIGHT;
        if (getPanelHeight() > iMaxHeight) {
            // Too long, so it's split in pages. Each one also has a separator and the link to the next
            int iRows = Math.max(1, (iMaxHeight - TITLE_HEIGHT - 2 * PADDING - SEPARATOR_HEIGHT) / ROW_HEIGHT - 2);
            smartMenu = SmartMenu.split(smartMenu, smartMenu.getItems().size() / iRows + 1);
        }

        int iWidth = isPauseMenu() || top != -1 ? CENTERED_MIN_WIDTH : MIN_WIDTH;
        if (hasTitle()) {
            iWidth = Math.max(iWidth, UtilFont.getWidth(getLabel(smartMenu)));
        }
        for (SmartMenu item : smartMenu.getItems()) {
            if (isSeparator(item)) {
                continue;
            }
            int iItemWidth = UtilFont.getWidth(getLabel(item));
            if (getValueIndex(item) != -1) {
                iItemWidth += VALUE_GAP + UtilFont.getWidth(getValue(item));
            } else if (item.getType() == SmartMenu.TYPE_MENU) {
                iItemWidth += VALUE_GAP + ARROW_WIDTH;
            }
            iWidth = Math.max(iWidth, iItemWidth);
        }
        setWidth(iWidth + 2 * (PADDING + ROW_MARGIN));
        setHeight(getPanelHeight());

        if (isPauseMenu()) {
            setX((UtilsGL.getWidth() - getWidth()) / 2);
            setY((UtilsGL.getHeight() - getHeight()) / 2);
        } else if (top != -1) {
            setX((UtilsGL.getWidth() - getWidth()) / 2);
            setY(top);
        }
        keepInWindow();
    }

    private void keepInWindow() {
        setX(Math.max(0, Math.min(getX(), UtilsGL.getWidth() - getWidth())));
        setY(Math.max(0, Math.min(getY(), UtilsGL.getHeight() - getHeight())));
    }
}
