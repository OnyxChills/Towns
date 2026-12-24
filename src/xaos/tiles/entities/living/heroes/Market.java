package xaos.tiles.entities.living.heroes;

import java.util.ArrayList;

import xaos.caravans.PricesManager;
import xaos.main.Game;
import xaos.main.World;
import xaos.tiles.Cell;
import xaos.tiles.entities.items.Container;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.tiles.entities.items.military.MilitaryItem;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.tiles.entities.living.LivingEntityManagerItem;
import xaos.utils.Point3DShort;
import xaos.utils.Utils;
import xaos.zones.Zone;

/**
 * The market zone, where heroes buy the weapons and armor that the villagers
 * make. What lies on its floor or in its containers is for sale.
 */
public final class Market {

    private static final String MARKET_ZONE = "zmarket"; //$NON-NLS-1$

    // Heroes pay less than caravans, or they could never afford anything
    private static final int GEAR_PRICE_DIVISOR = 4;
    private static final int MEAL_PRICE_DIVISOR = 20;

    /**
     * Something for sale, and where it is
     */
    public static final class Goods {

        private final MilitaryItem item;
        private final Container container;
        private final Point3DShort place;

        private Goods(MilitaryItem item, Container container, Point3DShort place) {
            this.item = item;
            this.container = container;
            this.place = place;
        }

        public MilitaryItem getItem() {
            return item;
        }

        /**
         * @return null if the item lies on the floor
         */
        Container getContainer() {
            return container;
        }

        Point3DShort getPlace() {
            return place;
        }

        public int getPrice() {
            return Math.max(1, PricesManager.getPrice(item) / GEAR_PRICE_DIVISOR);
        }
    }

    private Market() {
    }

    public static boolean isMarket(Zone zone) {
        return zone != null && MARKET_ZONE.equals(zone.getIniHeader());
    }

    public static boolean isMarket(Cell cell) {
        return cell.hasZone() && isMarket(Zone.getZone(cell.getZoneID()));
    }

    static int getMealPrice(ItemManagerItem food) {
        return Math.max(1, PricesManager.getPrice(food.getIniHeader()) / MEAL_PRICE_DIVISOR);
    }

    public static ArrayList<Goods> getGoods(Zone market) {
        ArrayList<Goods> goods = new ArrayList<Goods>();
        for (Point3DShort place : market.getPoints()) {
            Item item = World.getCell(place).getItem();
            if (item instanceof MilitaryItem) {
                goods.add(new Goods((MilitaryItem) item, null, place));
            } else if (item != null && ItemManager.getItem(item.getIniHeader()).isContainer()) {
                Container container = Game.getWorld().getContainer(item.getID());
                if (container == null) {
                    continue;
                }
                for (Item inside : container.getItemsInside()) {
                    if (inside instanceof MilitaryItem) {
                        goods.add(new Goods((MilitaryItem) inside, container, place));
                    }
                }
            }
        }
        return goods;
    }

    /**
     * @return the best improvement that the hero can reach and pay, or null
     */
    static Goods getPurchase(Hero hero) {
        return getBest(hero, hero.getHeroData().getCoins());
    }

    /**
     * @return the best improvement for the hero if they can't pay it yet, or null
     */
    public static Goods getSavingGoal(Hero hero) {
        Goods best = getBest(hero, Integer.MAX_VALUE);
        return best == null || best.getPrice() <= hero.getHeroData().getCoins() ? null : best;
    }

    private static Goods getBest(Hero hero, int coins) {
        Goods best = null;
        int bestGain = 0;
        int bestDistance = 0;
        for (Zone zone : Game.getWorld().getZones()) {
            if (!isMarket(zone)) {
                continue;
            }
            for (Goods goods : getGoods(zone)) {
                int gain = getGain(hero, goods.getItem());
                if (gain < Math.max(1, bestGain) || goods.getPrice() > coins || !isUseful(hero, goods)) {
                    continue;
                }
                int distance = Utils.getDistance(hero.getCoordinates(), goods.getPlace());
                if (gain > bestGain || distance < bestDistance) {
                    best = goods;
                    bestGain = gain;
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    private static boolean isUseful(Hero hero, Goods goods) {
        LivingEntityManagerItem lemi = LivingEntityManager.getItem(hero.getIniHeader());
        return MilitaryItem.isAllowed(lemi, goods.getItem())
                && World.getCell(goods.getPlace()).getAstarZoneID() == World.getCell(hero.getCoordinates()).getAstarZoneID()
                && LivingEntity.isCellAllowed(goods.getPlace());
    }

    /**
     * How many levels better than what the hero wears there. Bare hands or
     * skin count as level 0, so anything is better than nothing.
     */
    private static int getGain(Hero hero, MilitaryItem item) {
        ItemManagerItem imi = ItemManager.getItem(item.getIniHeader());
        MilitaryItem worn = hero.getEquippedData().getLocation(imi.getLocation());
        return worn == null ? Math.max(1, imi.getLevel()) : imi.getLevel() - ItemManager.getItem(worn.getIniHeader()).getLevel();
    }
}
