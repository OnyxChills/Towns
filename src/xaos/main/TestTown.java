package xaos.main;

import java.util.ArrayList;

import xaos.main.GameView.MessageType;
import xaos.tiles.Cell;
import xaos.tiles.entities.items.Container;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.tiles.entities.items.military.MilitaryItem;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.tiles.entities.living.heroes.Hero;
import xaos.utils.ColorGL;
import xaos.utils.Messages;
import xaos.utils.Point3DShort;
import xaos.zones.Zone;

/**
 * Brings to a new town what takes days of play to get, only for tests
 */
public final class TestTown {

    public static final int COINS = 100;

    private static final int MARKET_SIZE = 3;
    private static final int MARKET_MAX_DISTANCE = 25;
    private static final String[] MARKET_ARMOR = {"leatherarmor", "ironarmor", "bonearmor", "goblinitearmor", "ironhelmet", "bonehelmet", "ironpants", "bonepants", "ironboots", "boneboots"}; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$ //$NON-NLS-5$ //$NON-NLS-6$ //$NON-NLS-7$ //$NON-NLS-8$ //$NON-NLS-9$ //$NON-NLS-10$

    private TestTown() {
    }

    /**
     * A hero with coins to spend, and coins for the town to offer a bounty
     */
    public static void bringHero() {
        Point3DShort place = getTownPlace();
        if (place == null) {
            return;
        }
        String heroID = LivingEntityManager.getRandomItemByType(LivingEntity.TYPE_HERO).getIniHeader();
        Hero hero = (Hero) World.addNewLiving(heroID, LivingEntity.TYPE_HERO, true, place.x, place.y, place.z, true);
        hero.getHeroData().setCoins(COINS);
        Game.getWorld().setCoins(Game.getWorld().getCoins() + COINS);
        GameEvents.message(MessageType.HEROES, hero.getCitizenData().getFullName() + Messages.getString("World.15"), ColorGL.GREEN, place, hero.getID()); //$NON-NLS-1$
    }

    /**
     * A small market near the villagers, with a cabinet full of armor.
     * Heroes arrive with a good weapon, but most of them without any armor.
     */
    public static void openMarket() {
        Point3DShort town = getTownPlace();
        Point3DShort corner = town == null ? null : findMarketPlace(town);
        if (corner == null) {
            GameEvents.message(MessageType.SYSTEM, Messages.getString("TestTown.NoRoom"), ColorGL.ORANGE); //$NON-NLS-1$
            return;
        }

        Zone market = new Zone("zmarket"); //$NON-NLS-1$
        for (int x = 0; x < MARKET_SIZE; x++) {
            for (int y = 0; y < MARKET_SIZE; y++) {
                Point3DShort p3d = Point3DShort.getPoolInstance(corner.x + x, corner.y + y, corner.z);
                market.addPoint(p3d);
                World.getCell(p3d).setZoneID(market.getID());
            }
        }
        Game.getWorld().getZones().add(market);

        Point3DShort middle = Point3DShort.getPoolInstance(corner.x + 1, corner.y + 1, corner.z);
        ItemManagerItem cabinetItem = ItemManager.getItem("armorcabinet"); //$NON-NLS-1$
        Item cabinet = Item.createItem(cabinetItem);
        cabinet.init(middle.x, middle.y, middle.z);
        cabinet.setOperative(true);
        cabinet.setLocked(cabinetItem.isLocked());
        World.getCell(middle).setEntity(cabinet);

        Container container = Game.getWorld().getContainer(cabinet.getID());
        if (container == null) {
            Game.getWorld().addContainer(cabinet.getID());
            container = Game.getWorld().getContainer(cabinet.getID());
        }
        for (String armor : MARKET_ARMOR) {
            container.addItem((MilitaryItem) Item.createItem(ItemManager.getItem(armor)));
        }
        GameEvents.message(MessageType.SYSTEM, Messages.getString("TestTown.Market"), ColorGL.GREEN, middle); //$NON-NLS-1$
    }

    private static Point3DShort getTownPlace() {
        ArrayList<Integer> citizens = World.getCitizenIDs();
        return citizens.isEmpty() ? null : World.getLivingEntityByID(citizens.get(0)).getCoordinates();
    }

    private static Point3DShort findMarketPlace(Point3DShort town) {
        int zoneID = World.getCell(town).getAstarZoneID();
        for (int distance = 2; distance <= MARKET_MAX_DISTANCE; distance++) {
            for (int x = town.x - distance; x <= town.x + distance; x++) {
                for (int y = town.y - distance; y <= town.y + distance; y++) {
                    if (Math.max(Math.abs(x - town.x), Math.abs(y - town.y)) == distance && isFree(x, y, town.z, zoneID)) {
                        return Point3DShort.getPoolInstance(x, y, town.z);
                    }
                }
            }
        }
        return null;
    }

    private static boolean isFree(int cornerX, int cornerY, int z, int zoneID) {
        for (int x = cornerX; x < cornerX + MARKET_SIZE; x++) {
            for (int y = cornerY; y < cornerY + MARKET_SIZE; y++) {
                if (x < 0 || y < 0 || x >= World.MAP_WIDTH || y >= World.MAP_HEIGHT) {
                    return false;
                }
                Cell cell = World.getCell(x, y, z);
                if (cell.getAstarZoneID() != zoneID || !cell.isEmpty() || cell.hasStockPile() || !Zone.isCellAvailableForZone(x, y, z, null)) {
                    return false;
                }
            }
        }
        return true;
    }
}
