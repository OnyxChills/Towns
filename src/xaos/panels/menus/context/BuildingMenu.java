package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.Cell;
import xaos.tiles.entities.buildings.Building;
import xaos.tiles.entities.buildings.BuildingManager;
import xaos.tiles.entities.buildings.BuildingManagerItem;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.utils.Messages;
import xaos.utils.Point3DShort;
import xaos.utils.UtilsIniHeaders;

/**
 * Menu entries for buildings
 */
public final class BuildingMenu {

    private BuildingMenu() {
    }

    /**
     * Fills a contextual menú refering buildings of a cell
     *
     * @param cell
     * @param sm
     */
    public static void fillMenu(Cell cell, SmartMenu sm) {
        if (cell.hasBuilding()) {
            Building building = Building.getBuilding(cell.getBuildingCoordinates());
            if (building != null) {
                if (!building.isOperative() && (building.getPrerequisites().size() > 0 || building.getPrerequisitesLiving().size() > 0)) {
                    // Mostramos los prerequisitos si aún no se ha construido
                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Building.0"), null, null, null)); //$NON-NLS-1$
                    if (building.getPrerequisites() != null) {
                        for (int i = 0; i < building.getPrerequisites().size(); i++) {
                            int iNumInWorld = 0;
                            String sMats = null;
                            for (int j = 0; j < building.getPrerequisites().get(i).length; j++) {
                                iNumInWorld += Item.getNumItems(building.getPrerequisites().get(i)[j], false, Game.getWorld ().getRestrictHaulEquippingLevel ());

                                if (j == 0) {
                                    sMats = ItemManager.getItem(UtilsIniHeaders.getStringIniHeader(building.getPrerequisites().get(i)[j])).getName();
                                } else {
                                    sMats += Messages.getString("SmartMenu.3") + ItemManager.getItem(UtilsIniHeaders.getStringIniHeader(building.getPrerequisites().get(i)[j])).getName();
                                }
                            }

                            if (sMats != null) {
                                if (iNumInWorld > 0) {
                                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Building.1") + sMats, null, null, null, null, null, Color.GREEN)); //$NON-NLS-1$
                                } else {
                                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Building.1") + sMats, null, null, null, null, null, Color.RED)); //$NON-NLS-1$
                                }
                            }
                        }
                    }

                    if (building.getPrerequisitesLiving() != null) {
                        for (int i = 0; i < building.getPrerequisitesLiving().size(); i++) {
                            int iNumInWorld = 0;
                            String sMats = null;

                            for (int j = 0; j < building.getPrerequisitesLiving().get(i).length; j++) {
                                iNumInWorld += LivingEntity.getNumLivings(UtilsIniHeaders.getStringIniHeader(building.getPrerequisitesLiving().get(i)[j]), true);

                                if (j == 0) {
                                    sMats = LivingEntityManager.getItem(UtilsIniHeaders.getStringIniHeader(building.getPrerequisitesLiving().get(i)[j])).getName();
                                } else {
                                    sMats += Messages.getString("SmartMenu.3") + LivingEntityManager.getItem(UtilsIniHeaders.getStringIniHeader(building.getPrerequisitesLiving().get(i)[j])).getName();
                                }
                            }

                            // Estic escribint els pigs en vermell, tot i que existeixen
                            if (sMats != null) {
                                if (iNumInWorld > 0) {
                                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Building.1") + sMats, null, null, null, null, null, Color.GREEN)); //$NON-NLS-1$
                                } else {
                                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Building.1") + sMats, null, null, null, null, null, Color.RED)); //$NON-NLS-1$
                                }
                            }
                        }
                    }
                }

                if (building.isOperative()) {
                    // Non-stop on/off
                    if (building.isNonStop()) {
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Building.9"), null, CommandPanel.COMMAND_TURN_OFF_NONSTOP, null, null, cell.getBuildingCoordinates().toPoint3D())); //$NON-NLS-1$
                    } else {
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Building.10"), null, CommandPanel.COMMAND_TURN_ON_NONSTOP, null, null, cell.getBuildingCoordinates().toPoint3D())); //$NON-NLS-1$
                    }
                }

                BuildingManagerItem bmi = BuildingManager.getItem(building.getIniHeader());
                if (building.isOperative() && !bmi.isAutomatic()) {
                    // Obtenemos todo lo que puede crear
                    ArrayList<ItemManagerItem> alIMI = ItemManager.getItemsByBuilding(building.getIniHeader());
                    if (alIMI.size() > 0) {
                        // Añadir objetos para crear
                        SmartMenu smBuildingAdd = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Building.2"), sm, null, null); //$NON-NLS-1$

                        String sName;
                        for (int i = 0; i < alIMI.size(); i++) {
                            // Add
                            sName = alIMI.get(i).getName();
                            if (sName == null || sName.length() == 0) {
                                sName = alIMI.get(i).getName();
                            }
                            smBuildingAdd.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Building.3") + sName, null, CommandPanel.COMMAND_CREATE_IN_A_BUILDING, alIMI.get(i).getIniHeader(), null, cell.getBuildingCoordinates().toPoint3D())); //$NON-NLS-1$
                        }
                        smBuildingAdd.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                        smBuildingAdd.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Building.4"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                        sm.addItem(smBuildingAdd);
                    }

                    // Si tiene cosas en cola añadimos el menú de quitarlas
                    if (building.hasItemsInQueue()) {
                        // Remove tasks
                        SmartMenu smBuildingRemove = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Building.5"), sm, null, null); //$NON-NLS-1$
                        ItemManagerItem imi;
                        for (int i = 0; i < building.getItemQueue().size(); i++) {
                            // Remove
                            imi = ItemManager.getItem(building.getItemQueue().get(i).getIniHeader());
                            smBuildingRemove.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Building.6") + imi.getName() + Messages.getString("Building.7"), null, CommandPanel.COMMAND_REMOVE_BUILDING_TASK, building.getItemQueue().get(i).getIniHeader(), Integer.toString(i), cell.getBuildingCoordinates().toPoint3D())); //$NON-NLS-1$ //$NON-NLS-2$
                        }
                        smBuildingRemove.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                        smBuildingRemove.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Building.4"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                        sm.addItem(smBuildingRemove);
                    }
                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                }

                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                // Destruir edificio (busco la entrance que es la coordenada que se usa para la tarea)
                Point3DShort p3dEntrance = bmi.getEntranceBaseCoordinates().merge(cell.getBuildingCoordinates());
                sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Building.8") + bmi.getName(), null, CommandPanel.COMMAND_DESTROY_BUILDING, null, null, p3dEntrance.toPoint3D(), Color.ORANGE)); //$NON-NLS-1$
                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
            }
        }
    }
}
