package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.data.Type;
import xaos.data.Types;
import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.stockpiles.Stockpile;
import xaos.stockpiles.StockpileTempData;
import xaos.tiles.Cell;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.utils.Messages;
import xaos.utils.Point3DShort;

/**
 * Menu entries for stockpiles
 */
public final class StockpileMenu {

    private StockpileMenu() {
    }

	/**
	 * Fills a contextual menú refering citizens of a cell
	 * 
	 * @param cell
	 * @param sm
	 */
	public static void fillMenu (Cell cell, SmartMenu sm) {
		if (cell.hasStockPile ()) {
			Point3DShort p3d = cell.getCoordinates ();
			Stockpile stockpile = Stockpile.getStockpile (p3d);
			if (stockpile != null) {
				// Manage stockpile
				sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Stockpile.6"), null, CommandPanel.COMMAND_STOCKPILE_MANAGE, Integer.toString (stockpile.getID ()), null, null, Color.GREEN)); //$NON-NLS-1$

				// Information about lock/unlock status
				if (stockpile.isLockedToCopy ()) {
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "(" + Messages.getString ("Stockpile.2") + ")", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				} else {
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "(" + Messages.getString ("Stockpile.9") + ")", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				}

				// Eliminar stockpile
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
				sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Stockpile.3"), null, CommandPanel.COMMAND_DELETE_STOCKPILE, Integer.toString (stockpile.getID ()), null, null, Color.ORANGE)); //$NON-NLS-1$
				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
			}
		}
	}

	/**
	 * Se recorre todo el menú y setea el valor de los items a enabled o disabled según la configuración de la pila
	 * 
	 * @param iStockpileID
	 * @param menuPile
	 * @return true si todo está ok
	 */
	public static boolean regeneratePilePanelMenu (int iStockpileID, SmartMenu menuPile) {
		if (menuPile == null) {
			return false;
		}

		Stockpile stockpile = null;

		// Obtenemos la pile
		ArrayList<Stockpile> stockpiles = Game.getWorld ().getStockpiles ();

		for (int i = 0; i < stockpiles.size (); i++) {
			stockpile = stockpiles.get (i);
			if (stockpile.getID () == iStockpileID) {
				// La tenemos
				break;
			}
		}

		if (stockpile == null) {
			return false;
		}

		// Tenemos la pila, ahora recorremos todo recursivamente para enablear o disablear
		regeneratePilePanelMenu (stockpile, menuPile);

		return true;
	}

	private static void regeneratePilePanelMenu (Stockpile stockpile, SmartMenu menuPile) {
		SmartMenu smAux;
		for (int i = 0; i < menuPile.getItems ().size (); i++) {
			smAux = menuPile.getItems ().get (i);
			if (smAux.getType () == SmartMenu.TYPE_MENU) {
				regeneratePilePanelMenu (stockpile, smAux);
			} else {
				// Item
				if (smAux.getCommand ().equals (CommandPanel.COMMAND_STOCKPILE_ENABLE_ITEM) || smAux.getCommand ().equals (CommandPanel.COMMAND_STOCKPILE_DISABLE_ITEM)) {
					// Toca mirar si va a ser enabled o disabled
					if (stockpile.getType ().contains (smAux.getParameter ())) {
						// Existe, pués lo ponemos para disable
						smAux.setCommand (CommandPanel.COMMAND_STOCKPILE_DISABLE_ITEM);
					} else {
						// No existe, lo ponemos para enable
						smAux.setCommand (CommandPanel.COMMAND_STOCKPILE_ENABLE_ITEM);
					}

				}
			}
		}
	}

	public static SmartMenu createPilePanelMenu (int iStockpileID) {
		Stockpile stockpile = null;

		// Obtenemos la pile
		ArrayList<Stockpile> stockpiles = Game.getWorld ().getStockpiles ();

		for (int i = 0; i < stockpiles.size (); i++) {
			stockpile = stockpiles.get (i);
			if (stockpile.getID () == iStockpileID) {
				// La tenemos
				break;
			}
		}

		if (stockpile == null) {
			return null;
		}

		Point3DShort p3d = null;
		if (stockpile.getPoints () != null && stockpile.getPoints ().size () > 0) {
			p3d = stockpile.getPoints ().get (0);
		}

		if (p3d == null) {
			return null;
		}

		String sPileID = Integer.toString (stockpile.getID ());
		// Ya tenemos la pila y un punto donde se encuentra
		SmartMenu smReturn = new SmartMenu (SmartMenu.TYPE_MENU, Messages.getString ("Stockpile.6"), null, null, sPileID); //$NON-NLS-1$

		// Añadimos el enable todo/disable todo
		SmartMenu smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Stockpile.4"), null, CommandPanel.COMMAND_STOCKPILE_ENABLE_ALL, Integer.toString (iStockpileID), null, null, Color.GREEN); //$NON-NLS-1$
		smAux.setIcon ("iconenableall"); //$NON-NLS-1$
		smReturn.addItem (smAux);

		smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Stockpile.5"), null, CommandPanel.COMMAND_STOCKPILE_DISABLE_ALL, Integer.toString (iStockpileID), null, null, Color.ORANGE); //$NON-NLS-1$
		smAux.setIcon ("icondisableall"); //$NON-NLS-1$
		smReturn.addItem (smAux);

		// Añadimos 1 linea por cada objeto del tipo de stockpile (para poner/quitar)
		Type stockpileType = stockpile.getType ();
		Type type = Types.getType (stockpileType.getID ());
		String sItemType;
		StockpileTempData elementsWithoutSubtype = new StockpileTempData ();
		ArrayList<String> alElementsWithSubtypeName = new ArrayList<String> ();
		ArrayList<StockpileTempData> alElementsWithSubtype = new ArrayList<StockpileTempData> ();

		// Parseamos todo
		for (int i = 0; i < type.getElements ().size (); i++) {
			sItemType = ItemManager.getItem (type.getElements ().get (i)).getType ();

			// Miramos si es subtipo
			int iIndex = sItemType.indexOf ('.');
			if (iIndex != -1) {
				// Tiene subtipo
				int iIndexSubtype = alElementsWithSubtypeName.indexOf (sItemType);
				if (iIndexSubtype != -1) {
					// Ya existente, metemos el objeto
					alElementsWithSubtype.get (iIndexSubtype).addElement (type.getElements ().get (i), stockpileType.contains (type.getElements ().get (i)));
				} else {
					// No existe, subtipo nuevo
					StockpileTempData sptd = new StockpileTempData ();
					sptd.addElement (type.getElements ().get (i), stockpileType.contains (type.getElements ().get (i)));

					alElementsWithSubtypeName.add (sItemType);
					alElementsWithSubtype.add (sptd);
				}
			} else {
				// No tiene
				elementsWithoutSubtype.addElement (type.getElements ().get (i), stockpileType.contains (type.getElements ().get (i)));
			}
		}

		// Todo parseado, creamos los menues
		String sItemName;
		for (int i = 0; i < alElementsWithSubtypeName.size (); i++) {
			SmartMenu smSubMenu = new SmartMenu (SmartMenu.TYPE_MENU, Type.getTypeName (alElementsWithSubtypeName.get (i)), smReturn, null, sPileID);
			if (Type.getIcon (alElementsWithSubtypeName.get (i)) != null) {
				smSubMenu.setIcon (Type.getIcon (alElementsWithSubtypeName.get (i)));
			}

			// Añadimos el enable todo/disable todo (del subtipo)
			smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Stockpile.4"), null, CommandPanel.COMMAND_STOCKPILE_ENABLE_ALL, Integer.toString (iStockpileID), alElementsWithSubtypeName.get (i), null, Color.GREEN); //$NON-NLS-1$
			smAux.setIcon ("iconenableall"); //$NON-NLS-1$
			smSubMenu.addItem (smAux);
			smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Stockpile.5"), null, CommandPanel.COMMAND_STOCKPILE_DISABLE_ALL, Integer.toString (iStockpileID), alElementsWithSubtypeName.get (i), null, Color.ORANGE); //$NON-NLS-1$
			smAux.setIcon ("icondisableall"); //$NON-NLS-1$
			smSubMenu.addItem (smAux);

			ArrayList<String> alElements = alElementsWithSubtype.get (i).getAlElements ();
			ArrayList<Boolean> alElementsStatus = alElementsWithSubtype.get (i).getAlElementsStatus ();
			ItemManagerItem imi;
			for (int j = 0; j < alElements.size (); j++) {
				imi = ItemManager.getItem (alElements.get (j));
				if (imi != null) {
					sItemName = imi.getName ();
					if (alElementsStatus.get (j).booleanValue ()) {
						smAux = new SmartMenu (SmartMenu.TYPE_ITEM, sItemName, null, CommandPanel.COMMAND_STOCKPILE_DISABLE_ITEM, alElements.get (j), null, p3d.toPoint3D (), Color.GREEN);
						smAux.setIcon (imi.getIniHeader ());
						smSubMenu.addItem (smAux);
					} else {
						smAux = new SmartMenu (SmartMenu.TYPE_ITEM, sItemName, null, CommandPanel.COMMAND_STOCKPILE_ENABLE_ITEM, alElements.get (j), null, p3d.toPoint3D (), Color.ORANGE);
						smAux.setIcon (imi.getIniHeader ());
						smSubMenu.addItem (smAux);
					}
				}
			}
			smAux = new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Building.4"), null, CommandPanel.COMMAND_BACK, null); //$NON-NLS-1$
			smAux.setIcon ("ui_back"); //$NON-NLS-1$
			smSubMenu.addItem (smAux);

			smReturn.addItem (smSubMenu);
		}

		// Ahora los items sin tipo
		ItemManagerItem imi;
		for (int j = 0; j < elementsWithoutSubtype.getAlElements ().size (); j++) {
			imi = ItemManager.getItem (elementsWithoutSubtype.getAlElements ().get (j));
			if (imi != null) {
				sItemName = imi.getName ();
				if (elementsWithoutSubtype.getAlElementsStatus ().get (j).booleanValue ()) {
					smAux = new SmartMenu (SmartMenu.TYPE_ITEM, sItemName, null, CommandPanel.COMMAND_STOCKPILE_DISABLE_ITEM, elementsWithoutSubtype.getAlElements ().get (j), null, p3d.toPoint3D (), Color.GREEN);
					smAux.setIcon (imi.getIniHeader ());
					smReturn.addItem (smAux);
				} else {
					smAux = new SmartMenu (SmartMenu.TYPE_ITEM, sItemName, null, CommandPanel.COMMAND_STOCKPILE_ENABLE_ITEM, elementsWithoutSubtype.getAlElements ().get (j), null, p3d.toPoint3D (), Color.ORANGE);
					smAux.setIcon (imi.getIniHeader ());
					smReturn.addItem (smAux);
				}
			}
		}

		return smReturn;
	}
}
