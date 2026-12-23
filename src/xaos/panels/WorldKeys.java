package xaos.panels;

import java.util.ArrayList;

import xaos.campaign.TutorialTrigger;
import xaos.main.Game;
import xaos.main.World;
import xaos.panels.menus.SmartMenu;
import xaos.platform.Keys;
import xaos.utils.UtilsKeyboard;

/**
 * What the keys do while a town is shown
 */
public final class WorldKeys {

    private WorldKeys() {
    }

    /**
     * Moves the view while the keys for it are held down
     */
    public static void checkHeldKeys() {
        if (UIPanel.typingPanel != null) {
            return;
        }

        if (Game.isPauseMenuOpen()) {
            // The map stays where it is behind the menu
        } else if (UtilsKeyboard.isFNKeyDown(UtilsKeyboard.FN_UP)) {
            keyPressed(Keys.NONE, UtilsKeyboard.FN_UP);
        } else if (UtilsKeyboard.isFNKeyDown(UtilsKeyboard.FN_DOWN)) {
            keyPressed(Keys.NONE, UtilsKeyboard.FN_DOWN);
        }

        if (UtilsKeyboard.isFNKeyDown(UtilsKeyboard.FN_LEFT)) {
            keyPressed(Keys.NONE, UtilsKeyboard.FN_LEFT);
        } else if (UtilsKeyboard.isFNKeyDown(UtilsKeyboard.FN_RIGHT)) {
            keyPressed(Keys.NONE, UtilsKeyboard.FN_RIGHT);
        }
    }

    /**
     * @param key one of Keys, or Keys.NONE
     * @param fn the function of the key, one of UtilsKeyboard.FN_...
     */
    public static void keyPressed(int key, int fn) {
        if (fn == UtilsKeyboard.FN_UP || fn == UtilsKeyboard.FN_DOWN || fn == UtilsKeyboard.FN_LEFT || fn == UtilsKeyboard.FN_RIGHT) {
            // The view of the map
            World world = Game.getWorld();
            int y = world.getView().y;
            int x = world.getView().x;
            if (fn == UtilsKeyboard.FN_UP) {
                y--;
                x++;
            } else if (fn == UtilsKeyboard.FN_DOWN) {
                y++;
                x--;
            } else if (fn == UtilsKeyboard.FN_LEFT) {
                y--;
                x--;
            } else {
                // Right
                y++;
                x++;
            }

            if (x >= 0 && y >= 0 && x < World.MAP_WIDTH && y < World.MAP_HEIGHT) {
                world.setView(x, y);

                // Tutorial flow
                if (fn == UtilsKeyboard.FN_UP) {
                    Game.updateTutorialFlow(TutorialTrigger.TYPE_INT_WASD, TutorialTrigger.WASD_UP, null);
                } else if (fn == UtilsKeyboard.FN_DOWN) {
                    Game.updateTutorialFlow(TutorialTrigger.TYPE_INT_WASD, TutorialTrigger.WASD_DOWN, null);
                } else if (fn == UtilsKeyboard.FN_LEFT) {
                    Game.updateTutorialFlow(TutorialTrigger.TYPE_INT_WASD, TutorialTrigger.WASD_LEFT, null);
                } else {
                    Game.updateTutorialFlow(TutorialTrigger.TYPE_INT_WASD, TutorialTrigger.WASD_RIGHT, null);
                }
            }
        } else if (fn == UtilsKeyboard.FN_PAUSE) {
            Game.togglePause(true);

            // Tutorial flow
            Game.updateTutorialFlow(TutorialTrigger.TYPE_INT_ICONHIT, TutorialTrigger.ICON_INT_PAUSE, null);
        } else if (key == Keys.ESCAPE) {
            if (Game.getCurrentState() == Game.STATE_CREATING_TASK) {
                Game.deleteCurrentTask();
            } else if (Game.getCurrentState() == Game.STATE_SHOWING_CONTEXT_MENU) {
                Game.deleteCurrentContextMenu();
            } else {
                if (!UIPanel.keyPressed(key)) {
                    if (Game.getCurrentState() == Game.STATE_NO_STATE) {
                        // Menu
                        CommandPanel.executeCommand(CommandPanel.COMMAND_BACK, null, null, null, null, 0);
                    }
                }
            }
        } else if (fn == UtilsKeyboard.FN_LEVEL_UP) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_LEVEL_UP, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_LEVEL_DOWN) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_LEVEL_DOWN, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_NEXT_CITIZEN) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_NEXT_CITIZEN, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_PREVIOUS_CITIZEN) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_PREVIOUS_CITIZEN, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_NEXT_SOLDIER) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_NEXT_SOLDIER, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_PREVIOUS_SOLDIER) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_PREVIOUS_SOLDIER, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_NEXT_HERO) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_NEXT_HERO, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_PREVIOUS_HERO) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_PREVIOUS_HERO, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_TOGGLE_MINIBLOCKS) {
            CommandPanel.executeCommand(CommandPanel.COMMAND_MINIBLOCKS, null, null, null, null, 0);
        } else if (fn == UtilsKeyboard.FN_BOT_1) {
            executeBottomMenu(1);
        } else if (fn == UtilsKeyboard.FN_BOT_2) {
            executeBottomMenu(2);
        } else if (fn == UtilsKeyboard.FN_BOT_3) {
            executeBottomMenu(3);
        } else if (fn == UtilsKeyboard.FN_BOT_4) {
            executeBottomMenu(4);
        } else if (fn == UtilsKeyboard.FN_BOT_5) {
            executeBottomMenu(5);
        } else if (fn == UtilsKeyboard.FN_BOT_6) {
            executeBottomMenu(6);
        } else if (fn == UtilsKeyboard.FN_BOT_7) {
            executeBottomMenu(7);
        } else if (fn == UtilsKeyboard.FN_BOT_8) {
            executeBottomMenu(8);
        } else if (fn == UtilsKeyboard.FN_BOT_9) {
            executeBottomMenu(9);
        } else if (fn == UtilsKeyboard.FN_BOT_10) {
            executeBottomMenu(10);
        }
    }

    private static void executeBottomMenu(int iIndex) {
        SmartMenu smMenu = Game.getPanelUI().getCurrentMenu();
        if (smMenu != null) {
            ArrayList<SmartMenu> smItems = smMenu.getItems();
            if (smItems != null && smItems.size() >= iIndex) {
                SmartMenu smItem = smItems.get(iIndex - 1);
                CommandPanel.executeCommand(smItem.getCommand(), smItem.getParameter(), smItem.getParameter2(), smItem.getDirectCoordinates(), smItem.getIcon(), smItem.getIconType());
            }
        }
    }
}
