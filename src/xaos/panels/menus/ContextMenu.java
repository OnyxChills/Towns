package xaos.panels.menus;

import org.lwjgl.opengl.GL11;

import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.panels.MainPanel;
import xaos.tiles.Tile;
import xaos.utils.ColorGL;
import xaos.utils.Messages;
import xaos.utils.UtilFont;
import xaos.utils.Utils;
import xaos.utils.UtilsGL;

/**
 * A menu that opens over the map. Menus with a transparent background, the ones
 * of the main menu, are plain lists of text. The rest are drawn as a panel.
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
    private static final int PAUSE_MENU_MIN_WIDTH = 240;

    private static final ColorGL COLOR_BACKGROUND = new ColorGL(0.11f, 0.10f, 0.09f);
    private static final ColorGL COLOR_BORDER = new ColorGL(0.55f, 0.45f, 0.30f);
    private static final ColorGL COLOR_HOVER = new ColorGL(0.85f, 0.66f, 0.36f);
    private static final ColorGL COLOR_TITLE = new ColorGL(0.93f, 0.78f, 0.50f);
    private static final ColorGL COLOR_TEXT = new ColorGL(0.94f, 0.91f, 0.85f);
    private static final ColorGL COLOR_INFO = new ColorGL(0.68f, 0.64f, 0.58f);
    private static final ColorGL COLOR_GOOD = new ColorGL(0.60f, 0.82f, 0.45f);
    private static final ColorGL COLOR_WARNING = new ColorGL(0.95f, 0.62f, 0.32f);
    private static final ColorGL COLOR_BAD = new ColorGL(0.94f, 0.42f, 0.36f);

    private int x;
    private int y;
    private int width;
    private int height;

    private SmartMenu smartMenu;
    private boolean pauseMenu;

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

    public boolean isPauseMenu() {
        return pauseMenu;
    }

    public void render() {
        if (smartMenu.isTrasparency()) {
            smartMenu.render(getX(), getY(), getWidth(), getHeight(), true);
            return;
        }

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
                UtilsGL.fillRect(x + PADDING + ROW_MARGIN, iLine, x + width - PADDING - ROW_MARGIN, iLine + 1, COLOR_BORDER, 0.45f);
            } else if (iHeight > 0) {
                if (i == iHovered && item.getType() != SmartMenu.TYPE_TEXT) {
                    UtilsGL.fillRect(x + PADDING, iY, x + width - PADDING, iY + iHeight, COLOR_HOVER, 0.25f);
                    UtilsGL.fillRect(x + PADDING, iY, x + PADDING + 2, iY + iHeight, COLOR_HOVER, 1);
                }
                if (item.getType() == SmartMenu.TYPE_MENU) {
                    int iArrowX = x + width - PADDING - ROW_MARGIN - ARROW_WIDTH;
                    int iMiddle = iY + iHeight / 2;
                    for (int j = 0; j < ARROW_WIDTH; j++) {
                        UtilsGL.fillRect(iArrowX + j, iMiddle - ARROW_WIDTH + j, iArrowX + j + 1, iMiddle + ARROW_WIDTH - j, COLOR_TITLE, 1);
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
            UtilsGL.drawString(getLabel(smartMenu), x + PADDING + ROW_MARGIN, y + PADDING + (TITLE_HEIGHT - UtilFont.MAX_HEIGHT) / 2 - 2, COLOR_TITLE);
        }
        iY = y + getTop();
        for (int i = 0; i < smartMenu.getItems().size(); i++) {
            SmartMenu item = smartMenu.getItems().get(i);
            if (!isSeparator(item)) {
                int iTextY = iY + (ROW_HEIGHT - UtilFont.MAX_HEIGHT) / 2;
                UtilsGL.drawString(getLabel(item), x + PADDING + ROW_MARGIN, iTextY, getTextColor(item));
                String sValue = getValue(item);
                UtilsGL.drawString(sValue, x + width - PADDING - ROW_MARGIN - UtilFont.getWidth(sValue), iTextY, sValue.equals(Messages.getString("Utils.5")) ? COLOR_INFO : COLOR_TITLE); //$NON-NLS-1$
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

    /**
     * Shadow, border and background, with the corners cut
     */
    private void renderPanel() {
        int x1 = x + width;
        int y1 = y + height;
        UtilsGL.fillRect(x + 3, y1, x1 + 3, y1 + 3, ColorGL.BLACK, 0.35f);
        UtilsGL.fillRect(x1, y + 3, x1 + 3, y1, ColorGL.BLACK, 0.35f);

        UtilsGL.fillRect(x + 1, y + 1, x1 - 1, y1 - 1, COLOR_BACKGROUND, 0.95f);
        UtilsGL.fillRect(x + 2, y, x1 - 2, y + 1, COLOR_BORDER, 1);
        UtilsGL.fillRect(x + 2, y1 - 1, x1 - 2, y1, COLOR_BORDER, 1);
        UtilsGL.fillRect(x, y + 2, x + 1, y1 - 2, COLOR_BORDER, 1);
        UtilsGL.fillRect(x1 - 1, y + 2, x1, y1 - 2, COLOR_BORDER, 1);
        // Corners
        UtilsGL.fillRect(x + 1, y + 1, x + 2, y + 2, COLOR_BORDER, 1);
        UtilsGL.fillRect(x1 - 2, y + 1, x1 - 1, y + 2, COLOR_BORDER, 1);
        UtilsGL.fillRect(x + 1, y1 - 2, x + 2, y1 - 1, COLOR_BORDER, 1);
        UtilsGL.fillRect(x1 - 2, y1 - 2, x1 - 1, y1 - 1, COLOR_BORDER, 1);

        if (hasTitle()) {
            int iLine = y + PADDING + TITLE_HEIGHT - 4;
            UtilsGL.fillRect(x + PADDING, iLine, x1 - PADDING, iLine + 1, COLOR_BORDER, 1);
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
     * Separators are only shown between two rows, and never twice in a row
     */
    private int getRowHeight(int index) {
        if (!isSeparator(smartMenu.getItems().get(index))) {
            return ROW_HEIGHT;
        }
        if (index == 0 || isSeparator(smartMenu.getItems().get(index - 1))) {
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
        ColorGL color = item.getColor();
        if (color == null || isSameColor(color, ColorGL.WHITE) || (color.r == 1 && color.g == 1 && color.b == 1)) {
            boolean bInfo = item.getType() == SmartMenu.TYPE_TEXT || CommandPanel.COMMAND_BACK.equals(item.getCommand()) || (!isPauseMenu() && CommandPanel.COMMAND_CLOSE_CONTEXT.equals(item.getCommand()));
            return bInfo ? COLOR_INFO : COLOR_TEXT;
        }
        if (isSameColor(color, ColorGL.GREEN)) {
            return COLOR_GOOD;
        }
        if (isSameColor(color, ColorGL.ORANGE)) {
            return COLOR_WARNING;
        }
        if (isSameColor(color, ColorGL.RED)) {
            return COLOR_BAD;
        }
        return color;
    }

    private static boolean isSameColor(ColorGL color, ColorGL other) {
        return color.r == other.r && color.g == other.g && color.b == other.b;
    }

    public void mousePressed(int x, int y) {
        if (smartMenu.isTrasparency()) {
            setSmartMenu(smartMenu.mousePressed(x, y));
        } else {
            setSmartMenu(smartMenu.itemPressed(getItemAt(x, y)));
        }
    }

    public void resize() {
        if (getSmartMenu() == null) {
            return;
        }

        if (smartMenu.isTrasparency()) {
            resizeList();
        } else {
            resizePanel();
        }
    }

    private void resizePanel() {
        int iMaxHeight = MainPanel.renderHeight - 4 * UtilFont.MAX_HEIGHT;
        if (getPanelHeight() > iMaxHeight) {
            // Too long, so it's split in pages. Each one also has a separator and the link to the next
            int iRows = Math.max(1, (iMaxHeight - TITLE_HEIGHT - 2 * PADDING - SEPARATOR_HEIGHT) / ROW_HEIGHT - 2);
            smartMenu = SmartMenu.split(smartMenu, smartMenu.getItems().size() / iRows + 1);
        }

        int iWidth = isPauseMenu() ? PAUSE_MENU_MIN_WIDTH : MIN_WIDTH;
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
        }
        keepInWindow();
    }

    private void keepInWindow() {
        setX(Math.max(0, Math.min(getX(), UtilsGL.getWidth() - getWidth())));
        setY(Math.max(0, Math.min(getY(), UtilsGL.getHeight() - getHeight())));
    }

    private void resizeList() {
        int iHeight = (smartMenu.getItems().size() * UtilFont.MAX_HEIGHT) + 2; // +2 para el borde
        if (iHeight >= (MainPanel.renderHeight - 4 * UtilFont.MAX_HEIGHT)) {
            // Demasiado grande, lo dividimos
            int iParts = 1 + (iHeight / (MainPanel.renderHeight - 4 * UtilFont.MAX_HEIGHT));
            // Hay que añadir 2 items por cada menu (blanco y forward), así que lo tenemos en cuenta
            if (iParts > 1) {
                int newItemsSize = (iParts - 1) * (3 * UtilFont.MAX_HEIGHT);
                iParts = 1 + ((iHeight + newItemsSize) / (MainPanel.renderHeight - 4 * UtilFont.MAX_HEIGHT));
            }
            this.smartMenu = SmartMenu.split(this.smartMenu, iParts);
            iHeight = (this.smartMenu.getItems().size() * UtilFont.MAX_HEIGHT) + 2; // +2 para el borde
        }

        // Modificamos alto y ancho
        int iMaxWidth = 1, iWidth;
        for (int i = 0; i < smartMenu.getItems().size(); i++) {
            SmartMenu item = smartMenu.getItems().get(i);
            if (item.getName() != null) {
                iWidth = UtilFont.getWidth(item.isDynamic() ? Utils.getDynamicString(item.getName()) : item.getName());
                if (iMaxWidth < iWidth) {
                    iMaxWidth = iWidth;
                }
            }
        }

        setWidth(iMaxWidth + 2); // +2 para el borde
        setHeight(iHeight);

        keepInWindow();
    }
}
