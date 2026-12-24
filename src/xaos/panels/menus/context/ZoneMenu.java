package xaos.panels.menus.context;

import java.awt.Color;

import xaos.data.SoldierGroupData;
import xaos.data.SoldierGroups;
import xaos.main.Game;
import xaos.main.World;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.Cell;
import xaos.tiles.entities.living.Citizen;
import xaos.tiles.entities.living.heroes.Hero;
import xaos.tiles.entities.living.heroes.Market;
import xaos.utils.Messages;
import xaos.zones.Zone;
import xaos.zones.ZoneManager;
import xaos.zones.ZoneManagerItem;

/**
 * Menu entries for zones
 */
public final class ZoneMenu {

    private ZoneMenu() {
    }

    /**
     * Fills a contextual menú refering citizens of a cell
     *
     * @param cell
     * @param sm
     */
    public static void fillMenu(Cell cell, SmartMenu sm) {
        if (cell.hasZone()) {
            Zone zone = Zone.getZone(cell.getZoneID());
            if (Market.isMarket(zone)) {
                MarketMenu.fillMarket(zone, sm);
            }
            if (zone != null) {
                ZoneManagerItem zmi = ZoneManager.getItem(zone.getIniHeader());
                if (zmi.getType() == ZoneManagerItem.TYPE_PERSONAL) {
                    // Miramos si tiene propietario
                    Citizen citizen;
                    // Añadimos la opción de cambiar/añadir propietario
                    SmartMenu smOwner = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Zone.1"), sm, null, null); //$NON-NLS-1$
                    for (int i = 0; i < World.getCitizenIDs().size(); i++) {
                        citizen = (Citizen) World.getLivingEntityByID(World.getCitizenIDs().get(i));
                        if (citizen.getCitizenData().hasZone()) {
                            if (citizen.getCitizenData().getZoneID() != zone.getID()) {
                                smOwner.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, citizen.getCitizenData().getFullName(), null, CommandPanel.COMMAND_CHANGE_OWNER, Integer.toString(zone.getID()), Integer.toString(citizen.getID()), null, Color.ORANGE));
                            } else {
                                // Propietario, añadimos linea de texto
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Zone.6") + citizen.getCitizenData().getFullName() + Messages.getString("Zone.7"), null, null, null, null, null, Color.GREEN)); //$NON-NLS-1$ //$NON-NLS-2$
                            }
                        } else {
                            smOwner.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, citizen.getCitizenData().getFullName(), null, CommandPanel.COMMAND_CHANGE_OWNER, Integer.toString(zone.getID()), Integer.toString(citizen.getID())));
                        }
                    }
                    for (int i = 0; i < World.getSoldierIDs().size(); i++) {
                        citizen = (Citizen) World.getLivingEntityByID(World.getSoldierIDs().get(i));
                        if (citizen.getCitizenData().hasZone()) {
                            if (citizen.getCitizenData().getZoneID() != zone.getID()) {
                                smOwner.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, citizen.getCitizenData().getFullName(), null, CommandPanel.COMMAND_CHANGE_OWNER, Integer.toString(zone.getID()), Integer.toString(citizen.getID()), null, Color.ORANGE));
                            } else {
                                // Propietario, añadimos linea de texto
                                sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Zone.6") + citizen.getCitizenData().getFullName() + Messages.getString("Zone.7"), null, null, null, null, null, Color.GREEN)); //$NON-NLS-1$ //$NON-NLS-2$
                            }
                        } else {
                            smOwner.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, citizen.getCitizenData().getFullName(), null, CommandPanel.COMMAND_CHANGE_OWNER, Integer.toString(zone.getID()), Integer.toString(citizen.getID())));
                        }
                    }
                    smOwner.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                    smOwner.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.19"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                    sm.addItem(smOwner);
                } else if (zmi.getType() == ZoneManagerItem.TYPE_HERO_ROOM) {
                    // Miramos si tiene propietario
                    Hero hero;
                    for (int i = 0; i < World.getHeroIDs().size(); i++) {
                        hero = (Hero) World.getLivingEntityByID(World.getHeroIDs().get(i));
                        if (hero.getCitizenData().getZoneID() == zone.getID()) {
                            // Tiene!
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Zone.6") + hero.getCitizenData().getFullName() + Messages.getString("Zone.7"), null, null, null, null, null, Color.GREEN)); //$NON-NLS-1$ //$NON-NLS-2$
                            break;
                        }
                    }
                } else if (zmi.getType() == ZoneManagerItem.TYPE_BARRACKS) {
                    // Añadimos la opción de cambiar/añadir propietario
                    SmartMenu smOwner = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString("Zone.1"), sm, null, null); //$NON-NLS-1$
                    SoldierGroupData sgd;
                    for (int i = 0; i < SoldierGroups.MAX_GROUPS; i++) {
                        sgd = Game.getWorld().getSoldierGroups().getGroup(i);
                        if (sgd.getZoneID() != zone.getID()) {
                            if (sgd.hasZone()) {
                                smOwner.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, sgd.getName(), null, CommandPanel.COMMAND_CHANGE_OWNER_GROUP, Integer.toString(zone.getID()), Integer.toString(i), null, Color.ORANGE));
                            } else {
                                smOwner.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, sgd.getName(), null, CommandPanel.COMMAND_CHANGE_OWNER_GROUP, Integer.toString(zone.getID()), Integer.toString(i)));
                            }
                        } else {
                            // Éste es el grupo propietario, añadimos una linea de texto
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Zone.8") + sgd.getName() + Messages.getString("Zone.9"), null, null, null, null, null, Color.GREEN)); //$NON-NLS-1$ //$NON-NLS-2$
                        }
                    }
                    smOwner.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                    smOwner.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Citizen.19"), sm, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
                    sm.addItem(smOwner);
                }
            }
            sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Zone.0") + zone, null, CommandPanel.COMMAND_EXPAND_ZONE, Integer.toString(cell.getZoneID()), null, null)); //$NON-NLS-1$
            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
            sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Zone.4") + zone, null, CommandPanel.COMMAND_DELETE_ZONE, Integer.toString(cell.getZoneID()), null, null)); //$NON-NLS-1$
            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
        }
    }
}
