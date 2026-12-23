package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.TownsProperties;
import xaos.actions.ActionManager;
import xaos.actions.ActionManagerItem;
import xaos.data.SoldierData;
import xaos.data.SoldierGroupData;
import xaos.data.SoldierGroups;
import xaos.main.Game;
import xaos.main.World;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tasks.Task;
import xaos.tiles.Cell;
import xaos.tiles.entities.items.Container;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.tiles.entities.items.military.MilitaryItem;
import xaos.tiles.entities.living.Citizen;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.tiles.entities.living.LivingEntityManagerItem;
import xaos.tiles.entities.living.heroes.Hero;
import xaos.utils.Messages;
import xaos.utils.Point3D;
import xaos.utils.Point3DShort;

/**
 * Menu entries for villagers and soldiers
 */
public final class CitizenMenu {

    private CitizenMenu() {
    }

    /**
     * Fills a contextual menú refering citizens of a cell
     *
     * @param cell
     * @param sm
     */
    public static void fillMenu(Cell cell, SmartMenu sm) {
        Point3DShort p3d = cell.getCoordinates();
        if (cell.containsSpecificLiving(LivingEntity.TYPE_CITIZEN) != null) {
            // Equipar, miramos si hay objetos militares en el mundo, de paso ya hacemos una lista para poner en el menú
            Integer[] aItems = World.getItems().keySet().toArray(new Integer[0]);
            ArrayList<MilitaryItem> alHead = new ArrayList<MilitaryItem>(); // Head
            ArrayList<MilitaryItem> alBody = new ArrayList<MilitaryItem>(); // Body
            ArrayList<MilitaryItem> alLegs = new ArrayList<MilitaryItem>(); // Legs
            ArrayList<MilitaryItem> alFeet = new ArrayList<MilitaryItem>(); // Feet
            ArrayList<MilitaryItem> alWeapon = new ArrayList<MilitaryItem>(); // Weapon

            int iASZID = cell.getAstarZoneID();

            Item mi;
            boolean bMilitaryItems = false;
            for (int i = 0; i < aItems.length; i++) {
                mi = World.getItems().get(aItems[i]);
                if (mi != null && mi instanceof MilitaryItem) {
                    if (World.getCell(mi.getCoordinates()).getAstarZoneID() == iASZID) {
                        int location = ItemManager.getItem(mi.getIniHeader()).getLocation();
                        if (location == MilitaryItem.LOCATION_HEAD) {
                            alHead.add((MilitaryItem) mi);
                        } else if (location == MilitaryItem.LOCATION_BODY) {
                            alBody.add((MilitaryItem) mi);
                        } else if (location == MilitaryItem.LOCATION_LEGS) {
                            alLegs.add((MilitaryItem) mi);
                        } else if (location == MilitaryItem.LOCATION_FEET) {
                            alFeet.add((MilitaryItem) mi);
                        } else if (location == MilitaryItem.LOCATION_WEAPON) {
                            alWeapon.add((MilitaryItem) mi);
                        }
                        bMilitaryItems = true;
                    }
                }
            }

            // Containers
            ArrayList<Container> alContainers = Game.getWorld().getContainers();
            ArrayList<Item> alContainerItems;
            nextContainer:
            for (int i = 0; i < alContainers.size(); i++) {
                alContainerItems = alContainers.get(i).getItemsInside();
                for (int j = 0; j < alContainerItems.size(); j++) {
                    mi = alContainerItems.get(j);
                    if (World.getCell(mi.getCoordinates()).getAstarZoneID() != iASZID) {
                        continue nextContainer;
                    }

                    if (mi != null && mi instanceof MilitaryItem) {
                        int location = ItemManager.getItem(mi.getIniHeader()).getLocation();
                        if (location == MilitaryItem.LOCATION_HEAD) {
                            alHead.add((MilitaryItem) mi);
                        } else if (location == MilitaryItem.LOCATION_BODY) {
                            alBody.add((MilitaryItem) mi);
                        } else if (location == MilitaryItem.LOCATION_LEGS) {
                            alLegs.add((MilitaryItem) mi);
                        } else if (location == MilitaryItem.LOCATION_FEET) {
                            alFeet.add((MilitaryItem) mi);
                        } else if (location == MilitaryItem.LOCATION_WEAPON) {
                            alWeapon.add((MilitaryItem) mi);
                        }
                        bMilitaryItems = true;
                    }
                }
            }

            Citizen citizen;
            LivingEntity le;
            LivingEntityManagerItem lemi;
            ArrayList<LivingEntity> alLivings = cell.getLivings();
            if (alLivings != null) {
                for (int i = 0; i < alLivings.size(); i++) {
                    le = alLivings.get(i);
                    lemi = LivingEntityManager.getItem(le.getIniHeader());
                    if (lemi.getType() == LivingEntity.TYPE_CITIZEN) {
                        citizen = (Citizen) le;
                        // Debug
                        if (TownsProperties.DEBUG_MODE) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Hungry " + citizen.getCitizenData().getHungry() + ", HE " + citizen.getCitizenData().getHungryEating(), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Sleep " + citizen.getCitizenData().getSleep(), null, null, null)); //$NON-NLS-1$
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Happy " + citizen.getCitizenData().getHappiness(), null, null, null)); //$NON-NLS-1$
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Happy work counter " + citizen.getCitizenData().getHappinessWorkCounter(), null, null, null)); //$NON-NLS-1$
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Happy idle counter " + citizen.getCitizenData().getHappinessIdleCounter(), null, null, null)); //$NON-NLS-1$
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "LOS " + citizen.getLivingEntityData().getLOSCurrent() + " / " + citizen.getLivingEntityData().getLOSBase(), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
                            if (citizen.getCurrentTask() != null) {
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Task ID " + citizen.getCurrentTask().getTask(), null, null, null)); //$NON-NLS-1$
//								if (citizen.getCurrentTask ().getTask () == Task.TASK_MOVE_AND_LOCK) {
//									System.out.println (citizen.getCurrentTask ().getPointIni ());
//									System.out.println (citizen.getCurrentTask ().getPointEnd ());
//								}
                            }
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Waiting " + citizen.isWaitingForPath(), null, null, null)); //$NON-NLS-1$
                        }

                        // Información del aldeano
                        if (citizen.getSoldierData().isSoldier()) {
                            if (citizen.getSoldierData().isSoldier() && citizen.getSoldierData().getState() == SoldierData.STATE_IN_A_GROUP && citizen.getSoldierData().getGroup() >= 0 && citizen.getSoldierData().getGroup() < SoldierGroups.MAX_GROUPS) {
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, citizen.getCitizenData().getFullName() + Messages.getString("Citizen.6") + " (" + Game.getWorld().getSoldierGroups().getGroup(citizen.getSoldierData().getGroup()).getName() + ")", null, null, null, null, p3d.toPoint3D(), Color.YELLOW)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
                            } else {
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, citizen.getCitizenData().getFullName() + Messages.getString("Citizen.6"), null, null, null, null, p3d.toPoint3D(), Color.YELLOW)); //$NON-NLS-1$
                            }
                        } else {
                            if (citizen.getCitizenData().getGroupID() != -1 && Game.getWorld().getCitizenGroups().getGroup(citizen.getCitizenData().getGroupID()) != null) {
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, citizen.getCitizenData().getFullName() + " (" + Game.getWorld().getCitizenGroups().getGroup(citizen.getCitizenData().getGroupID()).getName() + ")", null, null, null, null, p3d.toPoint3D(), Color.YELLOW)); //$NON-NLS-1$ //$NON-NLS-2$
                            } else {
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, citizen.getCitizenData().getFullName(), null, null, null, null, p3d.toPoint3D(), Color.YELLOW));
                            }
                        }
                        if (citizen.getCurrentTask() != null) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Citizen.7") + citizen.getCurrentTask(), null, null, null)); //$NON-NLS-1$
                        }
                        // Level / Xp
                        if (citizen.getSoldierData().isSoldier()) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Hero.4") + citizen.getSoldierData().getLevel() + " (" + citizen.getSoldierData().getXp() + Messages.getString("Hero.5") + citizen.getSoldierData().getXpPCT() + "%)", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
                        }
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("UIPanel.40") + citizen.getCitizenData().getHappiness() + " / 100", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, citizen.getLivingEntityData().toString(), null, null, null));

                        // Equipar
                        boolean itemMetido = false;
                        if (bMilitaryItems) {
                            if (sm.getItems().size() > 0) {
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                            }
                            // Autoequip
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.31") + citizen.getCitizenData().getFullName(), sm, CommandPanel.COMMAND_AUTOEQUIP, Integer.toString(citizen.getID()), null, null, Color.YELLOW)); //$NON-NLS-1$

                            // Equip
                            SmartMenu smEquip = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Citizen.13") + citizen.getCitizenData().getFullName(), sm, null, null); //$NON-NLS-1$
                            SmartMenu smAux = createEquipMenu(MilitaryItem.LOCATION_HEAD, Messages.getString("Citizen.14"), alHead, smEquip, citizen); //$NON-NLS-1$
                            if (smAux != null) {
                                smEquip.addItem(smAux);
                                itemMetido = true;
                            }
                            smAux = createEquipMenu(MilitaryItem.LOCATION_BODY, Messages.getString("Citizen.15"), alBody, smEquip, citizen); //$NON-NLS-1$
                            if (smAux != null) {
                                smEquip.addItem(smAux);
                                itemMetido = true;
                            }

                            smAux = createEquipMenu(MilitaryItem.LOCATION_LEGS, Messages.getString("Citizen.16"), alLegs, smEquip, citizen); //$NON-NLS-1$
                            if (smAux != null) {
                                smEquip.addItem(smAux);
                                itemMetido = true;
                            }
                            smAux = createEquipMenu(MilitaryItem.LOCATION_FEET, Messages.getString("Citizen.17"), alFeet, smEquip, citizen); //$NON-NLS-1$
                            if (smAux != null) {
                                smEquip.addItem(smAux);
                                itemMetido = true;
                            }
                            smAux = createEquipMenu(MilitaryItem.LOCATION_WEAPON, Messages.getString("Citizen.18"), alWeapon, smEquip, citizen); //$NON-NLS-1$
                            if (smAux != null) {
                                smEquip.addItem(smAux);
                                itemMetido = true;
                            }

                            if (itemMetido) {
                                smEquip.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                                smEquip.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.19"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                                sm.addItem(smEquip);
                            }
                        }
                        // Desequipar
                        itemMetido = false;
                        SmartMenu smUnEquip = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Citizen.20") + citizen.getCitizenData().getFullName(), sm, null, null); //$NON-NLS-1$
                        if (citizen.getEquippedData().isWearing(MilitaryItem.LOCATION_HEAD)) {
                            smUnEquip.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.21") + citizen.getEquippedData().getHead().getExtendedTilename(), smUnEquip, CommandPanel.COMMAND_WEAR_OFF, null, null, new Point3D(citizen.getID(), MilitaryItem.LOCATION_HEAD, -1), citizen.getEquippedData().getHead().getItemTextColor())); //$NON-NLS-1$
                            itemMetido = true;
                        }
                        if (citizen.getEquippedData().isWearing(MilitaryItem.LOCATION_BODY)) {
                            smUnEquip.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.22") + citizen.getEquippedData().getBody().getExtendedTilename(), smUnEquip, CommandPanel.COMMAND_WEAR_OFF, null, null, new Point3D(citizen.getID(), MilitaryItem.LOCATION_BODY, -1), citizen.getEquippedData().getBody().getItemTextColor())); //$NON-NLS-1$
                            itemMetido = true;
                        }
                        if (citizen.getEquippedData().isWearing(MilitaryItem.LOCATION_LEGS)) {
                            smUnEquip.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.23") + citizen.getEquippedData().getLegs().getExtendedTilename(), smUnEquip, CommandPanel.COMMAND_WEAR_OFF, null, null, new Point3D(citizen.getID(), MilitaryItem.LOCATION_LEGS, -1), citizen.getEquippedData().getLegs().getItemTextColor())); //$NON-NLS-1$
                            itemMetido = true;
                        }
                        if (citizen.getEquippedData().isWearing(MilitaryItem.LOCATION_FEET)) {
                            smUnEquip.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.24") + citizen.getEquippedData().getFeet().getExtendedTilename(), smUnEquip, CommandPanel.COMMAND_WEAR_OFF, null, null, new Point3D(citizen.getID(), MilitaryItem.LOCATION_FEET, -1), citizen.getEquippedData().getFeet().getItemTextColor())); //$NON-NLS-1$
                            itemMetido = true;
                        }
                        if (citizen.getEquippedData().isWearing(MilitaryItem.LOCATION_WEAPON)) {
                            smUnEquip.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.25") + citizen.getEquippedData().getWeapon().getExtendedTilename(), smUnEquip, CommandPanel.COMMAND_WEAR_OFF, null, null, new Point3D(citizen.getID(), MilitaryItem.LOCATION_WEAPON, -1), citizen.getEquippedData().getWeapon().getItemTextColor())); //$NON-NLS-1$
                            itemMetido = true;
                        }

                        if (itemMetido) {
                            smUnEquip.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                            smUnEquip.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.19"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                            sm.addItem(smUnEquip);
                        }

                        // Soldier / no soldier
                        if (citizen.getSoldierData().isSoldier()) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.26"), null, CommandPanel.COMMAND_CONVERT_TO_CIVILIAN, Integer.toString(citizen.getID()), null, null, Color.GREEN)); //$NON-NLS-1$

                            // Change state
                            SmartMenu smChangeState = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Citizen.12"), sm, null, null); //$NON-NLS-1$

                            int iSoldierState = citizen.getSoldierData().getState();
                            if (iSoldierState != SoldierData.STATE_GUARD) {
                                smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.32"), null, CommandPanel.COMMAND_SOLDIER_SET_STATE, Integer.toString(citizen.getID()), Integer.toString(SoldierData.STATE_GUARD), new Point3D(-1, -1, -1))); //$NON-NLS-1$
                            } else {
                                smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Citizen.32"), null, null, null, null, null, Color.GRAY)); //$NON-NLS-1$
                            }
                            if (iSoldierState != SoldierData.STATE_PATROL) {
                                smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.34"), null, CommandPanel.COMMAND_SOLDIER_SET_STATE, Integer.toString(citizen.getID()), Integer.toString(SoldierData.STATE_PATROL), new Point3D(-1, -1, -1))); //$NON-NLS-1$
                            } else {
                                smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Citizen.34"), null, null, null, null, null, Color.GRAY)); //$NON-NLS-1$
                            }
                            if (iSoldierState != SoldierData.STATE_BOSS_AROUND) {
                                smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.35"), null, CommandPanel.COMMAND_SOLDIER_SET_STATE, Integer.toString(citizen.getID()), Integer.toString(SoldierData.STATE_BOSS_AROUND), new Point3D(-1, -1, -1))); //$NON-NLS-1$
                            } else {
                                smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Citizen.35"), null, null, null, null, null, Color.GRAY)); //$NON-NLS-1$
                            }

                            smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));

                            // Groups
                            SoldierGroupData sgd;
                            for (int g = 0; g < SoldierGroups.MAX_GROUPS; g++) {
                                // Añadir a grupos existentes
                                sgd = Game.getWorld().getSoldierGroups().getGroup(g);
                                if (iSoldierState != SoldierData.STATE_IN_A_GROUP || citizen.getSoldierData().getGroup() != sgd.getId()) {
                                    smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, sgd.getName(), null, CommandPanel.COMMAND_SOLDIER_SET_STATE, Integer.toString(citizen.getID()), Integer.toString(SoldierData.STATE_IN_A_GROUP), new Point3D(sgd.getId(), -1, -1)));
                                } else {
                                    smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, sgd.getName(), null, null, null, null, null, Color.GRAY));
                                }
                            }

                            smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                            smChangeState.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.19"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                            sm.addItem(smChangeState);
                        } else {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.27"), null, CommandPanel.COMMAND_CONVERT_TO_SOLDIER, Integer.toString(citizen.getID()), null, null, Color.ORANGE)); //$NON-NLS-1$
                        }

                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));

                        // Actions
                        if (lemi.hasActions()) {
                            ActionManagerItem ami;
                            for (int j = 0; j < lemi.getActions().size(); j++) {
                                ami = ActionManager.getItem(lemi.getActions().get(j));
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, ami.getName() + " " + lemi.getName().toLowerCase(), null, CommandPanel.COMMAND_CUSTOM_ACTION_DIRECT_LIVING, ami.getId(), Integer.toString(citizen.getID()))); //$NON-NLS-1$
                            }
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                        }

                    }
                }
            }
        }
    }

    private static SmartMenu createEquipMenu(int location, String sLocation, ArrayList<MilitaryItem> alMI, SmartMenu parent, Citizen citizen) {
        ItemManagerItem imi;
        ArrayList<MilitaryItem> alMISorted = new ArrayList<MilitaryItem>(alMI.size());

        // Primero creamos un array ordenado
        for (int it = 0; it < alMI.size(); it++) {
            if (World.getCell(alMI.get(it).getCoordinates()).getAstarZoneID() == World.getCell(citizen.getCoordinates()).getAstarZoneID()) {
                imi = ItemManager.getItem(alMI.get(it).getIniHeader());
                if (imi.getLocation() == location) {
                    // Toca meterlo
                    int iItemLevel = imi.getLevel();
                    int iItemIndex = -1;
                    for (int i = 0; i < alMISorted.size(); i++) {
                        imi = ItemManager.getItem(alMISorted.get(i).getIniHeader());
                        if (imi.getLevel() <= iItemLevel) {
                            iItemIndex = i;
                            break;
                        }
                    }

                    if (iItemIndex == -1) {
                        alMISorted.add(alMI.get(it));
                    } else {
                        alMISorted.add(iItemIndex, alMI.get(it));
                    }
                }
            }
        }

        if (alMISorted.size() > 0) {
            SmartMenu smEM = new SmartMenu(SmartMenu.TYPE_MENU, sLocation, parent, null, null);
            for (int it = 0; it < alMISorted.size(); it++) {
                smEM.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, alMISorted.get(it).getExtendedTilename(), parent, CommandPanel.COMMAND_WEAR, Integer.toString(citizen.getID()), Integer.toString(alMISorted.get(it).getID()), alMISorted.get(it).getCoordinates().toPoint3D(), alMISorted.get(it).getItemTextColor()));
            }

            smEM.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
            smEM.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.19"), parent, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
            return smEM;
        }

        return null;
    }
}
