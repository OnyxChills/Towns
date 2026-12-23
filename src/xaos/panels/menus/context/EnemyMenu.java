package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.TownsProperties;
import xaos.actions.ActionManager;
import xaos.actions.ActionManagerItem;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.Cell;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.tiles.entities.living.LivingEntityManagerItem;
import xaos.tiles.entities.living.enemies.Enemy;
import xaos.utils.Point3D;

/**
 * Menu entries for enemies
 */
public final class EnemyMenu {

    private EnemyMenu() {
    }

    /**
     * Fills a contextual menú refering an enemy of a cell
     *
     * @param cell
     * @param sm
     */
    public static void fillMenu(Cell cell, SmartMenu sm) {
        Enemy enemy;
        LivingEntity le;
        LivingEntityManagerItem lemi;

        Point3D p3d = cell.getCoordinates().toPoint3D();
        ArrayList<LivingEntity> alLivings = cell.getLivings();

        if (alLivings != null) {
            for (int liv = 0; liv < alLivings.size(); liv++) {
                le = alLivings.get(liv);
                lemi = LivingEntityManager.getItem(le.getIniHeader());
                if (lemi.getType() == LivingEntity.TYPE_ENEMY) {
                    enemy = (Enemy) le;

                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, le.getLivingEntityData().getName(), null, null, null, null, null, Color.YELLOW)); //$NON-NLS-1$

                    // Actions
                    if (lemi.hasActions()) {
                        ActionManagerItem ami;
                        for (int j = 0; j < lemi.getActions().size(); j++) {
                            ami = ActionManager.getItem(lemi.getActions().get(j));
                            sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, ami.getName() + " " + lemi.getName().toLowerCase(), null, CommandPanel.COMMAND_CUSTOM_ACTION, ami.getId(), Integer.toString(enemy.getID()), p3d)); //$NON-NLS-1$
                        }
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "", null, null, null)); //$NON-NLS-1$
                    }
                    if (TownsProperties.DEBUG_MODE && enemy.getSiegeData() != null) {
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "siegeType " + enemy.getSiegeData().getType(), null, null, null, null, p3d)); //$NON-NLS-1$
                        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, "siegeCount " + enemy.getSiegeData().getCount(), null, null, null, null, p3d)); //$NON-NLS-1$
                    }

                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, le.getLivingEntityData().toString(), null, null, null));
                    if (cell.isDiscovered()) {
                        BountyMenu.fillEnemy(enemy, sm);
                    }
                    sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, null, null, null, null));
                }
            }
        }
    }
}
