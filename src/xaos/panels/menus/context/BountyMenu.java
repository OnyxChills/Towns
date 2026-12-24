package xaos.panels.menus.context;

import java.awt.Color;

import xaos.main.Game;
import xaos.main.World;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.entities.living.enemies.Enemy;
import xaos.tiles.entities.living.heroes.Bounty;
import xaos.tiles.entities.living.heroes.BountyBoard;
import xaos.tiles.entities.living.heroes.BountyOpinion;
import xaos.tiles.entities.living.heroes.Hero;
import xaos.utils.Messages;

/**
 * Menu entries for the bounties on monsters
 */
final class BountyMenu {

    private static final int[] PRICES = {5, 10, 25, 50, 100};
    private static final int MAX_LINES = 6;

    private BountyMenu() {
    }

    /**
     * Offer, raise or cancel the bounty on a monster, and what the heroes think of it
     */
    static void fillEnemy(Enemy enemy, SmartMenu sm) {
        BountyBoard board = Game.getWorld().getBountyBoard();
        Bounty bounty = board.getByMonster(enemy.getID());

        if (bounty != null) {
            addText(sm, Messages.getString("Bounty.Menu.Current", bounty.getCoins()), Color.ORANGE); //$NON-NLS-1$
            if (bounty.hasHunter()) {
                Hero hunter = (Hero) World.getLivingEntityByID(bounty.getHunterID());
                if (hunter != null) {
                    addText(sm, Messages.getString("Bounty.Menu.Hunter", hunter.getCitizenData().getFullName()), Color.GREEN); //$NON-NLS-1$
                }
            } else {
                addOpinions(board, bounty, sm);
            }
        }

        int coins = Game.getWorld().getCoins();
        if (coins >= PRICES[0]) {
            SmartMenu prices = new SmartMenu(SmartMenu.TYPE_MENU, Messages.getString(bounty == null ? "Bounty.Menu.Offer" : "Bounty.Menu.Raise"), sm, null, null); //$NON-NLS-1$ //$NON-NLS-2$
            for (int price : PRICES) {
                if (price <= coins) {
                    prices.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Bounty.Menu.Coins", price), null, CommandPanel.COMMAND_BOUNTY_OFFER, Integer.toString(enemy.getID()), Integer.toString(price))); //$NON-NLS-1$
                }
            }
            sm.addItem(prices);
        } else if (bounty == null) {
            addText(sm, Messages.getString("Bounty.Menu.NoCoins"), Color.GRAY); //$NON-NLS-1$
        }

        if (bounty != null && !bounty.hasHunter()) {
            sm.addItem(new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Bounty.Menu.Cancel"), null, CommandPanel.COMMAND_BOUNTY_CANCEL, Integer.toString(enemy.getID()))); //$NON-NLS-1$
        }
    }

    /**
     * The hero's coins, and what they think of each bounty
     */
    static void fillHero(Hero hero, SmartMenu sm) {
        BountyBoard board = Game.getWorld().getBountyBoard();
        if (hero.getHeroData().getCoins() > 0) {
            addText(sm, Messages.getString("Bounty.Menu.Purse", hero.getHeroData().getCoins()), null); //$NON-NLS-1$
        }

        Bounty own = board.getByHunter(hero.getID());
        if (own != null) {
            addText(sm, Messages.getString(own.isMonsterDead() ? "Bounty.Menu.Collecting" : "Bounty.Menu.Hunting", own.getMonsterName(), own.getCoins()), Color.GREEN); //$NON-NLS-1$ //$NON-NLS-2$
            return;
        }

        int lines = 0;
        for (Bounty bounty : board.getOpenBounties()) {
            BountyOpinion opinion = bounty.hasHunter() ? null : board.getOpinion(hero, bounty);
            if (opinion != null && lines < MAX_LINES) {
                addOpinion(sm, bounty.getMonsterName() + " (" + bounty.getCoins() + ")", opinion); //$NON-NLS-1$ //$NON-NLS-2$
                lines++;
            }
        }
    }

    private static void addOpinions(BountyBoard board, Bounty bounty, SmartMenu sm) {
        if (World.getHeroIDs().isEmpty()) {
            addText(sm, Messages.getString("Bounty.Menu.NoHeroes"), Color.GRAY); //$NON-NLS-1$
        }

        int lines = 0;
        for (Integer heroID : World.getHeroIDs()) {
            Hero hero = (Hero) World.getLivingEntityByID(heroID);
            BountyOpinion opinion = hero == null ? null : board.getOpinion(hero, bounty);
            if (opinion != null && lines < MAX_LINES) {
                addOpinion(sm, hero.getCitizenData().getFullName(), opinion);
                lines++;
            }
        }
    }

    private static void addOpinion(SmartMenu sm, String who, BountyOpinion opinion) {
        addText(sm, who + ": " + opinion.getReason(), opinion.isAccepted() ? Color.GREEN : Color.GRAY); //$NON-NLS-1$
    }

    private static void addText(SmartMenu sm, String text, Color color) {
        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, text, null, null, null, null, null, color));
    }
}
