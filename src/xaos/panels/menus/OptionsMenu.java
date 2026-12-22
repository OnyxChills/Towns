package xaos.panels.menus;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import xaos.TownsProperties;
import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.utils.LanguageData;
import xaos.utils.Messages;
import xaos.utils.Point3D;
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
     * @return the window with all the options
     */
    public static SmartMenu create(SmartMenu parent, boolean mainMenu) {
        SmartMenu options = createPage("MainMenuPanel.4", parent); //$NON-NLS-1$
        options.setWindow(true);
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
        return page;
    }

    private static SmartMenu createGame(SmartMenu parent, boolean mainMenu) {
        SmartMenu page = createPage("MainMenuPanel.19", parent); //$NON-NLS-1$

        if (mainMenu) {
            addLanguage(page);
        }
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
        return page;
    }

    private static void addLanguage(SmartMenu page) {
        ArrayList<LanguageData> alLanguages = Utils.getLanguages();
        if (alLanguages.size() < 2) {
            return;
        }
        add(page, "MainMenuPanel.14", MenuControl.choice(() -> alLanguages.size() - 1, () -> getCurrentLanguage(alLanguages), index -> { //$NON-NLS-1$
            LanguageData language = alLanguages.get(index);
            int iMod = language.mod == null || Game.getModsLoaded() == null ? -1 : Game.getModsLoaded().indexOf(language.mod);
            CommandPanel.executeCommand(CommandPanel.COMMAND_CHANGE_LANGUAGE, language.language, language.country, iMod == -1 ? null : new Point3D(iMod, 0, 0), null, 0);
        }, index -> alLanguages.get(index).name));
    }

    private static int getCurrentLanguage(ArrayList<LanguageData> alLanguages) {
        Locale locale = Locale.getDefault();
        for (int i = 0; i < alLanguages.size(); i++) {
            if (locale.getLanguage().equals(alLanguages.get(i).language) && locale.getCountry().equals(alLanguages.get(i).country)) {
                return i;
            }
        }
        return 0;
    }

    private static SmartMenu createPerformance(SmartMenu parent) {
        SmartMenu page = createPage("MainMenuPanel.8", parent); //$NON-NLS-1$
        add(page, "MainMenuPanel.63", MenuControl.slider(1, MAX_PATHFINDING_LEVEL, Game::getPathfindingCPULevel, saving(Game::setPathfindingCPULevel), Integer::toString)); //$NON-NLS-1$
        addSeparator(page);
        addInfo(page, "MainMenuPanel.59"); //$NON-NLS-1$
        addInfo(page, "MainMenuPanel.64"); //$NON-NLS-1$
        addInfo(page, "MainMenuPanel.65"); //$NON-NLS-1$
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
