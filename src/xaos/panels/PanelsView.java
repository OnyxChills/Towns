package xaos.panels;

import xaos.data.CaravanData;
import xaos.main.Game;
import xaos.main.GameView;
import xaos.platform.Window;
import xaos.utils.ColorGL;
import xaos.utils.Point3DShort;
import xaos.utils.UtilFont;
import xaos.utils.UtilsAL;
import xaos.utils.UtilsGL;

/**
 * Shows what the game rules report on the panels, and plays the sounds
 */
public final class PanelsView implements GameView {

    @Override
    public void worldCreated() {
        MessagesPanel.initialize();
    }

    @Override
    public void showMessage(MessageType type, String text, ColorGL color, Point3DShort place, int entityID) {
        MessagesPanel.addMessage(type.ordinal(), text, color, place, entityID);
    }

    @Override
    public void playSound(String sound) {
        UtilsAL.play(sound);
    }

    @Override
    public void playSound(String sound, int level) {
        UtilsAL.play(sound, level);
    }

    @Override
    public boolean hasSound(String sound) {
        return UtilsAL.exists(sound);
    }

    @Override
    public void levelChanged(int level) {
        MiniMapPanel.setMinimapReload(level);
    }

    @Override
    public void caravanChanged(CaravanData caravan) {
        UIPanel.createTradePanelContent(caravan);
    }

    @Override
    public void caravanLeft() {
        UIPanel.deleteTradePanel();
    }

    @Override
    public void autosave(String text) {
        // Without the text the game would seem to hang
        Game.render();
        UtilsGL.begin(Game.TEXTURE_FONT_ID);
        UtilsGL.drawStringWithBorder(text, MainPanel.renderWidth / 2 - UtilFont.getWidth(text) / 2,
                MainPanel.renderHeight / 2 - UtilFont.MAX_HEIGHT / 2, ColorGL.YELLOW, ColorGL.BLACK);
        Window.showNow();

        CommandPanel.executeCommand(CommandPanel.COMMAND_SAVE, null, null, null, null, 0);
    }
}
