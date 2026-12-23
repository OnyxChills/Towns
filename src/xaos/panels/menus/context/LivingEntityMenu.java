package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.TownsProperties;
import xaos.actions.ActionManager;
import xaos.actions.ActionManagerItem;
import xaos.data.CaravanData;
import xaos.data.EffectData;
import xaos.effects.EffectManager;
import xaos.main.Game;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.Cell;
import xaos.tiles.entities.living.Citizen;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.tiles.entities.living.LivingEntityManagerItem;
import xaos.tiles.entities.living.enemies.Enemy;
import xaos.tiles.entities.living.heroes.Hero;
import xaos.utils.Messages;

/**
 * Menu entries for everything that lives
 */
public final class LivingEntityMenu {

    private LivingEntityMenu() {
    }

	/**
	 * Fills a contextual menú refering a living entity of a cell
	 * 
	 * @param cell
	 * @param sm
	 */
	public static void fillMenu (Cell cell, SmartMenu sm) {
		CitizenMenu.fillMenu (cell, sm);
		HeroMenu.fillMenu (cell, sm);
		EnemyMenu.fillMenu (cell, sm);

		ArrayList<LivingEntity> alLivings = cell.getLivings ();

		if (alLivings != null) {
			LivingEntity le;
			LivingEntityManagerItem lemi;
			for (int liv = 0; liv < alLivings.size (); liv++) {
				le = alLivings.get (liv);
				lemi = LivingEntityManager.getItem (le.getIniHeader ());
				if (TownsProperties.DEBUG_MODE) {
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "ID: " + le.getID () + " (" + le.getIniHeader () + ")", null, null, null)); //$NON-NLS-1$  //$NON-NLS-2$  //$NON-NLS-3$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "path size: " + le.getPath ().size (), null, null, null)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "path pos. offset: " + le.getPositionOffset ().x + "," + le.getPositionOffset ().y, null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "path pos. offset constant: " + le.getPositionOffsetConstants ().x + "," + le.getPositionOffsetConstants ().y, null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Focus: " + le.getFocusData ().getEntityID (), null, null, null)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "LOS: " + le.getLivingEntityData ().getLOSCurrent (), null, null, null)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "HPs " + le.getLivingEntityData ().getHealthPoints () + "/" + le.getLivingEntityData ().getHealthPointsMAXCurrent (), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Defense " + le.getLivingEntityData ().getDefenseCurrent (), null, null, null)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Damage " + le.getLivingEntityData ().getDamageCurrent (), null, null, null)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "attackSpeed " + le.getAttackSpeedCounter () + "/" + le.getLivingEntityData ().getAttackSpeedCurrent (), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "walkSpeed" + le.getWalkSpeedCounter () + "/" + le.getLivingEntityData ().getWalkSpeedCurrent (), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "movePCT " + le.getLivingEntityData ().getMovePCTCurrent () + "/" + le.getLivingEntityData ().getMovePCTBase (), null, null, null)); //$NON-NLS-1$ //$NON-NLS-2$
					if (le.getFoodNeededTurns () != 0) {
						sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "foodNeededTurns " + le.getFoodNeededTurns (), null, null, null)); //$NON-NLS-1$
					}
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Num in world (discovered): " + LivingEntity.getNumLivings (le.getIniHeader (), true), null, null, null)); //$NON-NLS-1$
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "Num in world (undiscovered): " + LivingEntity.getNumLivings (le.getIniHeader (), false), null, null, null)); //$NON-NLS-1$
					if (lemi.getType () == LivingEntity.TYPE_ENEMY) {
						Enemy enemy = (Enemy) le;
						if (enemy.getSiegeData () != null) {
							sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "siegeType " + enemy.getSiegeData ().getType (), null, null, null)); //$NON-NLS-1$
							sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, "siegecount " + enemy.getSiegeData ().getCount (), null, null, null)); //$NON-NLS-1$
						}
					}

				}

				// Effects
				if (le.getLivingEntityData ().getEffects ().size () > 0) {
					StringBuffer sBuffer = new StringBuffer ();
					EffectData eData;
					for (int e = 0; e < le.getLivingEntityData ().getEffects ().size (); e++) {
						eData = le.getLivingEntityData ().getEffects ().get (e);
						sBuffer.append (EffectManager.getItem (eData.getEffectID ()).getName ());
						if ((e + 1) < le.getLivingEntityData ().getEffects ().size ()) {
							sBuffer.append (", "); //$NON-NLS-1$
						}
					}

					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, Messages.getString ("LivingEntity.7") + sBuffer.toString (), null, null, null, null, null, Color.ORANGE)); //$NON-NLS-1$
				}

				// Actions
				if (lemi.hasActions ()) {
					ActionManagerItem ami;
					for (int j = 0; j < lemi.getActions ().size (); j++) {
						ami = ActionManager.getItem (lemi.getActions ().get (j));
						sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, ami.getName () + " " + lemi.getName ().toLowerCase (), null, CommandPanel.COMMAND_CUSTOM_ACTION_DIRECT_LIVING, ami.getId (), Integer.toString (le.getID ()))); //$NON-NLS-1$
					}
					sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
				}

				// Caravan
				if (lemi.getCaravan () != null && Game.getWorld ().getCurrentCaravanData () != null) {
					Game.getWorld ().getCurrentCaravanData ().updateCaravanStatus ();
					if (Game.getWorld ().getCurrentCaravanData ().getStatus () == CaravanData.STATUS_IN_PLACE) {
						sm.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("LivingEntity.9"), null, CommandPanel.COMMAND_TRADE, null)); //$NON-NLS-1$
						sm.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
					}
				}
			}
		}
	}
}
