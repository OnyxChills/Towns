package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.TownsProperties;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.Cell;
import xaos.tiles.entities.items.military.MilitaryItem;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.tiles.entities.living.LivingEntityManagerItem;
import xaos.tiles.entities.living.heroes.Hero;
import xaos.utils.Messages;
import xaos.utils.Point3DShort;

/**
 * Menu entries for heroes
 */
public final class HeroMenu {

    private HeroMenu() {
    }

    /**
     * Fills a contextual menú refering heros of a cell
     *
     * @param cell
     * @param sm
     */
    public static void fillMenu(Cell cell, SmartMenu sm) {
        Point3DShort p3d = cell.getCoordinates();
        if (cell.containsSpecificLiving(LivingEntity.TYPE_HERO) != null) {
            Hero hero;
            LivingEntity le;
            LivingEntityManagerItem lemi;
            ArrayList<LivingEntity> alLivings = cell.getLivings();
            if (alLivings != null) {
                for (int i = 0; i < alLivings.size(); i++) {
                    le = alLivings.get(i);
                    lemi = LivingEntityManager.getItem(le.getIniHeader());
                    if (lemi.getType() == LivingEntity.TYPE_HERO) {
                        hero = (Hero) le;
                        // Debug
                        if (TownsProperties.DEBUG_MODE) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Task ID: " + hero.getHeroData().getHeroTask().getTaskID(), null, null, null, null, p3d.toPoint3D())); //$NON-NLS-1$
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "Exploring counter: " + hero.getHeroData().getExploringCounter(), null, null, null, null, p3d.toPoint3D())); //$NON-NLS-1$
                        }

                        // Información del héroe
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, hero.getCitizenData().getFullName(), null, null, null, null, null, Color.YELLOW));
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, Messages.getString("Hero.4") + hero.getHeroData().getLevel() + " (" + hero.getHeroData().getXp() + Messages.getString("Hero.5") + hero.getHeroData().getXpPCT() + "%)", null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, hero.getLivingEntityData().toString(), null, null, null));
                        MilitaryItem mi = hero.getEquippedData().getHead();
                        if (mi != null) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, mi.getTileName(), null, null, null, null, null, Color.GRAY));
                        }
                        mi = hero.getEquippedData().getBody();
                        if (mi != null) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, mi.getTileName(), null, null, null, null, null, Color.GRAY));
                        }
                        mi = hero.getEquippedData().getLegs();
                        if (mi != null) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, mi.getTileName(), null, null, null, null, null, Color.GRAY));
                        }
                        mi = hero.getEquippedData().getFeet();
                        if (mi != null) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, mi.getTileName(), null, null, null, null, null, Color.GRAY));
                        }
                        mi = hero.getEquippedData().getWeapon();
                        if (mi != null) {
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, mi.getTileName(), null, null, null, null, null, Color.GRAY));
                        }

                        BountyMenu.fillHero(hero, sm);
                        MarketMenu.fillHero(hero, sm);
                    }
                }
            }
        }
    }
}
