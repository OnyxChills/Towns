package xaos.panels.menus;

import java.util.ArrayList;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.utils.ColorGL;
import xaos.utils.Messages;
import xaos.utils.PanelStyle;
import xaos.utils.UtilFont;
import xaos.utils.UtilsAL;
import xaos.utils.UtilsGL;

/**
 * A window in the middle of the screen, with its categories at the left and
 * everything in the open category at the right
 */
class MenuWindow {

    private static final int MAX_WIDTH = 900;
    private static final int MAX_HEIGHT = 640;
    /** Empty space between the window and the border of the screen */
    private static final int SCREEN_MARGIN = 20;

    private static final int PADDING = 20;
    private static final int TITLE_HEIGHT = 46;
    private static final int FOOTER_HEIGHT = 54;
    private static final int SIDEBAR_WIDTH = 230;
    private static final int TAB_HEIGHT = 38;

    private static final int ROW_HEIGHT = 36;
    private static final int HEADER_HEIGHT = 42;
    private static final int TEXT_HEIGHT = 24;
    private static final int SEPARATOR_HEIGHT = 10;

    private static final int CONTROL_WIDTH = 250;
    private static final int CONTROL_HEIGHT = 26;
    private static final int VALUE_WIDTH = 84;
    private static final int CHECKBOX_SIZE = 18;
    private static final int SLIDER_HANDLE = 9;
    private static final int ARROW_SIZE = 5;

    private static final int BUTTON_MIN_WIDTH = 120;
    private static final int BUTTON_MARGIN = 18;
    private static final int BUTTON_HEIGHT = 30;
    private static final int CLOSE_SIZE = 9;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int WHEEL_ROWS = 2;
    private static final int WHEEL_TABS = 1;

    private final SmartMenu root;
    private SmartMenu category;

    private int x;
    private int y;
    private int width;
    private int height;

    /** The first row that is shown */
    private int scroll;
    /** The first category that is shown */
    private int tabScroll;
    /** The slider that follows the mouse until its button is released, or null */
    private MenuControl draggedSlider;
    private boolean draggingScrollbar;
    /** The button that has to be pressed again to do something that can't be undone, or null */
    private SmartMenu confirming;

    MenuWindow(SmartMenu category) {
        this.root = category.getParent();
        this.category = category;
        resize();
    }

    SmartMenu getRoot() {
        return root;
    }

    void setCategory(SmartMenu category) {
        if (this.category != category) {
            this.category = category;
            scroll = 0;
            draggedSlider = null;
            draggingScrollbar = false;
            confirming = null;
            showTab();
        }
    }

    int getX() {
        return x;
    }

    int getY() {
        return y;
    }

    int getWidth() {
        return width;
    }

    int getHeight() {
        return height;
    }

    int getScroll() {
        return scroll;
    }

    void setScroll(int scroll) {
        this.scroll = Math.max(0, Math.min(scroll, getMaxScroll()));
    }

    void resize() {
        width = Math.min(MAX_WIDTH, UtilsGL.getWidth() - 2 * SCREEN_MARGIN);
        height = Math.min(MAX_HEIGHT, UtilsGL.getHeight() - 2 * SCREEN_MARGIN);
        x = (UtilsGL.getWidth() - width) / 2;
        y = (UtilsGL.getHeight() - height) / 2;
        setScroll(scroll);
        showTab();
    }

    /**
     * Scrolls the categories until the open one is in view
     */
    private void showTab() {
        int iTab = getCategories(root).indexOf(category);
        setTabScroll(Math.max(iTab - getVisibleTabs() + 1, Math.min(iTab, tabScroll)));
    }

    private void setTabScroll(int tabScroll) {
        this.tabScroll = Math.max(0, Math.min(tabScroll, getCategories(root).size() - getVisibleTabs()));
    }

    /**
     * @param wheel movement of the mouse wheel, positive to go up
     */
    void mouseWheel(int wheel) {
        if (hasTabs() && UtilsGL.getMouseX() < x + SIDEBAR_WIDTH) {
            setTabScroll(tabScroll + (wheel > 0 ? -WHEEL_TABS : WHEEL_TABS));
        } else {
            setScroll(scroll + (wheel > 0 ? -WHEEL_ROWS : WHEEL_ROWS));
        }
    }

    /**
     * @return the menu to show now: a category of this window, the menu that opened it, or null if the command closed it
     */
    SmartMenu mousePressed(int mouseX, int mouseY) {
        SmartMenu confirmed = confirming;
        confirming = null;
        if (isOnClose(mouseX, mouseY) || (category.getMainButton() == null && isOnMainButton(mouseX, mouseY))) {
            UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
            return root.getParent();
        }
        if (isOnMainButton(mouseX, mouseY)) {
            buttonPressed(category.getMainButton(), confirmed);
            return category;
        }
        if (isOnOtherButton(mouseX, mouseY)) {
            buttonPressed(category.getOtherButton(), confirmed);
            return category;
        }

        SmartMenu tab = getTabAt(mouseX, mouseY);
        if (tab != null) {
            UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
            return tab;
        }

        if (isOnScrollbar(mouseX, mouseY)) {
            draggingScrollbar = true;
            return category;
        }

        int iRow = getRowAt(mouseX, mouseY);
        if (iRow != -1) {
            SmartMenu item = category.getItems().get(iRow);
            if (item.getControl() != null) {
                controlPressed(item.getControl(), mouseX);
            } else {
                return category.itemPressed(iRow);
            }
        }
        return category;
    }

    private void buttonPressed(SmartMenu button, SmartMenu confirmed) {
        UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
        if (button.getConfirmation() != null && button != confirmed) {
            confirming = button;
        } else {
            CommandPanel.executeCommand(button.getCommand(), button.getParameter(), button.getParameter2(), null, null, 0);
        }
    }

    private void controlPressed(MenuControl control, int mouseX) {
        if (!control.isEnabled()) {
            return;
        }

        int iLeft = getRight() - CONTROL_WIDTH;
        if (control.getKind() == MenuControl.Kind.CHECKBOX) {
            UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
            control.setValue(1 - control.getValue());
        } else if (mouseX >= iLeft && mouseX < getRight()) {
            if (control.getKind() == MenuControl.Kind.CHOICE) {
                UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
                control.setValue(control.getValue() + (mouseX < iLeft + CONTROL_WIDTH / 2 ? -1 : 1));
            } else if (mouseX < getRight() - VALUE_WIDTH) {
                draggedSlider = control;
                setSlider(mouseX);
            }
        }
    }

    private void setSlider(int mouseX) {
        int iTrack = CONTROL_WIDTH - VALUE_WIDTH - SLIDER_HANDLE;
        float fPosition = (float) (mouseX - (getRight() - CONTROL_WIDTH) - SLIDER_HANDLE / 2) / iTrack;
        draggedSlider.setValue(draggedSlider.getMin() + Math.round(fPosition * (draggedSlider.getMax() - draggedSlider.getMin())));
    }

    private void drag() {
        if (!Mouse.isButtonDown(0)) {
            draggedSlider = null;
            draggingScrollbar = false;
        }
        if (draggedSlider != null) {
            setSlider(UtilsGL.getMouseX());
        } else if (draggingScrollbar) {
            int iHandle = getScrollbarHandle();
            int iTrack = Math.max(1, getRowsBottom() - getRowsTop() - iHandle);
            setScroll(Math.round((float) (UtilsGL.getMouseY() - getRowsTop() - iHandle / 2) * getMaxScroll() / iTrack));
        }
    }

    void render() {
        drag();
        int mouseX = UtilsGL.getMouseX();
        int mouseY = UtilsGL.getMouseY();

        PanelStyle.renderPanel(x, y, width, height);
        renderTitle(mouseX, mouseY);
        if (hasTabs()) {
            renderTabs(mouseX, mouseY);
        }
        renderRows(mouseX, mouseY);
        renderScrollbar(mouseX, mouseY);
        renderButton(getRight() - getButtonWidth(getMainText()), getMainText(), isOnMainButton(mouseX, mouseY), false);
        if (category.getOtherButton() != null) {
            renderButton(getLeft(), getOtherText(), isOnOtherButton(mouseX, mouseY), confirming != null);
        }
    }

    private void renderTitle(int mouseX, int mouseY) {
        UtilsGL.fillRect(x + 2, y + 2, x + width - 2, y + TITLE_HEIGHT, PanelStyle.COLOR_HOVER, 0.12f);
        UtilsGL.fillRect(x + 1, y + TITLE_HEIGHT, x + width - 1, y + TITLE_HEIGHT + 1, PanelStyle.COLOR_BORDER, 1);
        drawText(root.getName(), x + PADDING, y + TITLE_HEIGHT / 2, PanelStyle.COLOR_TITLE);

        ColorGL color = isOnClose(mouseX, mouseY) ? PanelStyle.COLOR_BAD : PanelStyle.COLOR_INFO;
        int iX = x + width - PADDING - CLOSE_SIZE;
        int iY = y + (TITLE_HEIGHT - CLOSE_SIZE) / 2;
        for (int i = 0; i < CLOSE_SIZE; i++) {
            UtilsGL.fillRect(iX + i, iY + i, iX + i + 2, iY + i + 1, color, 1);
            UtilsGL.fillRect(iX + i, iY + CLOSE_SIZE - 1 - i, iX + i + 2, iY + CLOSE_SIZE - i, color, 1);
        }
    }

    private void renderTabs(int mouseX, int mouseY) {
        int iRight = x + SIDEBAR_WIDTH;
        UtilsGL.fillRect(x + 1, y + TITLE_HEIGHT + 1, iRight, y + height - 1, ColorGL.BLACK, 0.3f);
        UtilsGL.fillRect(iRight, y + TITLE_HEIGHT + 1, iRight + 1, y + height - 1, PanelStyle.COLOR_BORDER, 0.45f);

        SmartMenu hovered = getTabAt(mouseX, mouseY);
        int iY = getTabsTop();
        ArrayList<SmartMenu> categories = getCategories(root);
        for (SmartMenu tab : categories.subList(tabScroll, Math.min(categories.size(), tabScroll + getVisibleTabs()))) {
            boolean bOpen = tab == category;
            if (bOpen || tab == hovered) {
                UtilsGL.fillRect(x + 1, iY, iRight, iY + TAB_HEIGHT, PanelStyle.COLOR_HOVER, bOpen ? 0.25f : 0.12f);
            }
            if (bOpen) {
                UtilsGL.fillRect(x + 1, iY, x + 4, iY + TAB_HEIGHT, PanelStyle.COLOR_HOVER, 1);
            }
            drawText(cut(tab.getName(), SIDEBAR_WIDTH - 2 * PADDING), x + PADDING, iY + TAB_HEIGHT / 2, bOpen ? PanelStyle.COLOR_TITLE : PanelStyle.COLOR_TEXT);
            iY += TAB_HEIGHT;
        }

        if (categories.size() > getVisibleTabs()) {
            int iTrack = getVisibleTabs() * TAB_HEIGHT;
            int iHandle = iTrack * getVisibleTabs() / categories.size();
            int iTop = getTabsTop() + (iTrack - iHandle) * tabScroll / (categories.size() - getVisibleTabs());
            UtilsGL.fillRect(iRight - 4, iTop, iRight - 1, iTop + iHandle, PanelStyle.COLOR_HOVER, 0.6f);
        }
    }

    private void renderRows(int mouseX, int mouseY) {
        int iHovered = draggedSlider == null && !draggingScrollbar ? getRowAt(mouseX, mouseY) : -1;
        int iY = getRowsTop();
        for (int i = scroll; i < category.getItems().size() && iY + getRowHeight(i) <= getRowsBottom(); i++) {
            renderRow(category.getItems().get(i), iY, getRowHeight(i), i == iHovered, mouseX);
            iY += getRowHeight(i);
        }
    }

    private void renderRow(SmartMenu item, int top, int rowHeight, boolean hovered, int mouseX) {
        if (isSeparator(item)) {
            return;
        }

        int iMiddle = top + rowHeight / 2;
        if (isHeader(item)) {
            int iBottom = top + rowHeight - 6;
            drawText(item.getName(), getLeft(), iBottom - UtilFont.MAX_HEIGHT / 2 - 5, PanelStyle.COLOR_TITLE);
            UtilsGL.fillRect(getLeft(), iBottom, getRight(), iBottom + 1, PanelStyle.COLOR_BORDER, 0.45f);
            return;
        }
        if (item.getType() == SmartMenu.TYPE_TEXT) {
            drawText(item.getName(), getLeft(), iMiddle, PanelStyle.COLOR_INFO);
            return;
        }

        MenuControl control = item.getControl();
        boolean bEnabled = control == null || control.isEnabled();
        if (hovered && bEnabled) {
            UtilsGL.fillRect(getLeft() - PADDING / 2, top, getRight() + PADDING / 2, top + rowHeight, PanelStyle.COLOR_HOVER, 0.12f);
        }
        drawText(item.getName(), getLeft(), iMiddle, bEnabled ? PanelStyle.COLOR_TEXT : PanelStyle.COLOR_DISABLED);
        if (control != null) {
            renderControl(control, iMiddle, hovered ? mouseX : -1);
        } else if (item.getValue() != null) {
            renderBox(getRight() - CONTROL_WIDTH, iMiddle, CONTROL_WIDTH, hovered);
            drawCentered(item.getValue(), getRight() - CONTROL_WIDTH / 2, iMiddle, PanelStyle.COLOR_TITLE);
        }
    }

    /**
     * @param mouseX X of the mouse if it's on the row, or -1
     */
    private void renderControl(MenuControl control, int middle, int mouseX) {
        int iRight = getRight();
        int iLeft = iRight - CONTROL_WIDTH;
        ColorGL color = control.isEnabled() ? PanelStyle.COLOR_TITLE : PanelStyle.COLOR_DISABLED;
        ColorGL border = control.isEnabled() ? PanelStyle.COLOR_BORDER : PanelStyle.COLOR_DISABLED;

        if (control.getKind() == MenuControl.Kind.CHECKBOX) {
            renderCheckbox(iRight - CHECKBOX_SIZE, middle - CHECKBOX_SIZE / 2, control.getValue() == 1, color, border);
        } else if (control.getKind() == MenuControl.Kind.SLIDER) {
            int iEnd = iRight - VALUE_WIDTH;
            int iHandle = iLeft + Math.round((float) (iEnd - iLeft - SLIDER_HANDLE) * (control.getValue() - control.getMin()) / (control.getMax() - control.getMin()));
            UtilsGL.fillRect(iLeft, middle - 2, iEnd, middle + 2, border, 0.45f);
            UtilsGL.fillRect(iLeft, middle - 2, iHandle, middle + 2, color, 0.8f);
            UtilsGL.fillRect(iHandle, middle - 9, iHandle + SLIDER_HANDLE, middle + 9, ColorGL.BLACK, 1);
            UtilsGL.fillRect(iHandle + 1, middle - 8, iHandle + SLIDER_HANDLE - 1, middle + 8, color, 1);
            drawText(control.getText(), iRight - UtilFont.getWidth(control.getText()), middle, color);
        } else {
            boolean bPrevious = control.isEnabled() && control.getValue() > control.getMin();
            boolean bNext = control.isEnabled() && control.getValue() < control.getMax();
            int iCenter = (iLeft + iRight) / 2;
            renderBox(iLeft, middle, CONTROL_WIDTH, false);
            renderArrow(iLeft + 10, middle, false, bPrevious, mouseX >= iLeft && mouseX < iCenter);
            renderArrow(iRight - 10 - ARROW_SIZE, middle, true, bNext, mouseX >= iCenter && mouseX < iRight);
            drawCentered(control.getText(), iCenter, middle, color);
        }
    }

    private static void renderCheckbox(int left, int top, boolean checked, ColorGL color, ColorGL border) {
        UtilsGL.fillRect(left, top, left + CHECKBOX_SIZE, top + CHECKBOX_SIZE, border, 1);
        UtilsGL.fillRect(left + 1, top + 1, left + CHECKBOX_SIZE - 1, top + CHECKBOX_SIZE - 1, checked ? color : ColorGL.BLACK, checked ? 1 : 0.6f);
        if (checked) {
            // A tick, from left to right
            for (int i = 0; i < 10; i++) {
                int iY = top + (i < 4 ? 7 + i : 13 - i);
                UtilsGL.fillRect(left + 4 + i, iY, left + 5 + i, iY + 4, ColorGL.BLACK, 0.85f);
            }
        }
    }

    private static void renderBox(int left, int middle, int boxWidth, boolean hovered) {
        int iTop = middle - CONTROL_HEIGHT / 2;
        UtilsGL.fillRect(left, iTop, left + boxWidth, iTop + CONTROL_HEIGHT, PanelStyle.COLOR_BORDER, hovered ? 1 : 0.6f);
        UtilsGL.fillRect(left + 1, iTop + 1, left + boxWidth - 1, iTop + CONTROL_HEIGHT - 1, ColorGL.BLACK, 0.85f);
    }

    private static void renderArrow(int left, int middle, boolean toTheRight, boolean canBeUsed, boolean hovered) {
        ColorGL color = !canBeUsed ? PanelStyle.COLOR_DISABLED : hovered ? PanelStyle.COLOR_TEXT : PanelStyle.COLOR_TITLE;
        for (int i = 0; i < ARROW_SIZE; i++) {
            int iSize = toTheRight ? ARROW_SIZE - i : i + 1;
            UtilsGL.fillRect(left + i, middle - iSize, left + i + 1, middle + iSize, color, canBeUsed ? 1 : 0.5f);
        }
    }

    private void renderButton(int left, String text, boolean hovered, boolean warning) {
        int iTop = getButtonTop();
        int iRight = left + getButtonWidth(text);
        UtilsGL.fillRect(left, iTop, iRight, iTop + BUTTON_HEIGHT, warning ? PanelStyle.COLOR_BAD : PanelStyle.COLOR_BORDER, 1);
        UtilsGL.fillRect(left + 1, iTop + 1, iRight - 1, iTop + BUTTON_HEIGHT - 1, ColorGL.BLACK, 0.75f);
        UtilsGL.fillRect(left + 1, iTop + 1, iRight - 1, iTop + BUTTON_HEIGHT - 1, warning ? PanelStyle.COLOR_BAD : PanelStyle.COLOR_HOVER, hovered ? 0.45f : 0.2f);
        drawCentered(text, (left + iRight) / 2, iTop + BUTTON_HEIGHT / 2, PanelStyle.COLOR_TEXT);
    }

    private static int getButtonWidth(String text) {
        return Math.max(BUTTON_MIN_WIDTH, UtilFont.getWidth(text) + 2 * BUTTON_MARGIN);
    }

    private String getMainText() {
        return category.getMainButton() == null ? Messages.getString("OptionsMenu.9") : category.getMainButton().getName(); //$NON-NLS-1$
    }

    private String getOtherText() {
        SmartMenu button = category.getOtherButton();
        return button == confirming ? button.getConfirmation() : button.getName();
    }

    /**
     * @return the start of a text that is too long for its place
     */
    private static String cut(String text, int maxWidth) {
        if (UtilFont.getWidth(text) <= maxWidth) {
            return text;
        }
        String sText = text;
        while (sText.length() > 0 && UtilFont.getWidth(sText + "...") > maxWidth) { //$NON-NLS-1$
            sText = sText.substring(0, sText.length() - 1);
        }
        return sText + "..."; //$NON-NLS-1$
    }

    private void renderScrollbar(int mouseX, int mouseY) {
        if (getMaxScroll() == 0) {
            return;
        }
        int iLeft = getScrollbarLeft();
        int iHandle = getScrollbarHandle();
        int iTop = getRowsTop() + (getRowsBottom() - getRowsTop() - iHandle) * scroll / getMaxScroll();
        UtilsGL.fillRect(iLeft, getRowsTop(), iLeft + SCROLLBAR_WIDTH, getRowsBottom(), PanelStyle.COLOR_BORDER, 0.2f);
        UtilsGL.fillRect(iLeft, iTop, iLeft + SCROLLBAR_WIDTH, iTop + iHandle, PanelStyle.COLOR_HOVER, draggingScrollbar || isOnScrollbar(mouseX, mouseY) ? 1 : 0.6f);
    }

    private static void drawText(String text, int left, int middle, ColorGL color) {
        if (text.length() == 0) {
            // A function without keys
            return;
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, Game.TEXTURE_FONT_ID);
        GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        UtilsGL.glBegin(GL11.GL_QUADS);
        UtilsGL.drawString(text, left, middle - UtilFont.MAX_HEIGHT / 2, color);
        UtilsGL.glEnd();
    }

    private static void drawCentered(String text, int center, int middle, ColorGL color) {
        drawText(text, center - UtilFont.getWidth(text) / 2, middle, color);
    }

    /**
     * @return the pages of a window, which are the menus inside its menu
     */
    static ArrayList<SmartMenu> getCategories(SmartMenu root) {
        ArrayList<SmartMenu> categories = new ArrayList<SmartMenu>();
        for (SmartMenu item : root.getItems()) {
            if (item.getType() == SmartMenu.TYPE_MENU) {
                categories.add(item);
            }
        }
        return categories;
    }

    /**
     * A page with the name of its window is the only one, and doesn't need a list at its left
     */
    private boolean hasTabs() {
        return !category.getName().equals(root.getName());
    }

    private int getVisibleTabs() {
        return (y + height - getTabsTop()) / TAB_HEIGHT;
    }

    private static boolean isSeparator(SmartMenu item) {
        return item.getType() == SmartMenu.TYPE_TEXT && (item.getName() == null || item.getName().length() == 0);
    }

    private static boolean isHeader(SmartMenu item) {
        return item.getType() == SmartMenu.TYPE_TEXT && PanelStyle.soften(item.getColor()) == PanelStyle.COLOR_TITLE;
    }

    private int getRowHeight(int row) {
        SmartMenu item = category.getItems().get(row);
        if (isSeparator(item)) {
            return SEPARATOR_HEIGHT;
        }
        if (isHeader(item)) {
            return HEADER_HEIGHT;
        }
        return item.getType() == SmartMenu.TYPE_TEXT ? TEXT_HEIGHT : ROW_HEIGHT;
    }

    private int getLeft() {
        return x + (hasTabs() ? SIDEBAR_WIDTH + PADDING / 2 : 0) + PADDING;
    }

    private int getRight() {
        return x + width - 2 * PADDING;
    }

    private int getTabsTop() {
        return y + TITLE_HEIGHT + PADDING / 2;
    }

    private int getRowsTop() {
        return y + TITLE_HEIGHT + PADDING / 2;
    }

    private int getRowsBottom() {
        return y + height - FOOTER_HEIGHT;
    }

    private int getButtonTop() {
        return getRowsBottom() + (FOOTER_HEIGHT - BUTTON_HEIGHT) / 2;
    }

    private int getScrollbarLeft() {
        return x + width - PADDING / 2 - SCROLLBAR_WIDTH;
    }

    /**
     * @return the first row to show at the end of the page
     */
    private int getMaxScroll() {
        int iFree = getRowsBottom() - getRowsTop();
        int iRow = category.getItems().size();
        while (iRow > 0 && getRowHeight(iRow - 1) <= iFree) {
            iRow--;
            iFree -= getRowHeight(iRow);
        }
        return iRow;
    }

    /**
     * @return the height of the part of the scrollbar that moves
     */
    private int getScrollbarHandle() {
        int iRows = category.getItems().size();
        return Math.max(30, (getRowsBottom() - getRowsTop()) * (iRows - getMaxScroll()) / iRows);
    }

    private SmartMenu getTabAt(int mouseX, int mouseY) {
        int iVisible = Math.floorDiv(mouseY - getTabsTop(), TAB_HEIGHT);
        if (!hasTabs() || iVisible < 0 || iVisible >= getVisibleTabs()) {
            return null;
        }
        int iTab = tabScroll + iVisible;
        ArrayList<SmartMenu> categories = getCategories(root);
        boolean bInside = mouseX >= x && mouseX < x + SIDEBAR_WIDTH && iTab < categories.size();
        return bInside ? categories.get(iTab) : null;
    }

    private int getRowAt(int mouseX, int mouseY) {
        if (mouseX < getLeft() - PADDING / 2 || mouseX >= getRight() + PADDING / 2 || mouseY < getRowsTop()) {
            return -1;
        }
        int iY = getRowsTop();
        for (int i = scroll; i < category.getItems().size() && iY + getRowHeight(i) <= getRowsBottom(); i++) {
            iY += getRowHeight(i);
            if (mouseY < iY) {
                return i;
            }
        }
        return -1;
    }

    private boolean isOnClose(int mouseX, int mouseY) {
        return mouseX >= x + width - TITLE_HEIGHT && mouseX < x + width && mouseY >= y && mouseY < y + TITLE_HEIGHT;
    }

    private boolean isOnMainButton(int mouseX, int mouseY) {
        return isOnButton(mouseX, mouseY, getRight() - getButtonWidth(getMainText()), getMainText());
    }

    private boolean isOnOtherButton(int mouseX, int mouseY) {
        return category.getOtherButton() != null && isOnButton(mouseX, mouseY, getLeft(), getOtherText());
    }

    private boolean isOnButton(int mouseX, int mouseY, int left, String text) {
        return mouseX >= left && mouseX < left + getButtonWidth(text) && mouseY >= getButtonTop() && mouseY < getButtonTop() + BUTTON_HEIGHT;
    }

    private boolean isOnScrollbar(int mouseX, int mouseY) {
        return getMaxScroll() > 0 && mouseX >= getScrollbarLeft() - 3 && mouseX < x + width && mouseY >= getRowsTop() && mouseY < getRowsBottom();
    }
}
