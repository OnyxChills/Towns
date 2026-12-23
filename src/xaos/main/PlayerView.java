package xaos.main;

import xaos.campaign.TutorialTrigger;
import xaos.tasks.Task;
import xaos.tiles.entities.items.Item;

/**
 * What the player has chosen in the interface that the game rules depend on
 */
public final class PlayerView {

    /** The mouse points at the highest block under it, instead of at the current level */
    public static boolean mouse3D;
    /** Blocks are drawn low, to see what is behind them */
    public static boolean miniBlocks;
    /** Where a placed item faces, one of Item.FACE_... */
    public static int itemBuildFace = Item.FACE_WEST;
    /** Give the same order again after this one */
    public static boolean repeatTask;
    /** Page of the tutorial that is shown */
    public static int tutorialFlowIndex;

    private PlayerView() {
    }

    public static void toggle3DMouse() {
        mouse3D = !mouse3D;

        if (Game.getCurrentState() == Game.STATE_CREATING_TASK
                && Game.getCurrentTask().getState() == Task.STATE_CREATING_ENDZONE) {
            Game.deleteCurrentTask();
        }

        Game.updateTutorialFlow(TutorialTrigger.TYPE_INT_ICONHIT, TutorialTrigger.ICON_INT_3DMOUSE, null);
    }
}
