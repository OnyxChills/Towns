package xaos.panels.menus.context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import xaos.TownsProperties;
import xaos.actions.ActionManager;
import xaos.actions.ActionManagerItem;
import xaos.data.SoldierData;
import xaos.data.SoldierGroupData;
import xaos.data.SoldierGroups;
import xaos.events.EventManager;
import xaos.events.EventManagerItem;
import xaos.main.Game;
import xaos.main.World;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.Cell;
import xaos.tiles.entities.buildings.Building;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.tiles.entities.living.Citizen;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.tiles.entities.living.LivingEntityManagerItem;
import xaos.tiles.terrain.Terrain;
import xaos.tiles.terrain.TerrainManager;
import xaos.tiles.terrain.TerrainManagerItem;
import xaos.utils.Messages;
import xaos.utils.Point3D;
import xaos.utils.Point3DShort;

/**
 * Menu entries for the ground
 */
public final class TerrainMenu {

    private TerrainMenu() {
    }

    public static SmartMenu createMenuItems(Cell cell, SmartMenu smParent) {
        SmartMenu menuAddItem = new SmartMenu(SmartMenu.TYPE_MENU, "Add item", smParent, null, null); //$NON-NLS-1$
        HashMap<String, ItemManagerItem> allItems = ItemManager.getAllItems();
        Iterator<String> itAllItems = allItems.keySet().iterator();
        String sIniHeader;
        ItemManagerItem imi;
        ArrayList<String> alNames = new ArrayList<String>(allItems.size());
        while (itAllItems.hasNext()) {
            sIniHeader = itAllItems.next();
            imi = allItems.get(sIniHeader);

            menuAddItem.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, imi.getName() + " (" + sIniHeader + ")", null, CommandPanel.COMMAND_ADD_ITEM, sIniHeader, null, cell.getCoordinates().toPoint3D())); //$NON-NLS-1$ //$NON-NLS-2$

            if (imi.getName() == null) {
                alNames.add(Character.MIN_VALUE + "X"); //$NON-NLS-1$
            } else {
                alNames.add(imi.getName());
            }
        }

        // Sort
        ArrayList<SmartMenu> alItems = menuAddItem.getItems();
        String sAux;
        SmartMenu smAux;
        for (int s1 = 0; s1 < (alNames.size() - 1); s1++) {
            for (int s2 = (s1 + 1); s2 < alNames.size(); s2++) {
                if (alNames.get(s1).compareTo(alNames.get(s2)) > 0) {
                    sAux = alNames.get(s1);
                    alNames.set(s1, alNames.get(s2));
                    alNames.set(s2, sAux);

                    smAux = alItems.get(s1);
                    alItems.set(s1, alItems.get(s2));
                    alItems.set(s2, smAux);
                }
            }
        }

        menuAddItem.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
        menuAddItem.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.8"), smParent, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$

        return menuAddItem;
    }

    public static SmartMenu createMenuLivings(Cell cell, SmartMenu smParent) {
        SmartMenu menuAddLiving = new SmartMenu(SmartMenu.TYPE_MENU, "Add living", smParent, null, null); //$NON-NLS-1$
        HashMap<String, LivingEntityManagerItem> allLivings = LivingEntityManager.getAllItems();
        Iterator<String> itAllLivings = allLivings.keySet().iterator();
        String sIniHeader;
        LivingEntityManagerItem lemi;
        ArrayList<String> alNames = new ArrayList<String>(allLivings.size());
        while (itAllLivings.hasNext()) {
            sIniHeader = itAllLivings.next();
            lemi = allLivings.get(sIniHeader);

            menuAddLiving.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, lemi.getName() + " (" + sIniHeader + ")", null, CommandPanel.COMMAND_ADD_LIVING, sIniHeader, null, cell.getCoordinates().toPoint3D())); //$NON-NLS-1$ //$NON-NLS-2$

            if (lemi.getName() == null) {
                alNames.add(Character.MIN_VALUE + "X"); //$NON-NLS-1$
            } else {
                alNames.add(lemi.getName());
            }
        }

        // Sort
        ArrayList<SmartMenu> alItems = menuAddLiving.getItems();
        String sAux;
        SmartMenu smAux;
        for (int s1 = 0; s1 < (alNames.size() - 1); s1++) {
            for (int s2 = (s1 + 1); s2 < alNames.size(); s2++) {
                if (alNames.get(s1).compareTo(alNames.get(s2)) > 0) {
                    sAux = alNames.get(s1);
                    alNames.set(s1, alNames.get(s2));
                    alNames.set(s2, sAux);

                    smAux = alItems.get(s1);
                    alItems.set(s1, alItems.get(s2));
                    alItems.set(s2, smAux);
                }
            }
        }

        menuAddLiving.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
        menuAddLiving.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.8"), smParent, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$

        return menuAddLiving;
    }

    public static SmartMenu createMenuEvents(SmartMenu smParent) {
        SmartMenu menuAddEvent = new SmartMenu(SmartMenu.TYPE_MENU, "Add event", smParent, null, null); //$NON-NLS-1$
        HashMap<String, EventManagerItem> allEvents = EventManager.getAllItems();
        Iterator<String> itAllEvents = allEvents.keySet().iterator();
        String sIniHeader;
        EventManagerItem emi;
        ArrayList<String> alNames = new ArrayList<String>(allEvents.size());
        while (itAllEvents.hasNext()) {
            sIniHeader = itAllEvents.next();
            emi = allEvents.get(sIniHeader);

            menuAddEvent.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, emi.getName() + " (" + sIniHeader + ")", null, CommandPanel.COMMAND_ADD_EVENT, sIniHeader, null, null)); //$NON-NLS-1$ //$NON-NLS-2$

            if (emi.getName() == null) {
                alNames.add(Character.MIN_VALUE + "X"); //$NON-NLS-1$
            } else {
                alNames.add(emi.getName());
            }
        }

        // Sort
        ArrayList<SmartMenu> alItems = menuAddEvent.getItems();
        String sAux;
        SmartMenu smAux;
        for (int s1 = 0; s1 < (alNames.size() - 1); s1++) {
            for (int s2 = (s1 + 1); s2 < alNames.size(); s2++) {
                if (alNames.get(s1).compareTo(alNames.get(s2)) > 0) {
                    sAux = alNames.get(s1);
                    alNames.set(s1, alNames.get(s2));
                    alNames.set(s2, sAux);

                    smAux = alItems.get(s1);
                    alItems.set(s1, alItems.get(s2));
                    alItems.set(s2, smAux);
                }
            }
        }

        menuAddEvent.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
        menuAddEvent.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.8"), smParent, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$

        return menuAddEvent;
    }

    /**
     * Fills a contextual menú refering citizens of a cell
     *
     * @param cell
     * @param sm
     */
    public static void fillMenu(Cell cell, SmartMenu sm) {
        // Menu add fluids
        SmartMenu menuAddFluids = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Terrain.4"), sm, null, null); //$NON-NLS-1$
        if (cell.getTerrain().getFluidCount() != 0) {
            menuAddFluids.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.5"), null, CommandPanel.COMMAND_TERRAIN_REMOVE_FLUID, null, null, cell.getCoordinates().toPoint3D())); //$NON-NLS-1$
            menuAddFluids.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
        }

        menuAddFluids.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.6"), null, CommandPanel.COMMAND_TERRAIN_ADD_FLUID, Integer.toString(Terrain.FLUIDS_WATER), Integer.toString(Terrain.FLUIDS_COUNT_MAX), cell.getCoordinates().toPoint3D())); //$NON-NLS-1$
        if (TownsProperties.DEBUG_MODE) {
            menuAddFluids.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, "Water Inf", null, CommandPanel.COMMAND_TERRAIN_ADD_FLUID, Integer.toString(Terrain.FLUIDS_WATER), Integer.toString(Terrain.FLUIDS_COUNT_INFINITE), cell.getCoordinates().toPoint3D())); //$NON-NLS-1$
        }
        menuAddFluids.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.7"), null, CommandPanel.COMMAND_TERRAIN_ADD_FLUID, Integer.toString(Terrain.FLUIDS_LAVA), Integer.toString(Terrain.FLUIDS_COUNT_MAX), cell.getCoordinates().toPoint3D())); //$NON-NLS-1$
        if (TownsProperties.DEBUG_MODE) {
            menuAddFluids.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, "Lava Inf", null, CommandPanel.COMMAND_TERRAIN_ADD_FLUID, Integer.toString(Terrain.FLUIDS_LAVA), Integer.toString(Terrain.FLUIDS_COUNT_INFINITE), cell.getCoordinates().toPoint3D())); //$NON-NLS-1$
        }
        menuAddFluids.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
        menuAddFluids.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.8"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$

        sm.addItem(menuAddFluids);
        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));

        if (TownsProperties.DEBUG_MODE) {
            // Add item / livings
            sm.addItem(createMenuItems(cell, sm));
            sm.addItem(createMenuLivings(cell, sm));
            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));

            // Add/remove events
            sm.addItem(createMenuEvents(sm));
            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));

//			sm.addItem (createMenuGods (sm));
//			sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Digged " + cell.isDigged(), null, null, null)); //$NON-NLS-1$
            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Mined " + cell.isMined(), null, null, null)); //$NON-NLS-1$

            // Menu change terrain
            SmartMenu menuChangeTerrain = new SmartMenu(SmartMenu.TYPE_MENU, "Change terrain [" + TerrainManager.getItemByID(cell.getTerrain().getTerrainID()).getIniHeader() + "]", sm, null, null); //$NON-NLS-1$ //$NON-NLS-2$

            HashMap<String, TerrainManagerItem> hmTerrains = TerrainManager.getTerrainList();
            Object[] asTerrains = hmTerrains.keySet().toArray();
            TerrainManagerItem tmi;
            for (int i = 0; i < asTerrains.length; i++) {
                tmi = hmTerrains.get(asTerrains[i]);
                if (tmi != null && tmi.getTerrainID() != cell.getTerrain().getTerrainID()) {
                    menuChangeTerrain.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, tmi.getName() + " (" + tmi.getIniHeader() + ")", null, CommandPanel.COMMAND_TERRAIN_CHANGE, tmi.getIniHeader(), null, cell.getCoordinates().toPoint3D())); //$NON-NLS-1$ //$NON-NLS-2$
                }
            }

            menuChangeTerrain.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
            menuChangeTerrain.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, "Back", sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
            sm.addItem(menuChangeTerrain);

            if (cell.isDigged()) {
                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Digged", null, null, null)); //$NON-NLS-1$
            }

            // Info current fluids
            if (cell.getTerrain().getFluidCount() != 0) {
                String sFluidType;
                if (cell.getTerrain().getFluidType() == Terrain.FLUIDS_WATER) {
                    sFluidType = "Water"; //$NON-NLS-1$
                } else if (cell.getTerrain().getFluidType() == Terrain.FLUIDS_LAVA) {
                    sFluidType = "Lava"; //$NON-NLS-1$
                } else {
                    sFluidType = "Unknown"; //$NON-NLS-1$
                }
                String sStrenght;
                if (cell.getTerrain().getFluidCount() > 0) {
                    sStrenght = Integer.toString(cell.getTerrain().getFluidCount());
                } else {
                    sStrenght = "Infinite"; //$NON-NLS-1$
                }
                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Fluid [" + sFluidType + "] Strenght [" + sStrenght + "]", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
            }

            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
        }
        if (!cell.getTerrain().hasFluids()) {

            // Soldados con patrol
            ArrayList<Citizen> alPatrolSoldiers = new ArrayList<Citizen>();
            ArrayList<Integer> alPatrolGroups = new ArrayList<Integer>();
            Citizen cit;
            for (int i = 0; i < World.getSoldierIDs().size(); i++) {
                cit = (Citizen) World.getLivingEntityByID(World.getSoldierIDs().get(i));
                if (cit != null) {
                    if (cit.getSoldierData().getState() == SoldierData.STATE_PATROL) {
                        alPatrolSoldiers.add(cit);
                    }
                }
            }

            for (int i = 0; i < SoldierGroups.MAX_GROUPS; i++) {
                if (Game.getWorld().getSoldierGroups().getGroup(i).getState() == SoldierGroupData.STATE_PATROL) {
                    alPatrolGroups.add(i);
                }
            }

            if (alPatrolSoldiers.size() > 0 || alPatrolGroups.size() > 0) {
                if (cell.getAstarZoneID() != -1) {
                    // Hay soldados con patrol, creamos el menú de poner punto de patrol
                    SmartMenu menuPatrols = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Terrain.9"), sm, null, null); //$NON-NLS-1$

                    for (int i = 0; i < alPatrolSoldiers.size(); i++) {
                        menuPatrols.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, alPatrolSoldiers.get(i).getCitizenData().getFullName(), null, CommandPanel.COMMAND_ADD_PATROL_POINT, Integer.toString(alPatrolSoldiers.get(i).getID()), null, cell.getCoordinates().toPoint3D()));
                    }
                    for (int i = 0; i < alPatrolGroups.size(); i++) {
                        menuPatrols.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Game.getWorld().getSoldierGroups().getGroup(alPatrolGroups.get(i)).getName(), null, CommandPanel.COMMAND_ADD_PATROL_POINT_GROUP, Integer.toString(alPatrolGroups.get(i)), null, cell.getCoordinates().toPoint3D()));
                    }

                    menuPatrols.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                    menuPatrols.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.8"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                    sm.addItem(menuPatrols);
                }
            }

            // Ahora los remove patrol points
            if (cell.isFlagPatrol()) {
                // Miramos si hay más de 1 aldeano con ese punto, para crear un menú lista (también miramos los grupos)
                SmartMenu menuPatrols = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Terrain.10"), sm, null, null); //$NON-NLS-1$

                for (int i = 0; i < alPatrolSoldiers.size(); i++) {
                    if (alPatrolSoldiers.get(i).getSoldierData().getPatrolPoints().contains(cell.getCoordinates())) {
                        menuPatrols.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, alPatrolSoldiers.get(i).getCitizenData().getFullName(), null, CommandPanel.COMMAND_REMOVE_PATROL_POINT, Integer.toString(alPatrolSoldiers.get(i).getID()), null, cell.getCoordinates().toPoint3D()));
                    }
                }
                SoldierGroupData sgd;
                for (int i = 0; i < alPatrolGroups.size(); i++) {
                    sgd = Game.getWorld().getSoldierGroups().getGroup(alPatrolGroups.get(i));
                    if (sgd.getPatrolPoints().contains(cell.getCoordinates())) {
                        menuPatrols.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, sgd.getName(), null, CommandPanel.COMMAND_REMOVE_PATROL_POINT_GROUP, Integer.toString(alPatrolGroups.get(i)), null, cell.getCoordinates().toPoint3D()));
                    }
                }

                menuPatrols.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                menuPatrols.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Terrain.8"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                sm.addItem(menuPatrols);
            }

            if (cell.hasItem()) {
                Item item = (Item) cell.getEntity();
                if (item != null && item.isOperative()) {
                    ItemManagerItem imi = ItemManager.getItem(item.getIniHeader());
                    if (imi.isWall()) {
                        return;
                    }
                }
            }
            if (cell.hasBuilding()) {
                Building building = Building.getBuilding(cell.getCoordinates());
                if (building != null) {
                    return;
                }
            }
            if (cell.hasZone()) {
                return;
            }

            // Mine
            TerrainManagerItem tmi = TerrainManager.getItemByID(cell.getTerrain().getTerrainID());
            if (!cell.isMined()) {
                sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Task.3"), null, CommandPanel.COMMAND_MINE, Boolean.FALSE.toString(), null, cell.getCoordinates().toPoint3D())); //$NON-NLS-1$
                if (tmi != null && tmi.getLadderItem() != null) {
                    sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Task.41"), null, CommandPanel.COMMAND_MINE_LADDER, Boolean.FALSE.toString(), null, cell.getCoordinates().toPoint3D())); //$NON-NLS-1$
                }
                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
            }

            // Dig
            if (Cell.isDiggable(cell)) {
                sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Task.2"), null, CommandPanel.COMMAND_MINE, null, null, new Point3D(cell.getCoordinates().x, cell.getCoordinates().y, cell.getCoordinates().z + 1))); //$NON-NLS-1$
                TerrainManagerItem tmiUnder = TerrainManager.getItemByID(World.getCell(cell.getCoordinates().x, cell.getCoordinates().y, cell.getCoordinates().z + 1).getTerrain().getTerrainID());
                if (tmiUnder != null && tmiUnder.getLadderItem() != null) {
                    sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Task.40"), null, CommandPanel.COMMAND_MINE_LADDER, null, null, new Point3D(cell.getCoordinates().x, cell.getCoordinates().y, cell.getCoordinates().z + 1))); //$NON-NLS-1$
                }
                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
            }

            // Actions
//			boolean bActions = false;
//			if (tmi.hasActions ()) {
//				ActionManagerItem ami;
//				for (int i = 0; i < tmi.getActions ().size (); i++) {
//					ami = ActionManager.getItem (tmi.getActions ().get (i));
//					sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, ami.getName () + " " + tmi.getName ().toLowerCase (), null, CommandPanel.COMMAND_CUSTOM_ACTION, ami.getId (), null, cell.getCoordinates ())); //$NON-NLS-1$
//				}
//			}
            if (cell.isMined() && cell.getCoordinates().z < (World.MAP_DEPTH - 1)) {
                Point3DShort p3d = cell.getCoordinates();
                // Si está minado buscamos acciones de la celda de abajo
                Cell cellUnder = World.getCell(p3d.x, p3d.y, p3d.z + 1);
                TerrainManagerItem tmiUnder = TerrainManager.getItemByID(cellUnder.getTerrain().getTerrainID());
                if (tmiUnder.hasActions()) {
                    ActionManagerItem ami;
                    for (int i = 0; i < tmiUnder.getActions().size(); i++) {
                        ami = ActionManager.getItem(tmiUnder.getActions().get(i));
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, ami.getName() + " " + tmiUnder.getName().toLowerCase(), null, CommandPanel.COMMAND_CUSTOM_ACTION, ami.getId(), null, cell.getCoordinates().toPoint3D())); //$NON-NLS-1$
                    }
                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                }
            }
//			if (bActions) {
//				sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
//			}
        }
    }
}
