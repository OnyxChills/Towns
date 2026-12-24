package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.panels.menus.SmartMenu;
import xaos.tiles.entities.living.heroes.Hero;
import xaos.tiles.entities.living.heroes.HeroTask;
import xaos.tiles.entities.living.heroes.Market;
import xaos.utils.Messages;
import xaos.zones.Zone;

/**
 * Menu entries for the market, where heroes buy their gear
 */
final class MarketMenu {

    private static final int MAX_LINES = 10;

    private MarketMenu() {
    }

    /**
     * What is for sale, with the prices for heroes
     */
    static void fillMarket(Zone market, SmartMenu sm) {
        ArrayList<Market.Goods> goods = Market.getGoods(market);
        if (goods.isEmpty()) {
            addText(sm, Messages.getString("Market.Menu.Empty"), Color.GRAY); //$NON-NLS-1$
            return;
        }

        addText(sm, Messages.getString("Market.Menu.ForSale"), Color.YELLOW); //$NON-NLS-1$
        for (int i = 0; i < goods.size() && i < MAX_LINES; i++) {
            addText(sm, Messages.getString("Market.Menu.Goods", goods.get(i).getItem().getExtendedTilename(), goods.get(i).getPrice()), null); //$NON-NLS-1$
        }
        if (goods.size() > MAX_LINES) {
            addText(sm, Messages.getString("Market.Menu.More", goods.size() - MAX_LINES), Color.GRAY); //$NON-NLS-1$
        }
    }

    /**
     * What the hero is going to buy, or what they save for
     */
    static void fillHero(Hero hero, SmartMenu sm) {
        if (hero.getHeroData().getHeroTask().getTaskID() == HeroTask.TASK_SHOPPING) {
            addText(sm, Messages.getString("Market.Menu.Shopping"), Color.GREEN); //$NON-NLS-1$
            return;
        }

        Market.Goods goal = Market.getSavingGoal(hero);
        if (goal != null) {
            int missing = goal.getPrice() - hero.getHeroData().getCoins();
            addText(sm, Messages.getString("Market.Menu.Saving", goal.getItem().getTileName(), missing), Color.GRAY); //$NON-NLS-1$
        }
    }

    private static void addText(SmartMenu sm, String text, Color color) {
        sm.addItem(new SmartMenu(SmartMenu.TYPE_TEXT, text, null, null, null, null, null, color));
    }
}
