package xaos.panels;

import java.awt.Color;
import java.io.File;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import xaos.property.PropertyFile;

import xaos.Towns;
import xaos.TownsProperties;
import xaos.campaign.CampaignData;
import xaos.campaign.CampaignManager;
import xaos.campaign.MissionData;
import xaos.main.Game;
import xaos.panels.menus.ContextMenu;
import xaos.panels.menus.MenuControl;
import xaos.panels.menus.OptionsMenu;
import xaos.panels.menus.SmartMenu;
import xaos.utils.ColorGL;
import xaos.utils.Log;
import xaos.utils.Messages;
import xaos.utils.TextureData;
import xaos.utils.UtilFont;
import xaos.utils.Utils;
import xaos.utils.UtilsGL;
import xaos.utils.UtilsKeyboard;

public final class MainMenuPanel implements Runnable {

    public static int TEXTURE_MAIN_MENU_ID;
    public static int TEXTURE_SMP_LOGO_ID;
    public static int TEXTURE_LOADING_ID;
    public static int TEXTURE_TOWNS_LOGO_ID;

    public boolean active;

    private int renderX;
    private int renderY;
    private int renderWidth;
    private int renderHeight;

    private int imageLoadingWidth;
    private int imageLoadingHeight;
    private int imageTownsLogoWidth;
    private int imageTownsLogoHeight;

    private ContextMenu menu;

    public final ColorGL COLORGL_BLACK = new ColorGL(Color.BLACK);
    public final ColorGL COLORGL_WHITE = new ColorGL(Color.WHITE);
    public final ColorGL COLORGL_RED = new ColorGL(Color.RED);

    public static float startingGame = 80f;
    public static boolean deleteLogoTexture = false;
    public static boolean loadingGame = false;
    public static boolean useBuryTemporary = true;

    /** Where the buried towns of a new game come from. The numbers after BURIED_TOWNS_LOCAL are the servers */
    private static final int BURIED_TOWNS_NONE = 0;
    private static final int BURIED_TOWNS_LOCAL = 1;
    private static int buriedTowns = BURIED_TOWNS_NONE;

    /** Name for the next new game, or null for a name that isn't used yet */
    private String newGameName;

    public static ColorGL startingGameColor;
    private String loadingText = new String();

    private boolean settingSavegameName = false;
    private int settingHotkey = 0; // Entero, 0 = cerrado, 1 = abierto y seteando la primera hotkey, 2 = abierto y seteando la segunda hotkey
    private boolean settingNewServer = false;

    private String errorToShow = null;

    public MainMenuPanel(int renderX, int renderY, int renderWidth, int renderHeight) {
        resize(renderX, renderY, renderWidth, renderHeight);

        loadMenuTexture(false);

        TextureData textureSMPLogo = UtilsGL.loadTexture(Towns.getPropertiesString(PropertyFile.PROPERTY_FILE_GRAPHICS, "SMP_LOGO_FILE"), GL11.GL_MODULATE); //$NON-NLS-1$
        if (textureSMPLogo == null) {
            Log.log(Log.LEVEL_ERROR, Messages.getString("MainMenuPanel.21"), getClass().getName()); //$NON-NLS-1$
            Game.exit();
        }
        TEXTURE_SMP_LOGO_ID = textureSMPLogo.getTextureID();

        TextureData textureLoading = UtilsGL.loadTexture(Towns.getPropertiesString(PropertyFile.PROPERTY_FILE_GRAPHICS, "LOADING_FILE"), GL11.GL_REPLACE); //$NON-NLS-1$
        if (textureLoading == null) {
            Log.log(Log.LEVEL_ERROR, Messages.getString("MainMenuPanel.24"), getClass().getName()); //$NON-NLS-1$
            Game.exit();
        }
        TEXTURE_LOADING_ID = textureLoading.getTextureID();

        imageLoadingWidth = textureLoading.getWidth();
        imageLoadingHeight = textureLoading.getHeight();

        textureLoading = UtilsGL.loadTexture(Towns.getPropertiesString(PropertyFile.PROPERTY_FILE_GRAPHICS, "TOWNS_LOGO_FILE"), GL11.GL_REPLACE); //$NON-NLS-1$ //$NON-NLS-2$
        if (textureLoading == null) {
            Log.log(Log.LEVEL_ERROR, Messages.getString("MainMenuPanel.25"), getClass().getName()); //$NON-NLS-1$
            Game.exit();
        }

        TEXTURE_TOWNS_LOGO_ID = textureLoading.getTextureID();
        imageTownsLogoWidth = textureLoading.getWidth();
        imageTownsLogoHeight = textureLoading.getHeight();

        setErrorToShow(null);
        createMenu();

        startingGame = 80;
        startingGameColor = new ColorGL(new Color(255, 255, 255));
        loadingGame = false;
        deleteLogoTexture = false;
        settingSavegameName = false;
        settingHotkey = 0;
        settingNewServer = false;
        new Thread(this).start();

        if (TownsProperties.DEBUG_MODE) {
            startingGame = 0;
        }
    }

    public void loadMenuTexture(boolean bUnload) {
        final TextureData textureMainMenu = UtilsGL.loadTexture(Towns.getPropertiesString(PropertyFile.PROPERTY_FILE_GRAPHICS, "MAINMENU_BG_FILE"), GL11.GL_REPLACE, true); //$NON-NLS-1$
        if (textureMainMenu == null) {
            Log.log(Log.LEVEL_ERROR, Messages.getString("MainMenuPanel.0"), getClass().getName()); //$NON-NLS-1$
            Game.exit();
        }
        TEXTURE_MAIN_MENU_ID = textureMainMenu.getTextureID(); //$NON-NLS-1$ //$NON-NLS-2$
    }

    public void createMenu() {
        setLoadingText(new String());
        loadingGame = false;

        SmartMenu mainMenu = new SmartMenu();
        if (getErrorToShow() != null) {
            mainMenu.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, getErrorToShow(), null, CommandPanel.COMMAND_MM_DELETE_ERROR, null, null, null, Color.RED));
            OptionsMenu.addSeparator(mainMenu);
        }

        ArrayList<CampaignData> alCampaigns = CampaignManager.getCampaigns();
        if (alCampaigns != null && alCampaigns.size() > 0) {
            for (SmartMenu missions : new SmartMenu[] { createMissionsMenu(mainMenu, alCampaigns, true), createMissionsMenu(mainMenu, alCampaigns, false) }) {
                if (missions.getItems().size() > 0) {
                    mainMenu.addItem(missions);
                }
            }
        }
        ArrayList<File> alSavegames = Utils.getSaveFiles();
        if (alSavegames != null && alSavegames.size() > 0) {
            mainMenu.addItem(createSavedGamesMenu(mainMenu, alSavegames));
        }
        OptionsMenu.addSeparator(mainMenu);

        mainMenu.addItem(createModsMenu(mainMenu));
        mainMenu.addItem(createServersMenu(mainMenu));
        OptionsMenu.addSeparator(mainMenu);

        SmartMenu options = OptionsMenu.create(mainMenu, true);
        options.addItem(createControlsMenu(options));
        mainMenu.addItem(options);
        mainMenu.addItem(createCreditsMenu(mainMenu));
        OptionsMenu.addSeparator(mainMenu);

        mainMenu.addItem(createItem(Messages.getString("MainMenuPanel.3"), CommandPanel.COMMAND_EXIT_GAME, null)); //$NON-NLS-1$

        menu = new ContextMenu();
        menu.setTop(getMenuTop());
        menu.setSmartMenu(mainMenu);
    }

    /**
     * Creates the menu again, and stays on the page that is open
     */
    public void refreshMenu() {
        ArrayList<Integer> page = getOpenPage();
        int iScroll = menu.getScroll();
        createMenu();
        openPage(page);
        menu.setScroll(iScroll);
    }

    /**
     * @return the positions to follow from the first page to the open one, or to the
     * closest page above it that can be found again
     */
    public ArrayList<Integer> getOpenPage() {
        ArrayList<Integer> page = new ArrayList<Integer>();
        SmartMenu current = menu.getSmartMenu();
        while (current.getParent() != null) {
            int iPosition = -1;
            ArrayList<SmartMenu> items = current.getParent().getItems();
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).getType() == SmartMenu.TYPE_MENU && items.get(i).getName().equals(current.getName())) {
                    iPosition = i;
                }
            }
            if (iPosition == -1) {
                page.clear();
            } else {
                page.add(0, iPosition);
            }
            current = current.getParent();
        }
        return page;
    }

    public void openPage(ArrayList<Integer> page) {
        SmartMenu current = menu.getSmartMenu();
        for (int iPosition : page) {
            if (iPosition >= current.getItems().size() || current.getItems().get(iPosition).getType() != SmartMenu.TYPE_MENU) {
                break;
            }
            current = current.getItems().get(iPosition);
        }
        menu.setSmartMenu(current);
    }

    private static SmartMenu createItem(String name, String command, String parameter) {
        return new SmartMenu(SmartMenu.TYPE_ITEM, name, null, command, parameter);
    }

    private static SmartMenu createText(String text) {
        return new SmartMenu(SmartMenu.TYPE_TEXT, text, null, null, null);
    }

    /**
     * @return a window with a single page, so without categories
     */
    private static SmartMenu createWindow(SmartMenu page) {
        SmartMenu window = createWindow(page.getName(), page.getParent());
        page.setParent(window);
        window.addItem(page);
        return window;
    }

    private static SmartMenu createWindow(String name, SmartMenu parent) {
        SmartMenu window = new SmartMenu(SmartMenu.TYPE_MENU, name, parent, null, null);
        window.setWindow(true);
        return window;
    }

    /**
     * The maps of a new game, or the tutorials
     */
    private SmartMenu createMissionsMenu(SmartMenu parent, ArrayList<CampaignData> alCampaigns, boolean bTutorial) {
        SmartMenu window = createWindow(Messages.getString(bTutorial ? "MainMenuPanel.82" : "MainMenuPanel.53"), parent); //$NON-NLS-1$ //$NON-NLS-2$
        for (CampaignData campaign : alCampaigns) {
            if (campaign.isTutorial() != bTutorial) {
                continue;
            }
            for (MissionData mission : campaign.getMissions()) {
                window.addItem(createMissionPage(window, campaign, mission));
            }
        }
        return window;
    }

    private SmartMenu createMissionPage(SmartMenu window, CampaignData campaign, MissionData mission) {
        SmartMenu page = new SmartMenu(SmartMenu.TYPE_MENU, mission.getName(), window, null, null);
        page.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, mission.getName(), null, null, null, null, null, Color.YELLOW));
        String sInfoKey = "MapInfo." + (campaign.isTutorial() ? "tutorial" : mission.getId()); //$NON-NLS-1$ //$NON-NLS-2$
        if (Messages.exists(sInfoKey)) {
            page.addItem(createText(Messages.getString(sInfoKey)));
            OptionsMenu.addSeparator(page);
        }

        SmartMenu name = createItem(Messages.getString("OptionsMenu.10"), CommandPanel.COMMAND_MM_NEWGAME_SET_SAVE_NAME, null); //$NON-NLS-1$
        name.setValue(getNewGameName());
        page.addItem(name);
        if (!campaign.isTutorial()) {
            OptionsMenu.addRaidDifficulty(page);
            page.addItem(createText(Messages.getString("OptionsMenu.15"))); //$NON-NLS-1$
            if (Game.isAllowBury()) {
                buriedTowns = Math.min(buriedTowns, Game.getServerNames().size() + BURIED_TOWNS_LOCAL);
                OptionsMenu.add(page, "OptionsMenu.3", MenuControl.choice(() -> Game.getServerNames().size() + BURIED_TOWNS_LOCAL, () -> buriedTowns, value -> buriedTowns = value, MainMenuPanel::getBuriedTownsText)); //$NON-NLS-1$
            }
        }
        page.setMainButton(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("OptionsMenu.4"), null, CommandPanel.COMMAND_MM_NEWGAME_START, campaign.getId(), mission.getId())); //$NON-NLS-1$
        return page;
    }

    private static String getBuriedTownsText(int value) {
        if (value == BURIED_TOWNS_NONE) {
            return Messages.getString("OptionsMenu.5"); //$NON-NLS-1$
        }
        return value == BURIED_TOWNS_LOCAL ? Messages.getString("OptionsMenu.6") : Game.getServerNames().get(value - BURIED_TOWNS_LOCAL - 1); //$NON-NLS-1$
    }

    /**
     * @return the server that the buried towns come from, or -1
     */
    private static int getBuriedTownsServer() {
        return buriedTowns > BURIED_TOWNS_LOCAL ? buriedTowns - BURIED_TOWNS_LOCAL - 1 : -1;
    }

    private static SmartMenu createSavedGamesMenu(SmartMenu parent, ArrayList<File> alSavegames) {
        SmartMenu window = createWindow(Messages.getString("MainMenuPanel.38"), parent); //$NON-NLS-1$
        for (File file : alSavegames) {
            String sName = Utils.removeExtension(file.getName());
            SmartMenu page = new SmartMenu(SmartMenu.TYPE_MENU, sName, window, null, null);
            page.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, sName, null, null, null, null, null, Color.YELLOW));
            page.addItem(createText(Messages.getString("OptionsMenu.11") + getDateText(file.lastModified()))); //$NON-NLS-1$
            page.setMainButton(createItem(Messages.getString("OptionsMenu.12"), CommandPanel.COMMAND_MM_CONTINUEGAME, file.getName())); //$NON-NLS-1$
            SmartMenu delete = createItem(Messages.getString("OptionsMenu.13"), CommandPanel.COMMAND_MM_DELETEGAME, file.getName()); //$NON-NLS-1$
            delete.setConfirmation(Messages.getString("OptionsMenu.14")); //$NON-NLS-1$
            page.setOtherButton(delete);
            window.addItem(page);
        }
        return window;
    }

    private static String getDateText(long lTime) {
        LocalDateTime date = LocalDateTime.ofInstant(Instant.ofEpochMilli(lTime), ZoneId.systemDefault());
        LocalDate today = LocalDate.now();
        String sDay;
        if (date.toLocalDate().equals(today)) {
            sDay = Messages.getString("MainMenuPanel.42"); //$NON-NLS-1$
        } else if (date.toLocalDate().equals(today.minusDays(1))) {
            sDay = Messages.getString("MainMenuPanel.51"); //$NON-NLS-1$
        } else {
            sDay = date.format(DateTimeFormatter.ofPattern("d MMM yyyy")); //$NON-NLS-1$
        }
        return sDay + date.format(DateTimeFormatter.ofPattern(", HH:mm")); //$NON-NLS-1$
    }

    private static SmartMenu createModsMenu(SmartMenu parent) {
        SmartMenu page = OptionsMenu.createPage("MainMenuPanel.58", parent); //$NON-NLS-1$
        ArrayList<File> alMods = Utils.getModsFolders();
        if (alMods != null && alMods.size() > 0) {
            for (File mod : alMods) {
                String sName = mod.getName();
                page.addItem(SmartMenu.createControl(sName, MenuControl.checkbox(() -> Game.isModLoaded(sName), on -> CommandPanel.executeCommand(CommandPanel.COMMAND_TOGGLE_MOD, sName, null, null, null, 0))));
            }
        } else {
            page.addItem(createText(Messages.getString("MainMenuPanel.60"))); //$NON-NLS-1$
        }
        page.setOtherButton(createItem(Messages.getString("MainMenuPanel.70"), CommandPanel.COMMAND_OPEN_FOLDER, Game.getUserFolder() + Game.getFileSeparator() + Game.MODS_FOLDER1 + Game.getFileSeparator())); //$NON-NLS-1$
        return createWindow(page);
    }

    private static SmartMenu createServersMenu(SmartMenu parent) {
        SmartMenu page = OptionsMenu.createPage("MainMenuPanel.71", parent); //$NON-NLS-1$
        ArrayList<String> alServerNames = Game.getServerNames();
        if (alServerNames.size() > 0) {
            for (int i = 0; i < alServerNames.size(); i++) {
                SmartMenu server = createItem(alServerNames.get(i), CommandPanel.COMMAND_SERVER_REMOVE, Game.getServers().get(i));
                server.setValue(Messages.getString("MainMenuPanel.73")); //$NON-NLS-1$
                page.addItem(server);
            }
        } else {
            page.addItem(createText(Messages.getString("MainMenuPanel.74"))); //$NON-NLS-1$
        }
        page.setOtherButton(createItem(Messages.getString("MainMenuPanel.75"), CommandPanel.COMMAND_SERVER_ADD, null)); //$NON-NLS-1$
        return createWindow(page);
    }

    private static SmartMenu createControlsMenu(SmartMenu parent) {
        SmartMenu page = OptionsMenu.createPage("MainMenuPanel.41", parent); //$NON-NLS-1$
        addKeys(page, "MainMenuPanel.43", UtilsKeyboard.FN_UP, UtilsKeyboard.FN_DOWN, UtilsKeyboard.FN_LEFT, UtilsKeyboard.FN_RIGHT, //$NON-NLS-1$
                UtilsKeyboard.FN_LEVEL_UP, UtilsKeyboard.FN_LEVEL_DOWN, UtilsKeyboard.FN_ZOOM_IN, UtilsKeyboard.FN_ZOOM_OUT);
        addKeys(page, "MainMenuPanel.44", UtilsKeyboard.FN_SHOW_MISSION, UtilsKeyboard.FN_SHOW_STOCK, UtilsKeyboard.FN_SHOW_PRIORITIES, UtilsKeyboard.FN_SHOW_TRADE); //$NON-NLS-1$
        addKeys(page, "MainMenuPanel.45", UtilsKeyboard.FN_NEXT_CITIZEN, UtilsKeyboard.FN_PREVIOUS_CITIZEN, UtilsKeyboard.FN_NEXT_SOLDIER, //$NON-NLS-1$
                UtilsKeyboard.FN_PREVIOUS_SOLDIER, UtilsKeyboard.FN_NEXT_HERO, UtilsKeyboard.FN_PREVIOUS_HERO);
        addKeys(page, "MainMenuPanel.61", UtilsKeyboard.FN_BOT_1, UtilsKeyboard.FN_BOT_2, UtilsKeyboard.FN_BOT_3, UtilsKeyboard.FN_BOT_4, UtilsKeyboard.FN_BOT_5, //$NON-NLS-1$
                UtilsKeyboard.FN_BOT_6, UtilsKeyboard.FN_BOT_7, UtilsKeyboard.FN_BOT_8, UtilsKeyboard.FN_BOT_9, UtilsKeyboard.FN_BOT_10);
        addKeys(page, "MainMenuPanel.46", UtilsKeyboard.FN_PAUSE, UtilsKeyboard.FN_SPEED_UP, UtilsKeyboard.FN_SPEED_DOWN, UtilsKeyboard.FN_TOGGLE_FULLSCREEN, //$NON-NLS-1$
                UtilsKeyboard.FN_TOGGLE_FLAT_MOUSE, UtilsKeyboard.FN_TOGGLE_3D_MOUSE, UtilsKeyboard.FN_TOGGLE_GRID, UtilsKeyboard.FN_TOGGLE_MINIBLOCKS,
                UtilsKeyboard.FN_TOGGLE_HIDE_UI, UtilsKeyboard.FN_TOGGLE_ITEM_BUILD_FACE, UtilsKeyboard.FN_SCREENSHOT);
        return page;
    }

    private static void addKeys(SmartMenu page, String nameKey, int... functions) {
        OptionsMenu.addHeader(page, nameKey);
        for (int iFN : functions) {
            SmartMenu item = createItem(UtilsKeyboard.getFNHumanString(iFN), CommandPanel.COMMAND_CHANGE_HOTKEY, Integer.toString(iFN));
            item.setValue(UtilsKeyboard.getKeyNames(iFN));
            page.addItem(item);
        }
        OptionsMenu.addSeparator(page);
    }

    private static SmartMenu createCreditsMenu(SmartMenu parent) {
        SmartMenu page = OptionsMenu.createPage("MainMenuPanel.34", parent); //$NON-NLS-1$
        addCredit(page, "MainMenuPanel.35", "Xavi 'supermalparit' Canal"); //$NON-NLS-1$ //$NON-NLS-2$
        addCredit(page, "MainMenuPanel.37", "Ben 'burningpet' Palgi"); //$NON-NLS-1$ //$NON-NLS-2$
        addCredit(page, "MainMenuPanel.39", "Sam 'Evilpooley' Poole"); //$NON-NLS-1$ //$NON-NLS-2$
        addCredit(page, "MainMenuPanel.78", "Florian 'Moebius' Frankenberger"); //$NON-NLS-1$ //$NON-NLS-2$
        return createWindow(page);
    }

    private static void addCredit(SmartMenu page, String roleKey, String name) {
        OptionsMenu.addHeader(page, roleKey);
        page.addItem(createText(name));
        OptionsMenu.addSeparator(page);
    }

    /**
     * The menu goes below the logo, which ends just above the middle
     */
    private int getMenuTop() {
        return (renderHeight - renderY) / 2 + 10;
    }

    public boolean isSettingSavegameName() {
        return settingSavegameName;
    }

    public void setSettingSavegameName(boolean settingSavegameName) {
        this.settingSavegameName = settingSavegameName;
        if (settingSavegameName) {
            new TypingPanel(Messages.getString("OptionsMenu.10"), new String(), TypingPanel.TYPE_SAVEGAME_NAME, 0); //$NON-NLS-1$
            TypingPanel.setNewText(getNewGameName());
        }
    }

    private void setNewGameName(String sName) {
        newGameName = sName;
        setSettingSavegameName(false);
        refreshMenu();
    }

    private String getNewGameName() {
        return newGameName == null || Utils.existsSavegame(newGameName) ? getFreeSavegameName() : newGameName;
    }

    /**
     * @return a name for a new game, such as "Town 2"
     */
    private static String getFreeSavegameName() {
        int iNumber = 1;
        while (Utils.existsSavegame(Messages.getString("OptionsMenu.7") + iNumber)) { //$NON-NLS-1$
            iNumber++;
        }
        return Messages.getString("OptionsMenu.7") + iNumber; //$NON-NLS-1$
    }

    public boolean isSettingHotkey() {
        return settingHotkey != 0;
    }

    public void setSettingHotkey(boolean settingHotkey, int iFN) {
        if (settingHotkey) {
            this.settingHotkey = 1;
            new TypingPanel(Messages.getString("MainMenuPanel.48") + UtilsKeyboard.getFNHumanString(iFN) + ((UtilsKeyboard.getKey(iFN, 0) == Keyboard.KEY_NONE) ? "" : Messages.getString("MainMenuPanel.50") + Keyboard.getKeyName(UtilsKeyboard.getKey(iFN, 0)) + ")"), Messages.getString("OptionsMenu.8"), TypingPanel.TYPE_REDEFINE_KEYS, iFN); //$NON-NLS-1$ //$NON-NLS-5$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
        } else {
            this.settingHotkey = 0;
            // El panel se cierra, cambiamos los textos de todos los menus COMMAND_CHANGE_HOTKEY
            checkChangeHotkeyMenusText(menu.getSmartMenu());
        }
    }

    public void setSettingNewServer(boolean bSettingNewServer) {
        this.settingNewServer = bSettingNewServer;

        if (bSettingNewServer) {
            new TypingPanel(Messages.getString("MainMenuPanel.76"), new String(), TypingPanel.TYPE_ADD_SERVER, 0); //$NON-NLS-1$
        }
    }

    public boolean isSettingNewServer() {
        return settingNewServer;
    }

    /**
     * Cambia los textos de todos los menus COMMAND_CHANGE_HOTKEY Se llama
     * después deredifinir alguna tecla.
     *
     */
    private void checkChangeHotkeyMenusText(SmartMenu sm) {
        if (sm.getType() == SmartMenu.TYPE_MENU) {
            for (int i = 0; i < sm.getItems().size(); i++) {
                checkChangeHotkeyMenusText(sm.getItems().get(i));
            }
        } else if (sm.getType() == SmartMenu.TYPE_ITEM && sm.getCommand() != null && sm.getCommand().equals(CommandPanel.COMMAND_CHANGE_HOTKEY)) {
            // Bingo, cambiamos el texto
            int iFN = Integer.parseInt(sm.getParameter());
            sm.setValue(UtilsKeyboard.getKeyNames(iFN));
        }
    }

    public void render() {
        GL11.glColor4f(1, 1, 1, 1);

        int iMaxSize = renderWidth;
        if (renderHeight > iMaxSize) {
            iMaxSize = renderHeight;
        }
        if (iMaxSize % 2 != 0) {
            iMaxSize++;
        }
        iMaxSize /= 2;

        int centerX = (renderWidth - renderX) / 2;
        int centerY = (renderHeight - renderY) / 2;

        if (startingGame > 0) {
            // Pintamos el logo
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, TEXTURE_SMP_LOGO_ID);
            GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
            UtilsGL.glBegin(GL11.GL_QUADS);
            UtilsGL.drawTexture(centerX - iMaxSize, centerY - iMaxSize, centerX + iMaxSize, centerY + iMaxSize, 0, 0, 1, 1, startingGameColor);
            UtilsGL.glEnd();
            return;
        } else {
            if (deleteLogoTexture) {
                deleteLogoTexture = false;

                // Descargamos el logo de la memoria
                GL11.glDeleteTextures(TEXTURE_SMP_LOGO_ID);
            }
        }

        // Pintamos el fondo
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, TEXTURE_MAIN_MENU_ID);
        GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_REPLACE);
        UtilsGL.glBegin(GL11.GL_QUADS);
        UtilsGL.drawTexture(centerX - iMaxSize, centerY - iMaxSize, centerX + iMaxSize, centerY + iMaxSize, 0, 0, 1, 1);
        UtilsGL.glEnd();

        // Pintamos el logo Towns
        if (!menu.isWindow() || loadingGame) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, TEXTURE_TOWNS_LOGO_ID);
            GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_REPLACE);
            UtilsGL.glBegin(GL11.GL_QUADS);
            UtilsGL.drawTexture(centerX - imageTownsLogoWidth / 2, centerY - 10 - imageTownsLogoHeight, centerX + imageTownsLogoWidth / 2, centerY - 10, 0, 0, 1, 1);
            UtilsGL.glEnd();
        }

        boolean bTextureFontLoaded = false;
        if (loadingGame) {
            // Pintamos el loading
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, TEXTURE_LOADING_ID);
            GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_REPLACE);
            UtilsGL.glBegin(GL11.GL_QUADS);
            UtilsGL.drawTexture(centerX - imageLoadingWidth / 2, centerY + 10, centerX + imageLoadingWidth / 2, centerY + 10 + imageLoadingHeight, 0, 0, 1, 1);
            UtilsGL.glEnd();

            // Si hay texto de loading lo pintamos también
            String sLoadingText = getLoadingText();
            if (sLoadingText.length() > 0) {
                bTextureFontLoaded = true;
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, Game.TEXTURE_FONT_ID);
                GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);

                UtilsGL.glBegin(GL11.GL_QUADS);
                UtilsGL.drawStringWithBorder(sLoadingText, centerX - (UtilFont.getWidth(sLoadingText) / 2), centerY + 20 + imageLoadingHeight, COLORGL_WHITE, COLORGL_BLACK);
                UtilsGL.glEnd();
            }
        }

        // Versión del juego abajo a la derecha
        if (!bTextureFontLoaded) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, Game.TEXTURE_FONT_ID);
            GL11.glTexEnvf(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        }
        UtilsGL.glBegin(GL11.GL_QUADS);
        String sVersion = TownsProperties.GAME_VERSION;
        if (TownsProperties.DEMO_VERSION) {
            sVersion += " (demo)"; //$NON-NLS-1$
        }
        UtilsGL.drawStringWithBorder(sVersion, renderX + renderWidth - UtilFont.getWidth(sVersion) - 10, renderY + renderHeight - UtilFont.MAX_HEIGHT - 10, COLORGL_WHITE, COLORGL_BLACK);

        // Texto a la izquierda
        if (TownsProperties.DEMO_VERSION) {
            UtilsGL.drawStringWithBorder(Messages.getString("MainMenuPanel.23"), 11, renderY + renderHeight - UtilFont.MAX_HEIGHT - 10, COLORGL_WHITE, COLORGL_BLACK); //$NON-NLS-1$
        }
        UtilsGL.glEnd();

        if (!loadingGame && !isSettingSavegameName() && !isSettingHotkey() && !isSettingNewServer()) {
            // Pintamos el menú
            menu.render();
        }

        if (isSettingSavegameName() || isSettingHotkey() || isSettingNewServer()) {
            TypingPanel.render();
        }
    }

    /**
     * Método que se llama cuando pulse con el ratón.
     *
     * @param x Coordenada X
     * @param y Coordenada Y
     */
    public void mousePressed(int x, int y, int mouseButton) {
        if (startingGame > 0) {
            startingGame = 0;
        } else {
            if (mouseButton == 0) {
                if (isSettingSavegameName()) {
                    // Ha pulsado en algún sitio mientras el panel de savegame name está abierto
                    int iMousePanel = TypingPanel.whereIsMouse(x, y);
                    if (iMousePanel == UIPanel.MOUSE_TYPING_PANEL_CLOSE) {
                        // Cerramos
                        setSettingSavegameName(false);
                    } else if (iMousePanel == UIPanel.MOUSE_TYPING_PANEL_CONFIRM) {
                        if (TypingPanel.getNewText() != null && TypingPanel.getNewText().length() > 0) {
                            if (!Utils.existsSavegame(TypingPanel.getNewText())) { // Sólo si no existe en disco previamente
                                setNewGameName(TypingPanel.getNewText());
                            }
                        }
                    }
                } else if (isSettingHotkey()) {
                    // Ha pulsado en algún sitio mientras el panel de hotkeys está abierto
                    int iMousePanel = TypingPanel.whereIsMouse(x, y);
                    if (iMousePanel == UIPanel.MOUSE_TYPING_PANEL_CLOSE) {
                        // Cerramos
                        setSettingHotkey(false, 0);
                    }
                } else if (isSettingNewServer()) {
                    // Ha pulsado en algún sitio mientras el panel de new server está abierto
                    int iMousePanel = TypingPanel.whereIsMouse(x, y);
                    if (iMousePanel == UIPanel.MOUSE_TYPING_PANEL_CLOSE) {
                        // Cerramos
                        setSettingNewServer(false);
                    } else if (iMousePanel == UIPanel.MOUSE_TYPING_PANEL_CONFIRM) {
                        if (TypingPanel.getNewText() != null && TypingPanel.getNewText().length() > 0) {
                            // Confirmamos
                            Game.addServer(TypingPanel.getNewText());
                            Utils.saveOptions();

                            setSettingNewServer(false);
                            refreshMenu();
                        }
                    }
                } else if (!loadingGame) {
                    menu.mousePressed(x - menu.getX(), y - menu.getY());
                }
            }
        }
    }

    /**
     * Método llamado al pulsar una tecla cuando estamos en el main menu
     *
     * @param iKey
     */
    public void keyPressed(int iKey) {
        if (isSettingSavegameName()) {
            if (TypingPanel.keyPressed(iKey)) {
                // Ya ha acabado (o ha pulsado ESC)
                if (TypingPanel.getNewText() != null && TypingPanel.getNewText().length() > 0) {
                    // Todo ok, toca empezar la partida (sólo si la partida no existe previamente en disco)
                    if (!Utils.existsSavegame(TypingPanel.getNewText())) {
                        setNewGameName(TypingPanel.getNewText());
                    }
                } else {
                    setSettingSavegameName(false);
                }
            }
        } else if (isSettingHotkey()) {
            if (TypingPanel.keyPressed(iKey)) {
                // Ya ha acabado (o ha pulsado ESC)
                if (TypingPanel.getNewText() != null && TypingPanel.getNewText().length() > 0) {
                    // Key pulsada, la seteamos y saltamos a la siguiente (si hace falta)
                    if (settingHotkey == 1) {
                        UtilsKeyboard.redefineKey(0, TypingPanel.TYPING_PARAMETER, Integer.parseInt(TypingPanel.getNewText()));
                        settingHotkey = 2;
                        TypingPanel.setTitle(Messages.getString("MainMenuPanel.52") + UtilsKeyboard.getFNHumanString(TypingPanel.TYPING_PARAMETER) + ((UtilsKeyboard.getKey(TypingPanel.TYPING_PARAMETER, 0) == Keyboard.KEY_NONE) ? "" : Messages.getString("MainMenuPanel.50") + Keyboard.getKeyName(UtilsKeyboard.getKey(TypingPanel.TYPING_PARAMETER, 1)) + ")")); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
                        TypingPanel.setNewText(new String());
                    } else {
                        // Key 2
                        UtilsKeyboard.redefineKey(1, TypingPanel.TYPING_PARAMETER, Integer.parseInt(TypingPanel.getNewText()));
                        setSettingHotkey(false, 0);
                    }
                } else {
                    // Ha pulsado ESC, borramos hotkeys
                    if (settingHotkey == 1) {
                        UtilsKeyboard.redefineKey(0, TypingPanel.TYPING_PARAMETER, Keyboard.KEY_NONE);
                        UtilsKeyboard.redefineKey(1, TypingPanel.TYPING_PARAMETER, Keyboard.KEY_NONE);
                    } else {
                        // Key 2
                        UtilsKeyboard.redefineKey(1, TypingPanel.TYPING_PARAMETER, Keyboard.KEY_NONE);
                    }

                    setSettingHotkey(false, 0);
                }
            }
        } else if (isSettingNewServer()) {
            if (TypingPanel.keyPressed(iKey)) {
                // Ya ha acabado (o ha pulsado ESC)
                if (TypingPanel.getNewText() != null && TypingPanel.getNewText().length() > 0) {
                    Game.addServer(TypingPanel.getNewText());
                    Utils.saveOptions();

                    refreshMenu();
                }

                setSettingNewServer(false);
            }
        } else if (iKey == Keyboard.KEY_ESCAPE && startingGame <= 0 && !loadingGame) {
            menu.goBack();
        }
    }

    public void startGame(String sCampaignID, String sMissionID) {
        String sName = getNewGameName();
        newGameName = null;
        useBuryTemporary = buriedTowns != BURIED_TOWNS_NONE;
        Game.setServerToUse(getBuriedTownsServer());
        CommandPanel.executeCommand(CommandPanel.COMMAND_MM_NEWGAME, sCampaignID, sMissionID, null, null, 0);
        Game.setSavegameName(sName);
        useBuryTemporary = true;
    }

    public void mouseWheel(int iWheel) {
        if (!loadingGame && !isSettingSavegameName() && !isSettingHotkey() && !isSettingNewServer()) {
            menu.mouseWheel(iWheel);
        }
    }

    public void setActive(boolean bActive) {
        if (bActive) {
            createMenu();
        }
        active = bActive;
    }

    public void setLoadingText(String sLoadingText) {
        loadingText = sLoadingText;
        if (sLoadingText.length() > 0) {
            if (isActive()) {
                Game.getPanelMainMenu().render();
                // Updateamos la pantalla / ventana
                Display.update();
                Display.sync(Game.FPS_MAINMENU); // Para "capear" a 30 fps
                GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_ACCUM_BUFFER_BIT | GL11.GL_STENCIL_BUFFER_BIT);
            }
        }
    }

    public String getLoadingText() {
        return loadingText;
    }

    public boolean isActive() {
        return active;
    }

    public void resize(int renderX, int renderY, int renderWidth, int renderHeight) {
        this.renderX = renderX;
        this.renderY = renderY;
        this.renderWidth = renderWidth;
        this.renderHeight = renderHeight;

        if (menu != null) {
            menu.setTop(getMenuTop());
            menu.resize();
        }
    }

    public void run() {
        // Starting
        while (startingGame > 0) {
            try {
                startingGame--;
                Thread.sleep(48);
            } catch (Exception e) {
            }

            if (startingGame < 25) {
                startingGameColor.r = ((startingGame - 5) * 5f) / 100f;
                startingGameColor.g = ((startingGame - 5) * 5f) / 100f;
                startingGameColor.b = ((startingGame - 5) * 5f) / 100f;
            }
        }

        startingGame = 0;
        deleteLogoTexture = true;
    }

    /**
     * @param errorToShow the errorToShow to set
     */
    public void setErrorToShow(String errorToShow) {
        this.errorToShow = errorToShow;
    }

    /**
     * @return the errorToShow
     */
    public String getErrorToShow() {
        return errorToShow;
    }
}
