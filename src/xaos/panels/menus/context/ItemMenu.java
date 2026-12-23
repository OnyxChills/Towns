package xaos.panels.menus.context;

import java.awt.Color;

import xaos.TownsProperties;
import xaos.actions.ActionManager;
import xaos.actions.ActionManagerItem;
import xaos.main.Game;
import xaos.main.World;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.Cell;
import xaos.tiles.entities.items.Container;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.tiles.terrain.Terrain;
import xaos.utils.Messages;
import xaos.utils.UtilsIniHeaders;

/**
 * Menu entries for items
 */
public final class ItemMenu {

    private ItemMenu() {
    }

	/**
	 * Fills a contextual menú refering an item of a cell
	 * 
	 * @param cell
	 * @param sm
	 */
	public static void fillMenu (Cell cell, SmartMenu sm) {
		Item item = cell.getItem ();
		if (item != null) {
			if (TownsProperties.DEBUG_MODE) {
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Operative: " + item.isOperative (), null, null, null)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Locked: " + item.isLocked (), null, null, null)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "ID: " + item.getID () + " (" + item.getIniHeader () + ")", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Num in world: " + Item.getNumItemsTotal (item.getIniHeader (), World.MAP_DEPTH - 1), null, null, null)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Num in world over restriction (" + Game.getWorld ().getRestrictHaulEquippingLevel () + "): " + Item.getNumItemsTotal (item.getIniHeader (), Game.getWorld ().getRestrictHaulEquippingLevel ()), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Num locked: " + Item.getNumItems (UtilsIniHeaders.getIntIniHeader (item.getIniHeader ()), true, World.MAP_DEPTH - 1), null, null, null)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Num locked over restriction (" + Game.getWorld ().getRestrictHaulEquippingLevel () + "): " + Item.getNumItems (UtilsIniHeaders.getIntIniHeader (item.getIniHeader ()), true, Game.getWorld ().getRestrictHaulEquippingLevel ()), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Num unlocked: " + Item.getNumItems (UtilsIniHeaders.getIntIniHeader (item.getIniHeader ()), false, World.MAP_DEPTH - 1), null, null, null)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Num unlocked over restriction (" + Game.getWorld ().getRestrictHaulEquippingLevel () + "): " + Item.getNumItems (UtilsIniHeaders.getIntIniHeader (item.getIniHeader ()), false, Game.getWorld ().getRestrictHaulEquippingLevel ()), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "age/maxAge: " + item.getAge () + " / " + item.getMaxAge (), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
			}

			ItemManagerItem imi = ItemManager.getItem (item.getIniHeader ());

			// Wall connectors (doors)
			if (imi.isDoor () && item.isOperative () && item.isLocked ()) {
				if (item.isDoorStatus (Item.FLAG_WALL_CONNECTOR_STATUS_UNLOCKED_AND_OPENED)) {
					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.5") + imi.getName (), null, CommandPanel.COMMAND_UNLOCK_CLOSE, Integer.toString (item.getID ()), null, null, Color.GREEN)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.6") + imi.getName (), null, CommandPanel.COMMAND_LOCK, Integer.toString (item.getID ()), null, null, Color.GREEN)); //$NON-NLS-1$
				} else if (item.isDoorStatus (Item.FLAG_WALL_CONNECTOR_STATUS_UNLOCKED_AND_CLOSED)) {
					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.7") + imi.getName (), null, CommandPanel.COMMAND_UNLOCK_OPEN, Integer.toString (item.getID ()), null, null, Color.GREEN)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.3") + imi.getName (), null, CommandPanel.COMMAND_LOCK, Integer.toString (item.getID ()), null, null, Color.GREEN)); //$NON-NLS-1$
				} else if (item.isDoorStatus (Item.FLAG_WALL_CONNECTOR_STATUS_LOCKED_AND_CLOSED)) {
					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.4") + imi.getName (), null, CommandPanel.COMMAND_UNLOCK_CLOSE, Integer.toString (item.getID ()), null, null, Color.GREEN)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.8") + imi.getName (), null, CommandPanel.COMMAND_UNLOCK_OPEN, Integer.toString (item.getID ()), null, null, Color.GREEN)); //$NON-NLS-1$
				}
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
			}

			// Text
			if (imi.isText ()) {
				sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.11"), null, CommandPanel.COMMAND_ITEM_TEXT_ADD, Integer.toString (item.getID ()), null, null)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.12"), null, CommandPanel.COMMAND_ITEM_TEXT_DELETE, Integer.toString (item.getID ()), null, null)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
			}

			// Actions
			if (imi.hasActions ()) {
				ActionManagerItem ami;
				for (int i = 0; i < imi.getActions ().size (); i++) {
					ami = ActionManager.getItem (imi.getActions ().get (i));
					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, ami.getName () + " " + imi.getName ().toLowerCase (), null, CommandPanel.COMMAND_CUSTOM_ACTION_DIRECT_ITEM, ami.getId (), Integer.toString (item.getID ()))); //$NON-NLS-1$
				}
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
			}

			// Build like this one
			if (imi.getBuildAction () != null) {
				ActionManagerItem ami = ActionManager.getItem (imi.getBuildAction ());
				if (ami != null) {
					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.19") + imi.getName (), null, CommandPanel.COMMAND_QUEUE_AND_PLACE, ami.getId (), null)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
				}
			}

			// Unlock
			if (item.isLocked () && imi.canBeUnlocked ()) {
				sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.18"), null, CommandPanel.COMMAND_UNLOCK, Integer.toString (item.getID ()), null)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
			}

			// Rotate
			if (imi.isCanBeRotated ()) {
				SmartMenu menuRotate = new SmartMenu (SmartMenu.TYPE_MENU, Messages.getString ("Item.13"), sm, null, null); //$NON-NLS-1$

				if (item.isFacingWest ()) {
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.14"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_NORTH))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.15"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_SOUTH))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.16"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_EAST))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, Messages.getString ("Item.17"), null, null, null, null, null, Color.GRAY)); //$NON-NLS-1$
				} else if (item.isFacingEast ()) {
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.14"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_NORTH))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.15"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_SOUTH))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, Messages.getString ("Item.16"), null, null, null, null, null, Color.GRAY)); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.17"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_WEST))); //$NON-NLS-1$
				} else if (item.isFacingNorth ()) {
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, Messages.getString ("Item.14"), null, null, null, null, null, Color.GRAY)); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.15"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_SOUTH))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.16"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_EAST))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.17"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_WEST))); //$NON-NLS-1$
				} else {
					// South
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.14"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_NORTH))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, Messages.getString ("Item.15"), null, null, null, null, null, Color.GRAY)); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.16"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_EAST))); //$NON-NLS-1$
					menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.17"), null, CommandPanel.COMMAND_ITEM_ROTATE, Integer.toString (item.getID ()), Integer.toString (Item.FACE_WEST))); //$NON-NLS-1$
				}
				menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
				menuRotate.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Terrain.8"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$

				sm.addItem (menuRotate);
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
			}

			Container container = Game.getWorld ().getContainer (item.getID ());
			if (container != null) {
				ContainerMenu.fillMenu (container, sm, imi.getName ());
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
			}
			sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Item.0") + imi.getName (), null, CommandPanel.COMMAND_DESTROY_ENTITY, null, null, cell.getCoordinates ().toPoint3D (), Color.ORANGE)); //$NON-NLS-1$
			sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
		}
	}
}
