package xaos.panels.menus;

import java.awt.Color;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import xaos.TownsProperties;
import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.utils.Messages;
import xaos.utils.UiScale;
import xaos.utils.Utils;
import xaos.utils.UtilsAL;
import xaos.utils.UtilsGL;

/**
 * The settings, as shown in the main menu and in the menu of the Escape key
 */
public final class OptionsMenu {

    private static final int MAX_AUTOSAVE_DAYS = 10;
    private static final int MAX_VOLUME = 10;
    private static final int MAX_PATHFINDING_LEVEL = 6;

    private OptionsMenu() {
    }

    /**
     * @param mainMenu false for the menu of the Escape key, which has fewer settings
     * @return the options menu, without the way back
     */
    public static SmartMenu create(SmartMenu parent, boolean mainMenu) {
        SmartMenu options = createPage("MainMenuPanel.4", parent); //$NON-NLS-1$
        options.addItem(createGraphics(options));
        options.addItem(createAudio(options));
        options.addItem(createGame(options, mainMenu));
        options.addItem(createPerformance(options));
        return options;
    }

    public static SmartMenu createPage(String nameKey, SmartMenu parent) {
        return new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString(nameKey), parent, null, null);
    }

    public static void addSeparator(SmartMenu page) {
        page.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
    }

    public static void addBack(SmartMenu page) {
        addSeparator(page);
        page.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("MainMenuPanel.7"), null, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
    }

    /**
     * How hard the raids are. Also part of the setup of a new game
     */
    public static void addRaidDifficulty(SmartMenu page) {
        add(page, "MainMenuPanel.32", MenuControl.choice(() -> Game.SIEGE_DIFFICULTY_INSANE, Game::getSiegeDifficulty, saving(Game::setSiegeDifficulty), OptionsMenu::getRaidText)); //$NON-NLS-1$
    }

    private static SmartMenu createGraphics(SmartMenu parent) {
        SmartMenu page = createPage("MainMenuPanel.16", parent); //$NON-NLS-1$
        addCheckbox(page, "MainMenuPanel.17", UtilsGL::isFullScreen, on -> UtilsGL.toggleFullScreen()); //$NON-NLS-1$
        add(page, "MainMenuPanel.83", MenuControl.choice(UiScale::getLargestStep, UiScale::getStep, step -> { //$NON-NLS-1$
            UiScale.setStep(step);
            Game.notifyScaleChanged();
        }, UiScale::getText));
        addBack(page);
        return page;
    }

    private static SmartMenu createAudio(SmartMenu parent) {
        SmartMenu page = createPage("MainMenuPanel.13", parent); //$NON-NLS-1$
        addCheckbox(page, "MainMenuPanel.5", Game::isMusicON, OptionsMenu::setMusic); //$NON-NLS-1$
        add(page, "MainMenuPanel.56", MenuControl.slider(1, MAX_VOLUME, Game::getVolumeMusic, saving(volume -> { //$NON-NLS-1$
            Game.setVolumeMusic(volume);
            UtilsAL.setMusicVolume(volume);
        }), OptionsMenu::getVolumeText).enabledWhen(Game::isMusicON));
        addSeparator(page);
        addCheckbox(page, "MainMenuPanel.6", Game::isFXON, OptionsMenu::setFX); //$NON-NLS-1$
        add(page, "MainMenuPanel.57", MenuControl.slider(1, MAX_VOLUME, Game::getVolumeFX, saving(volume -> { //$NON-NLS-1$
            Game.setVolumeFX(volume);
            UtilsAL.setFXVolume(volume);
            UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
        }), OptionsMenu::getVolumeText).enabledWhen(Game::isFXON));
        addBack(page);
        return page;
    }

    private static SmartMenu createGame(SmartMenu parent, boolean mainMenu) {
        SmartMenu page = createPage("MainMenuPanel.19", parent); //$NON-NLS-1$

        addHeader(page, "OptionsMenu.0"); //$NON-NLS-1$
        addCheckbox(page, "MainMenuPanel.20", Game::isMouseScrollON, Game::setMouseScrollON); //$NON-NLS-1$
        add(page, "MainMenuPanel.33", MenuControl.checkbox(Game::isMouseScrollEarsON, on -> { //$NON-NLS-1$
            Game.setMouseScrollEarsON(on);
            Utils.saveOptions();
        }).enabledWhen(Game::isMouseScrollON));
        addCheckbox(page, "MainMenuPanel.72", Game::isMouse2DCubesON, Game::setMouse2DCubesON); //$NON-NLS-1$

        addSeparator(page);
        addHeader(page, "OptionsMenu.1"); //$NON-NLS-1$
        add(page, "MainMenuPanel.31", MenuControl.slider(0, MAX_AUTOSAVE_DAYS, Game::getAutosaveDays, saving(Game::setAutosaveDays), OptionsMenu::getDaysText)); //$NON-NLS-1$
        addCheckbox(page, "MainMenuPanel.28", Game::isPauseStartON, Game::setPauseStartON); //$NON-NLS-1$
        addCheckbox(page, "MainMenuPanel.66", Game::isCaravanPause, Game::setCaravanPause); //$NON-NLS-1$
        addCheckbox(page, "MainMenuPanel.36", Game::isSiegePause, Game::setSiegePause); //$NON-NLS-1$

        addSeparator(page);
        addHeader(page, "OptionsMenu.2"); //$NON-NLS-1$
        addRaidDifficulty(page);
        addCheckbox(page, "MainMenuPanel.27", Game::isDisabledItemsON, Game::setDisabledItemsON); //$NON-NLS-1$
        if (TownsProperties.GODS_ACTIVATED) {
            addCheckbox(page, "MainMenuPanel.77", Game::isDisabledGodsON, Game::setDisabledGodsON); //$NON-NLS-1$
        }
        if (mainMenu) {
            addCheckbox(page, "MainMenuPanel.62", Game::isAllowBury, on -> { //$NON-NLS-1$
                Game.setAllowBury(on);
                // The menu of a new game depends on it
                Game.getPanelMainMenu().refreshMenu();
            });
        }
        addBack(page);
        return page;
    }

    private static SmartMenu createPerformance(SmartMenu parent) {
        SmartMenu page = createPage("MainMenuPanel.8", parent); //$NON-NLS-1$
        add(page, "MainMenuPanel.63", MenuControl.slider(1, MAX_PATHFINDING_LEVEL, Game::getPathfindingCPULevel, saving(Game::setPathfindingCPULevel), Integer::toString)); //$NON-NLS-1$
        addSeparator(page);
        addInfo(page, "MainMenuPanel.59"); //$NON-NLS-1$
        addInfo(page, "MainMenuPanel.64"); //$NON-NLS-1$
        addInfo(page, "MainMenuPanel.65"); //$NON-NLS-1$
        addBack(page);
        return page;
    }

    public static void addHeader(SmartMenu page, String nameKey) {
        page.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString(nameKey), null, null, null, null, null, Color.YELLOW));
    }

    private static void addInfo(SmartMenu page, String textKey) {
        page.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString(textKey), null, null, null));
    }

    private static void addCheckbox(SmartMenu page, String nameKey, BooleanSupplier getter, Consumer<Boolean> setter) {
        add(page, nameKey, MenuControl.checkbox(getter, on -> {
            setter.accept(on);
            Utils.saveOptions();
        }));
    }

    public static void add(SmartMenu page, String nameKey, MenuControl control) {
        page.addItem(SmartMenu.createControl(Messages.getString(nameKey), control));
    }

    private static IntConsumer saving(IntConsumer setter) {
        return value -> {
            setter.accept(value);
            Utils.saveOptions();
        };
    }

    private static void setMusic(boolean on) {
        Game.setMusicON(on);
        if (on) {
            UtilsAL.initAL(Game.getVolumeMusic(), Game.getVolumeFX());
            UtilsAL.play(Game.getPanelMainMenu().isActive() ? UtilsAL.SOURCE_MUSIC_MAINMENU : UtilsAL.SOURCE_MUSIC_INGAME);
        } else {
            UtilsAL.stopMusic();
        }
    }

    private static void setFX(boolean on) {
        Game.setFXON(on);
        if (on) {
            UtilsAL.initAL(Game.getVolumeMusic(), Game.getVolumeFX());
            UtilsAL.play(UtilsAL.SOURCE_FX_CLICK);
        } else {
            UtilsAL.stopFX();
        }
    }

    private static String getVolumeText(int volume) {
        return volume * 100 / MAX_VOLUME + "%"; //$NON-NLS-1$
    }

    private static String getDaysText(int days) {
        if (days == 0) {
            return Messages.getString("Utils.8"); //$NON-NLS-1$
        }
        return days == 1 ? Messages.getString("Utils.7") : days + Messages.getString("Utils.9"); //$NON-NLS-1$ //$NON-NLS-2$
    }

    private static String getRaidText(int difficulty) {
        switch (difficulty) {
            case Game.SIEGE_DIFFICULTY_OFF:
                return Messages.getString("Utils.8"); //$NON-NLS-1$
            case Game.SIEGE_DIFFICULTY_EASY:
                return Messages.getString("Utils.11"); //$NON-NLS-1$
            case Game.SIEGE_DIFFICULTY_NORMAL:
                return Messages.getString("Utils.12"); //$NON-NLS-1$
            case Game.SIEGE_DIFFICULTY_HARD:
                return Messages.getString("Utils.14"); //$NON-NLS-1$
            case Game.SIEGE_DIFFICULTY_HARDER:
                return Messages.getString("Utils.16"); //$NON-NLS-1$
            default:
                return Messages.getString("Utils.15"); //$NON-NLS-1$
        }
    }
}
