package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.data.Type;
import xaos.data.Types;
import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.stockpiles.StockpileTempData;
import xaos.tiles.entities.items.Container;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.utils.Messages;

/**
 * Menu entries for containers
 */
public final class ContainerMenu {

    private ContainerMenu() {
    }

	/**
	 * Fills a contextual menu with the container options
	 * 
	 * @param cell
	 * @param sm
	 */
	public static void fillMenu (Container container, SmartMenu sm, String sItemName) {
		sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Container.2") + sItemName, null, CommandPanel.COMMAND_CONTAINER_MANAGE, Integer.toString (container.getItemID ()), null, null, Color.GREEN)); //$NON-NLS-1$

		// Information about lock/unlock status
		if (container.isLockedToCopy ()) {
			sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "(" + Messages.getString ("Stockpile.2") + ")", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		} else {
			sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "(" + Messages.getString ("Stockpile.9") + ")", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		}
	}

	public static SmartMenu createContainerMenu (int iContainerID) {
		Container container = Game.getWorld ().getContainer (iContainerID);

		if (container == null || container.getType () == null) {
			return null;
		}

		String sContainerID = Integer.toString (container.getItemID ());
		SmartMenu smContainerMenu = new SmartMenu (SmartMenu.TYPE_MENU, Messages.getString ("Container.2"), null, null, sContainerID); //$NON-NLS-1$

		// Añadimos el enable todo/disable todo
		SmartMenu smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Container.3"), null, CommandPanel.COMMAND_CONTAINER_ENABLE_ALL, Integer.toString (iContainerID), null, null, Color.GREEN); //$NON-NLS-1$
		smAux.setIcon ("iconenableall"); //$NON-NLS-1$
		smContainerMenu.addItem (smAux);
		smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Container.4"), null, CommandPanel.COMMAND_CONTAINER_DISABLE_ALL, Integer.toString (iContainerID), null, null, Color.ORANGE); //$NON-NLS-1$
		smAux.setIcon ("icondisableall"); //$NON-NLS-1$
		smContainerMenu.addItem (smAux);

		// Añadimos 1 linea por cada objeto del tipo de container (para poner/quitar)
		Type fullType = Types.getType (container.getType ().getID ());

		ItemManagerItem imi;
		String sItemType;
		StockpileTempData elementsWithoutSubtype = new StockpileTempData ();
		ArrayList<String> alElementsWithSubtypeName = new ArrayList<String> ();
		ArrayList<StockpileTempData> alElementsWithSubtype = new ArrayList<StockpileTempData> ();

		// Parseamos todo
		for (int i = 0; i < fullType.getElements ().size (); i++) {
			sItemType = ItemManager.getItem (fullType.getElements ().get (i)).getType ();

			// Miramos si es subtipo
			int iIndex = sItemType.indexOf ('.');
			if (iIndex != -1) {
				// Tiene subtipo
				int iIndexSubtype = alElementsWithSubtypeName.indexOf (sItemType);
				if (iIndexSubtype != -1) {
					// Ya existente, metemos el objeto
					alElementsWithSubtype.get (iIndexSubtype).addElement (fullType.getElements ().get (i), container.getType ().contains (fullType.getElements ().get (i)));
				} else {
					// No existe, subtipo nuevo
					StockpileTempData sptd = new StockpileTempData ();
					sptd.addElement (fullType.getElements ().get (i), container.getType ().contains (fullType.getElements ().get (i)));

					alElementsWithSubtypeName.add (sItemType);
					alElementsWithSubtype.add (sptd);
				}
			} else {
				// No tiene
				elementsWithoutSubtype.addElement (fullType.getElements ().get (i), container.getType ().contains (fullType.getElements ().get (i)));
			}
		}

		// Todo parseado, creamos los menues
		String sItemName;
		for (int i = 0; i < alElementsWithSubtypeName.size (); i++) {
			SmartMenu smSubMenu = new SmartMenu (SmartMenu.TYPE_MENU, Type.getTypeName (alElementsWithSubtypeName.get (i)), smContainerMenu, null, sContainerID);
			if (Type.getIcon (alElementsWithSubtypeName.get (i)) != null) {
				smSubMenu.setIcon (Type.getIcon (alElementsWithSubtypeName.get (i)));
			}

			// Añadimos el enable todo/disable todo
			smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Container.3"), null, CommandPanel.COMMAND_CONTAINER_ENABLE_ALL, Integer.toString (iContainerID), alElementsWithSubtypeName.get (i), null, Color.GREEN); //$NON-NLS-1$
			smAux.setIcon ("iconenableall"); //$NON-NLS-1$
			smSubMenu.addItem (smAux);
			smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Container.4"), null, CommandPanel.COMMAND_CONTAINER_DISABLE_ALL, Integer.toString (iContainerID), alElementsWithSubtypeName.get (i), null, Color.ORANGE); //$NON-NLS-1$
			smAux.setIcon ("icondisableall"); //$NON-NLS-1$
			smSubMenu.addItem (smAux);

			ArrayList<String> alElements = alElementsWithSubtype.get (i).getAlElements ();
			ArrayList<Boolean> alElementsStatus = alElementsWithSubtype.get (i).getAlElementsStatus ();
			for (int j = 0; j < alElements.size (); j++) {
				imi = ItemManager.getItem (alElements.get (j));
				if (imi != null && !imi.isContainer () && imi.isStackable ()) {
					sItemName = imi.getName ();
					if (alElementsStatus.get (j).booleanValue ()) {
						smAux = new SmartMenu (SmartMenu.TYPE_ITEM, sItemName, null, CommandPanel.COMMAND_CONTAINER_DISABLE_ITEM, Integer.toString (iContainerID), alElements.get (j), null, Color.GREEN);
						smAux.setIcon (imi.getIniHeader ());
						smSubMenu.addItem (smAux);
					} else {
						smAux = new SmartMenu (SmartMenu.TYPE_ITEM, sItemName, null, CommandPanel.COMMAND_CONTAINER_ENABLE_ITEM, Integer.toString (iContainerID), alElements.get (j), null, Color.ORANGE);
						smAux.setIcon (imi.getIniHeader ());
						smSubMenu.addItem (smAux);
					}
				}
			}

			smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Building.4"), smContainerMenu, CommandPanel.COMMAND_BACK, null); //$NON-NLS-1$
			smAux.setIcon ("ui_back"); //$NON-NLS-1$
			smSubMenu.addItem (smAux);

			smContainerMenu.addItem (smSubMenu);
		}

		// Ahora los items sin tipo
		for (int j = 0; j < elementsWithoutSubtype.getAlElements ().size (); j++) {
			imi = ItemManager.getItem (elementsWithoutSubtype.getAlElements ().get (j));
			if (imi != null && !imi.isContainer () && imi.isStackable ()) {
				sItemName = imi.getName ();
				if (elementsWithoutSubtype.getAlElementsStatus ().get (j).booleanValue ()) {
					smAux = new SmartMenu (SmartMenu.TYPE_ITEM, sItemName, null, CommandPanel.COMMAND_CONTAINER_DISABLE_ITEM, Integer.toString (iContainerID), elementsWithoutSubtype.getAlElements ().get (j), null, Color.GREEN);
					smAux.setIcon (imi.getIniHeader ());
					smContainerMenu.addItem (smAux);
				} else {
					smAux = new SmartMenu (SmartMenu.TYPE_ITEM, sItemName, null, CommandPanel.COMMAND_CONTAINER_ENABLE_ITEM, Integer.toString (iContainerID), elementsWithoutSubtype.getAlElements ().get (j), null, Color.ORANGE);
					smAux.setIcon (imi.getIniHeader ());
					smContainerMenu.addItem (smAux);
				}
			}
		}

		return smContainerMenu;
	}

	/**
	 * Se recorre todo el menú y setea el valor de los items a enabled o disabled según la configuración del contenedor
	 * 
	 * @param iContainerID
	 * @param menuPile
	 * @return true si todo está ok
	 */
	public static boolean regenerateContainerPanelMenu (int iContainerID, SmartMenu menuPile) {
		if (menuPile == null) {
			return false;
		}

		Container container = Game.getWorld ().getContainer (iContainerID);

		if (container == null || container.getType () == null) {
			return false;
		}

		// Tenemos el container, ahora recorremos todo recursivamente para enablear o disablear
		regenerateContainerPanelMenu (container, menuPile);

		return true;
	}

	private static void regenerateContainerPanelMenu (Container container, SmartMenu menuPile) {
		SmartMenu smAux;
		for (int i = 0; i < menuPile.getItems ().size (); i++) {
			smAux = menuPile.getItems ().get (i);
			if (smAux.getType () == SmartMenu.TYPE_MENU) {
				regenerateContainerPanelMenu (container, smAux);
			} else {
				// Item
				if (smAux.getCommand ().equals (CommandPanel.COMMAND_CONTAINER_ENABLE_ITEM) || smAux.getCommand ().equals (CommandPanel.COMMAND_CONTAINER_DISABLE_ITEM)) {
					// Toca mirar si va a ser enabled o disabled
					if (container.getType ().contains (smAux.getParameter2 ())) {
						// Existe, pués lo ponemos para disable
						smAux.setCommand (CommandPanel.COMMAND_CONTAINER_DISABLE_ITEM);
					} else {
						// No existe, lo ponemos para enable
						smAux.setCommand (CommandPanel.COMMAND_CONTAINER_ENABLE_ITEM);
					}

				}
			}
		}
	}
}
