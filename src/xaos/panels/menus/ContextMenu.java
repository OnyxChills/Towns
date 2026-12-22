package xaos.panels.menus;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.panels.MainPanel;
import xaos.tiles.Tile;
import xaos.utils.ColorGL;
import xaos.utils.PanelStyle;
import xaos.utils.UtilFont;
import xaos.utils.UtilsAL;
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

    private static final int CHECKBOX_SIZE = 13;
    private static final int SLIDER_WIDTH = 110;
    private static final int SLIDER_HANDLE = 7;
    /** Space between a slider and its value, or between a value and its arrows */
    private static final int CONTROL_GAP = 10;
    private static final int DELETE_SIZE = 7;

    private int x;
    private int y;
    private int width;
    private int height;

    private SmartMenu smartMenu;
    private boolean pauseMenu;
    /** Where a menu in the middle of the window starts, or -1 */
    private int top = -1;
    /** The slider that follows the mouse until its button is released, or null */
    private SmartMenu draggedItem;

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
        dragSlider();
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
                if (i == iHovered && item.getType() != SmartMenu.TYPE_TEXT && isEnabled(item)) {
                    UtilsGL.fillRect(x + PADDING, iY, x + width - PADDING, iY + iHeight, PanelStyle.COLOR_HOVER, 0.25f);
                    UtilsGL.fillRect(x + PADDING, iY, x + PADDING + 2, iY + iHeight, PanelStyle.COLOR_HOVER, 1);
                }
                if (item.getType() == SmartMenu.TYPE_MENU) {
                    renderArrow(getRight() - ARROW_WIDTH, iY + iHeight / 2, true, PanelStyle.COLOR_TITLE);
                } else if (item.getControl() != null) {
                    renderControl(item.getControl(), iY + iHeight / 2, i == iHovered ? mouseX : -1);
                }
                if (item.getDeleteMenu() != null) {
                    boolean bOnDelete = i == iHovered && isOnDelete(mouseX);
                    int iX = getRight() - DELETE_SIZE;
                    int iTop = iY + (iHeight - DELETE_SIZE) / 2;
                    for (int j = 0; j < DELETE_SIZE; j++) {
                        ColorGL color = bOnDelete ? PanelStyle.COLOR_BAD : PanelStyle.COLOR_INFO;
                        UtilsGL.fillRect(iX + j, iTop + j, iX + j + 1, iTop + j + 1, color, 1);
                        UtilsGL.fillRect(iX + j, iTop + DELETE_SIZE - 1 - j, iX + j + 1, iTop + DELETE_SIZE - j, color, 1);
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
            UtilsGL.drawString(smartMenu.getName(), x + PADDING + ROW_MARGIN, y + PADDING + (TITLE_HEIGHT - UtilFont.MAX_HEIGHT) / 2 - 2, PanelStyle.COLOR_TITLE);
        }
        iY = y + getTop();
        for (int i = 0; i < smartMenu.getItems().size(); i++) {
            SmartMenu item = smartMenu.getItems().get(i);
            if (getRowHeight(i) == ROW_HEIGHT) {
                int iTextY = iY + (ROW_HEIGHT - UtilFont.MAX_HEIGHT) / 2;
                UtilsGL.drawString(item.getName(), x + PADDING + ROW_MARGIN, iTextY, getTextColor(item));
                String sValue = getValue(item);
                int iValueX = getRight() - UtilFont.getWidth(sValue);
                ColorGL valueColor = PanelStyle.COLOR_TITLE;
                if (item.getControl() != null) {
                    if (item.getControl().getKind() == MenuControl.Kind.CHOICE) {
                        // Between the arrows
                        iValueX = getRight() - (getControlWidth(item.getControl()) + UtilFont.getWidth(sValue)) / 2;
                    }
                    if (!item.getControl().isEnabled()) {
                        valueColor = PanelStyle.COLOR_DISABLED;
                    }
                } else if (item.getDeleteMenu() != null) {
                    iValueX -= DELETE_SIZE + VALUE_GAP;
                    valueColor = PanelStyle.COLOR_INFO;
                }
                UtilsGL.drawString(sValue, iValueX, iTextY, valueColor);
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
     * @return where the content of the rows ends
     */
    private int getRight() {
        return x + width - PADDING - ROW_MARGIN;
    }

    private static void renderArrow(int arrowX, int middle, boolean toTheRight, ColorGL color) {
        for (int i = 0; i < ARROW_WIDTH; i++) {
            int iSize = toTheRight ? ARROW_WIDTH - i : i + 1;
            UtilsGL.fillRect(arrowX + i, middle - iSize, arrowX + i + 1, middle + iSize, color, 1);
        }
    }

    /**
     * @param mouseX X of the mouse if it's on the row, or -1
     */
    private void renderControl(MenuControl control, int middle, int mouseX) {
        int iRight = getRight();
        int iLeft = iRight - getControlWidth(control);
        ColorGL color = control.isEnabled() ? PanelStyle.COLOR_TITLE : PanelStyle.COLOR_DISABLED;
        ColorGL border = control.isEnabled() ? PanelStyle.COLOR_BORDER : PanelStyle.COLOR_DISABLED;

        if (control.getKind() == MenuControl.Kind.CHECKBOX) {
            int iTop = middle - CHECKBOX_SIZE / 2;
            UtilsGL.fillRect(iLeft, iTop, iRight, iTop + CHECKBOX_SIZE, border, 1);
            UtilsGL.fillRect(iLeft + 1, iTop + 1, iRight - 1, iTop + CHECKBOX_SIZE - 1, control.getValue() == 1 ? color : ColorGL.BLACK, control.getValue() == 1 ? 1 : 0.6f);
            if (control.getValue() == 1) {
                // A tick, from left to right
                for (int i = 0; i < 7; i++) {
                    int iY = iTop + (i < 3 ? 5 + i : 9 - i);
                    UtilsGL.fillRect(iLeft + 3 + i, iY, iLeft + 4 + i, iY + 3, ColorGL.BLACK, 0.85f);
                }
            }
        } else if (control.getKind() == MenuControl.Kind.SLIDER) {
            int iHandle = iLeft + Math.round((float) (SLIDER_WIDTH - SLIDER_HANDLE) * (control.getValue() - control.getMin()) / (control.getMax() - control.getMin()));
            UtilsGL.fillRect(iLeft, middle - 2, iLeft + SLIDER_WIDTH, middle + 2, border, 0.45f);
            UtilsGL.fillRect(iLeft, middle - 2, iHandle, middle + 2, color, 0.8f);
            UtilsGL.fillRect(iHandle, middle - 7, iHandle + SLIDER_HANDLE, middle + 7, ColorGL.BLACK, 1);
            UtilsGL.fillRect(iHandle + 1, middle - 6, iHandle + SLIDER_HANDLE - 1, middle + 6, color, 1);
        } else {
            boolean bPrevious = control.getValue() > control.getMin();
            boolean bNext = control.getValue() < control.getMax();
            int iCenter = (iLeft + iRight) / 2;
            renderArrow(iLeft, middle, false, getArrowColor(bPrevious, mouseX >= iLeft - VALUE_GAP / 2 && mouseX < iCenter));
            renderArrow(iRight - ARROW_WIDTH, middle, true, getArrowColor(bNext, mouseX >= iCenter));
        }
    }

    private static ColorGL getArrowColor(boolean canBeUsed, boolean hovered) {
        if (!canBeUsed) {
            return PanelStyle.COLOR_DISABLED;
        }
        return hovered ? PanelStyle.COLOR_TEXT : PanelStyle.COLOR_TITLE;
    }

    private static int getControlWidth(MenuControl control) {
        switch (control.getKind()) {
            case CHECKBOX:
                return CHECKBOX_SIZE;
            case SLIDER:
                return SLIDER_WIDTH + CONTROL_GAP + control.getTextWidth();
            default:
                return Math.max(SLIDER_WIDTH, control.getTextWidth() + 2 * (ARROW_WIDTH + CONTROL_GAP));
        }
    }

    private static boolean isEnabled(SmartMenu item) {
        return item.getControl() == null || item.getControl().isEnabled();
    }

    /**
     * @param mouseX X of the mouse in the window
     */
    private boolean isOnDelete(int mouseX) {
        return mouseX >= getRight() - DELETE_SIZE - VALUE_GAP / 2;
    }

    /**
     * @param mouseX X of the mouse in the window
     */
    private void controlPressed(SmartMenu item, int mouseX) {
        MenuControl control = item.getControl();
        if (!control.isEnabled()) {
            return;
        }

        int iLeft = getRight() - getControlWidth(control);
        if (control.getKind() == MenuControl.Kind.CHECKBOX) {
            UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
            control.setValue(1 - control.getValue());
        } else if (mouseX >= iLeft - VALUE_GAP / 2) {
            if (control.getKind() == MenuControl.Kind.CHOICE) {
                UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
                control.setValue(control.getValue() + (mouseX < (iLeft + getRight()) / 2 ? -1 : 1));
            } else if (mouseX < iLeft + SLIDER_WIDTH + CONTROL_GAP / 2) {
                draggedItem = item;
                setSlider(control, mouseX);
            }
        }
    }

    private void setSlider(MenuControl control, int mouseX) {
        int iFirst = getRight() - getControlWidth(control) + SLIDER_HANDLE / 2;
        float fPosition = (float) (mouseX - iFirst) / (SLIDER_WIDTH - SLIDER_HANDLE);
        control.setValue(control.getMin() + Math.round(fPosition * (control.getMax() - control.getMin())));
    }

    private void dragSlider() {
        if (draggedItem == null) {
            return;
        }
        if (Mouse.isButtonDown(0) && smartMenu.getItems().contains(draggedItem)) {
            setSlider(draggedItem.getControl(), UtilsGL.getMouseX());
        } else {
            draggedItem = null;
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

    private static String getValue(SmartMenu item) {
        if (item.getControl() != null) {
            return item.getControl().getText();
        }
        return item.getValue() == null ? "" : item.getValue(); //$NON-NLS-1$
    }

    /**
     * @return the width of what a row shows at its right, or 0
     */
    private static int getValueWidth(SmartMenu item) {
        if (item.getControl() != null) {
            return getControlWidth(item.getControl());
        }
        if (item.getType() == SmartMenu.TYPE_MENU) {
            return ARROW_WIDTH;
        }
        return UtilFont.getWidth(getValue(item)) + (item.getDeleteMenu() != null ? VALUE_GAP + DELETE_SIZE : 0);
    }

    /**
     * Softer versions of the colors that the game gives to the items
     */
    private ColorGL getTextColor(SmartMenu item) {
        if (!isEnabled(item)) {
            return PanelStyle.COLOR_DISABLED;
        }
        ColorGL color = PanelStyle.soften(item.getColor());
        if (color == PanelStyle.COLOR_TEXT) {
            boolean bInfo = item.getType() == SmartMenu.TYPE_TEXT || CommandPanel.COMMAND_BACK.equals(item.getCommand()) || (!isPauseMenu() && CommandPanel.COMMAND_CLOSE_CONTEXT.equals(item.getCommand()));
            return bInfo ? PanelStyle.COLOR_INFO : color;
        }
        return color;
    }

    public void mousePressed(int x, int y) {
        int iIndex = getItemAt(x, y);
        SmartMenu item = iIndex == -1 ? null : smartMenu.getItems().get(iIndex);
        if (item != null && item.getControl() != null) {
            controlPressed(item, this.x + x);
        } else if (item != null && item.getDeleteMenu() != null && isOnDelete(this.x + x)) {
            UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
            setSmartMenu(item.getDeleteMenu());
        } else {
            setSmartMenu(smartMenu.itemPressed(iIndex));
        }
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
            iWidth = Math.max(iWidth, UtilFont.getWidth(smartMenu.getName()));
        }
        for (SmartMenu item : smartMenu.getItems()) {
            if (isSeparator(item)) {
                continue;
            }
            int iItemWidth = UtilFont.getWidth(item.getName());
            int iValueWidth = getValueWidth(item);
            if (iValueWidth > 0) {
                iItemWidth += VALUE_GAP + iValueWidth;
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
