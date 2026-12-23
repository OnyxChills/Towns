package xaos.tiles.terrain;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.util.ArrayList;

import xaos.main.Game;
import xaos.main.GameEvents;
import xaos.main.World;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.stockpiles.Stockpile;
import xaos.tiles.Cell;
import xaos.tiles.entities.items.Item;
import xaos.tiles.entities.items.ItemManager;
import xaos.tiles.entities.items.ItemManagerItem;
import xaos.utils.Messages;
import xaos.utils.Point3DShort;
import xaos.utils.Utils;
import xaos.zones.Zone;

public class Terrain implements Externalizable {

    private static final long serialVersionUID = -1566260935587865427L;

    public static final byte FLUIDS_NONE = 0;
    public static final byte FLUIDS_WATER = 1;
    public static final byte FLUIDS_LAVA = 2;

    public static final byte FLUIDS_COUNT_MAX = 6;
    public static final byte FLUIDS_COUNT_INFINITE = 7;

    private short mineTurns; // If mineTurns reachs 0, cell it's mined

    private byte fluidType;
    private byte fluidCount; // If fluidCount reachs 0, cell hasn't fluids

    private short terrainID; // Para el tipo de terreno
    private transient short terrainTileID; // Para el tile (esto es por si tiene slopes o lo que sea)

    public Terrain() {
    }

    public Terrain(String iniHeader) {
        setTerrainID(TerrainManager.getItem(iniHeader).getTerrainID());
        setTerrainTileID(getTerrainID() * TerrainManager.SLOPES_INIHEADER.length);
    }

    public void refreshTransients() {
        setTerrainTileID(getTerrainID() * TerrainManager.SLOPES_INIHEADER.length);
    }

    public int getMineTurns() {
        return mineTurns;
    }

    public void setMineTurns(int mineTurns) {
        this.mineTurns = (short) mineTurns;
    }

    /**
     * Mina la celda actual y si ha acabado sacamos el material
     *
     * @param world
     * @param x
     * @param y
     * @param z
     */
    public void mine(short x, short y, short z, boolean bMineLadder) {
        if (getMineTurns() > 0) {
            setMineTurns(getMineTurns() - 1);

            if (getMineTurns() % 5 == 0) {
                GameEvents.sound(GameEvents.SOUND_MINE, z);
            }

            if (getMineTurns() <= 0) {
                // Mined !!
                Cell currentCell = World.getCell(x, y, z);
                Cell cellOver = null;
                currentCell.setMined(true);
                currentCell.setBlocky(false);

                // Vamos a diggear también la casilla de justo arriba
                if (z > 0) {
                    cellOver = World.getCell(x, y, z - 1);
                    cellOver.setDiscovered(true);
                    cellOver.setDigged(true);

                    // Creamos raw material en la casilla
                    if (!bMineLadder) {
                        Item rm = createDrop(currentCell.getTerrain(), x, y, z);
                        if (rm != null) {
                            rm.init(x, y, z);
                            rm.setOperative(true);
                            currentCell.setEntity(rm);
                        }
                    }
                }

                // Slopes de ella, la de arriba y las adyacentes
                for (short i = -1; i <= 1; i++) {
                    for (short j = -1; j <= 1; j++) {
                        for (short k = 0; k <= 1; k++) {
                            Terrain.checkSlope(World.getCells(), (short) (x + i), (short) (y + j), (short) (z + k));
                            Game.getWorld().addFluidCellToProcess(x + i, y + j, z + k, false);
                        }
                    }
                }
                Game.getWorld().addFluidCellToProcess(x, y, z - 1, false);
                Game.getWorld().addFluidCellToProcess(x, y, z + 1, false);

                // Discovered a las adyacentes
                discoverNeighbours(x, y, z);
                if (z > 0) {
                    discoverNeighbours(x, y, z - 1);
                }

                // Discovered abajo si la celda está minada
                if (z < (World.MAP_DEPTH - 1)) {
                    Cell cell = World.getCell(x, y, z + 1);
                    cell.setDiscovered(true);
                    discoverNeighbours(x, y, z + 1);
                }

                if (z > 0) {
                    // Si la casilla de arriba está digged las cosas deben caer
                    cellOver.fallThings();
                }

                // Añadimos el item de la celda de arriba (si tiene) a la lista de items posibles a caer, tambien los de los lados (por si tienen glue)
                Item item;
                if (z > 0) {
                    item = cellOver.getItem();
                    if (item != null) {
                        World.addFallItem(item.getID());
                    }
                }
                if (x > 0) {
                    item = World.getCell(x - 1, y, z).getItem();
                    if (item != null) {
                        World.addFallItem(item.getID());
                    }
                }
                if (x < (World.MAP_WIDTH - 1)) {
                    item = World.getCell(x + 1, y, z).getItem();
                    if (item != null) {
                        World.addFallItem(item.getID());
                    }
                }
                if (y > 0) {
                    item = World.getCell(x, y - 1, z).getItem();
                    if (item != null) {
                        World.addFallItem(item.getID());
                    }
                }
                if (y < (World.MAP_HEIGHT - 1)) {
                    item = World.getCell(x, y + 1, z).getItem();
                    if (item != null) {
                        World.addFallItem(item.getID());
                    }
                }

                // Si no mina en la planta (floor) más baja descubrimos una nueva planta (floor)
                Game.getWorld().discoverFloor(z);

                if (z > 0) {
                    // Si ha diggeado en una stockpile le quitamos el flag
                    Stockpile.deleteStockpilePoint(x, y, (short) (z - 1));

                    // Si ha diggeado en una zone le quitamos el flag
                    Zone.deleteZonePoint(x, y, z - 1);
                }

                // Minimap reload
                GameEvents.levelChanged(z);
                GameEvents.levelChanged(z - 1);

                if (bMineLadder) {
                    // Antes de minar miro si es un mine a ladder y pillo el ItemManagerItem, ya que luego quizá la celda se ha convertido en AIR debido a otras tareas o lo que sea
                    ItemManagerItem imiLadder = null;
                    // Bingo, creamos el item si se puede
                    String sLadderItem = TerrainManager.getItemByID(currentCell.getTerrain().getTerrainID()).getLadderItem();
                    if (sLadderItem != null) {
                        imiLadder = ItemManager.getItem(sLadderItem);

                        if (Item.isCellAvailableForItem(imiLadder, x, y, z, true, true)) {
                            Item itemLadder = Item.createItem(imiLadder);
                            itemLadder.setOperative(true);
                            itemLadder.setLocked(true);
                            itemLadder.init(x, y, z);
                            currentCell.setEntity(itemLadder);
                        }
                    }
                }

                // Cambiamos el tipo a AIR (al final por si el mine suelta un drop o por si metemos un ladder)
                setTerrainID(TerrainManagerItem.TERRAIN_AIR_ID);
                setTerrainTileID(TerrainManagerItem.TERRAIN_AIR_ID * TerrainManager.SLOPES_INIHEADER.length);

                // Accesing points para las tareas de MINE pueden haber cambiado
                Game.getWorld().getTaskManager().setReCheckMinePlaces(true);

                // ShouldPaintUnders
                Cell.setShouldPaintUnders(World.getCells(), x, y, z);

                // Shadows
                Cell.generateFullShadows(x, y, z);

                // Light
                Cell.generateLightsItemRemovedCellMined(x, y, z, ItemManagerItem.MAX_LIGHT_RADIUS);

                // Open cell
                Cell.generateOpen(World.getCells(), x, y);

                // ShouldPaintUnders 2 (potser pot anar a dalt, per si acàs no li poso :D )
                if (z < (World.MAP_DEPTH - 1)) {
                    Cell.setShouldPaintUnders(World.getCells(), x, y, (short) (z + 1));
                }

                // ASZID
                if (z > 0) {
                    cellOver.setAstarZoneID(-1);
                    //if (!Cell.splitTrickZoneID (x, y, z - 1)) {
                    World.setRecheckASZID(true);
                    //}
                }
                Cell.mergeZoneID(x, y, z, false);
            }
        }
    }

    public static void discoverNeighbours(int x, int y, int z) {
        if (x > 0) {
            World.getCell(x - 1, y, z).setDiscovered(true);
            if (y > 0) {
                World.getCell(x - 1, y - 1, z).setDiscovered(true);
            }
            if (y < (World.MAP_HEIGHT - 1)) {
                World.getCell(x - 1, y + 1, z).setDiscovered(true);
            }
        }

        if (y > 0) {
            World.getCell(x, y - 1, z).setDiscovered(true);
        }

        if (y < (World.MAP_HEIGHT - 1)) {
            World.getCell(x, y + 1, z).setDiscovered(true);
        }

        if (x < (World.MAP_WIDTH - 1)) {
            World.getCell(x + 1, y, z).setDiscovered(true);
            if (y > 0) {
                World.getCell(x + 1, y - 1, z).setDiscovered(true);
            }
            if (y < (World.MAP_HEIGHT - 1)) {
                World.getCell(x + 1, y + 1, z).setDiscovered(true);
            }
        }
    }

    public int getFluidType() {
        return fluidType;
    }

    public void setFluidType(int fluidType) {
        this.fluidType = (byte) fluidType;
    }

    public int getFluidCount() {
        return fluidCount;
    }

    /**
     * @param fluidCount
     */
    public void setFluidCount(int fluidCount) {
        this.fluidCount = (byte) fluidCount;
    }

    public boolean hasFluids() {
        return getFluidCount() > 0;
    }

    public void setTerrainID(int terrainID) {
        this.terrainID = (short) terrainID;
    }

    public int getTerrainID() {
        return terrainID;
    }

    public void setTerrainTileID(int terrainTileID) {
        this.terrainTileID = (short) terrainTileID;
    }

    public int getTerrainTileID() {
        return terrainTileID;
    }

//	public static SmartMenu createMenuGods (SmartMenu smParent) {
//		SmartMenu menuChangeGodStatus = new SmartMenu (SmartMenu.TYPE_MENU, "Change god status", smParent, null, null); //$NON-NLS-1$
//		ArrayList<GodData> alGods = Game.getWorld ().getGods ();
//
//		if (alGods != null) {
//			for (int i = 0; i < alGods.size (); i++) {
//				SmartMenu smGod = new SmartMenu (SmartMenu.TYPE_MENU, alGods.get (i).getFullName (), menuChangeGodStatus, null, null);
//				smGod.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, "-5 status", null, CommandPanel.COMMAND_GOD_STATUS_LOWER_5, alGods.get (i).getGodID (), null, null)); //$NON-NLS-1$ //$NON-NLS-2$
//				smGod.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, "+5 status", null, CommandPanel.COMMAND_GOD_STATUS_RAISE_5, alGods.get (i).getGodID (), null, null)); //$NON-NLS-1$ //$NON-NLS-2$
//				smGod.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
//				smGod.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Terrain.8"), null, CommandPanel.COMMAND_BACK, null));
//				menuChangeGodStatus.addItem (smGod);
//			}
//		}
//
//		menuChangeGodStatus.addItem (new SmartMenu (SmartMenu.TYPE_TEXT, null, null, null, null));
//		menuChangeGodStatus.addItem (new SmartMenu (SmartMenu.TYPE_ITEM, Messages.getString ("Terrain.8"), smParent, CommandPanel.COMMAND_BACK, null)); //$NON-NLS-1$
//
//		return menuChangeGodStatus;
//	}

    public static Item createDrop(Terrain terrain, int x, int y, int z) {
        TerrainManagerItem tmi = TerrainManager.getItemByID(terrain.getTerrainID());
        if (tmi != null && tmi.getDrop() != null) {
            if (Utils.getRandomBetween(1, 100) <= tmi.getDropPCT()) {
                ItemManagerItem imi = ItemManager.getItem(tmi.getDrop());
//				if (Item.isCellAvailableForItem (imi, x, y, z, false, true)) {
                return Item.createItem(imi);
//				}
            }
        }

        return null;
    }

    /**
     * Indica si en la casilla pasada se puede ir hacia arriba
     *
     * @param p3d
     * @return
     */
    public static boolean canGoUp(Point3DShort p3d) {
        return canGoUp(p3d.x, p3d.y, p3d.z);
    }

    /**
     * Indica si en la casilla pasada se puede ir hacia arriba
     *
     * @param x
     * @param y
     * @param z
     * @return
     */
    public static boolean canGoUp(int x, int y, int z) {
        if (z <= 0) {
            return false;
        }

		// Podrá ir hacia arriba si aquí hay una escalera operativa y arriba está digado
        // (ESTO YA NO APLICA) También puede ir hacia arriba si arriba hay una escalera operativa esta digado y aquí está minado
        // Up
        Cell cell = World.getCell(x, y, z - 1);
        if (!cell.isDiscovered() || !cell.isDigged()) {
            return false;
        }
        // Cell
        cell = World.getCell(x, y, z);
        if (!cell.isDiscovered()) { /* || !cell.getTerrain ().isMined ()) {  --- No hace falta mirar el mined pq ya se ha mirado digged arriba*/

            return false;
        }

        // Se cumplen los prerequisitos, sólo nos falta mirar que aquí o arriba haya escalera (SÓLO AQUÍ, ARRIBA YA NO APLICA)
        Item item = cell.getItem();
        if (item != null && item.isOperative() && item.isLocked()) {
            if (ItemManager.getItem(item.getIniHeader()).isZoneMergerUp()) {
                return true;
            }
        }

		// item = cellUp.getItem ();
        // if (item != null && item.isOperative () && item.isLocked ()) {
        // if (ItemManager.getItem (item.getIniHeader ()).isZoneMergerUpDown ()) {
        // return true;
        // }
        // }
        return false;
    }

    /**
     * Indica si en la casilla pasada se puede ir hacia abajo
     *
     * @param p3d
     * @return
     */
    public static boolean canGoDown(Point3DShort p3d) {
        return canGoDown(p3d.x, p3d.y, p3d.z);
    }

    /**
     * Indica si en la casilla pasada se puede ir hacia abajo
     *
     * @param x
     * @param y
     * @param z
     * @return
     */
    public static boolean canGoDown(int x, int y, int z) {
        if (z >= (World.MAP_DEPTH - 1)) {
            return false;
        }

		// Podrá ir hacia abajo si aquí hay una escalera operativa, está digado y abajo está minado (ESTO YA NO APLICA)
        // También puede ir hacia abajo si abajo hay una escalera operativa esta minado (se presupone) y aquí está digado
        // Cell
        Cell cell = World.getCell(x, y, z);
        if (!cell.isDiscovered() || !cell.isDigged()) {
            return false;
        }
        // Down
        cell = World.getCell(x, y, z + 1);
        if (!cell.isDiscovered()) { // || !cell.getTerrain ().isMined ()) { --- no hace falta mirar mined pq se ha mirado "digged" arriba
            return false;
        }

		// Se cumplen los prerequisitos, sólo nos falta mirar que aquí o abajo haya escalera (SÓLO ABAJO)
        // Item item = cell.getItem ();
        // if (item != null && item.isOperative () && item.isLocked ()) {
        // if (ItemManager.getItem (item.getIniHeader ()).isZoneMergerUpDown ()) {
        // return true;
        // }
        // }
        Item item = cell.getItem();
        if (item != null && item.isOperative() && item.isLocked()) {
            if (ItemManager.getItem(cell.getEntity().getIniHeader()).isZoneMergerUp()) {
                return true;
            }
        }

        return false;
    }

    public static void checkSlope(Cell[][][] cells, short x, short y, short z) {
        if (!Utils.isInsideMap(x, y, z)) {
            return;
        }

        StringBuffer buffer;
        Cell cellCurrent = cells[x][y][z];
        if (!cellCurrent.isMined()) {
            Cell cell;
            // Miramos que gráfico usar
            buffer = new StringBuffer("_"); //$NON-NLS-1$
            if (y > 0) {
                cell = cells[x][y - 1][z];
                if (!cell.isDiscovered() || !cell.isMined()) {
                    buffer.append('N');
                }
            } else {
                buffer.append('N');
            }
            if (y < (World.MAP_HEIGHT - 1)) {
                cell = cells[x][y + 1][z];
                if (!cell.isDiscovered() || !cell.isMined()) {
                    buffer.append('S');
                }
            } else {
                buffer.append('S');
            }
            if (x < (World.MAP_WIDTH - 1)) {
                cell = cells[x + 1][y][z];
                if (!cell.isDiscovered() || !cell.isMined()) {
                    buffer.append('E');
                }
            } else {
                buffer.append('E');
            }
            if (x > 0) {
                cell = cells[x - 1][y][z];
                if (!cell.isDiscovered() || !cell.isMined()) {
                    buffer.append('W');
                }
            } else {
                buffer.append('W');
            }

            if (buffer.length() == 5) {
				// Interiors
                // Miramos donde hay "huecos" en las diagonales
                // Noroeste (N)
                if (x > 0 && y > 0) {
                    cell = cells[x - 1][y - 1][z];
                    if (cell.isDiscovered() && cell.isMined()) {
                        buffer.setCharAt(1, 'n');
                    }
                }
                // Sureste (S)
                if (x < (World.MAP_WIDTH - 1) && y < (World.MAP_HEIGHT - 1)) {
                    cell = cells[x + 1][y + 1][z];
                    if (cell.isDiscovered() && cell.isMined()) {
                        buffer.setCharAt(2, 's');
                    }
                }
                // Noreste (E)
                if (x < (World.MAP_WIDTH - 1) && y > 0) {
                    cell = cells[x + 1][y - 1][z];
                    if (cell.isDiscovered() && cell.isMined()) {
                        buffer.setCharAt(3, 'e');
                    }
                }
                // Suroeste (W)
                if (x > 0 && y < (World.MAP_HEIGHT - 1)) {
                    cell = cells[x - 1][y + 1][z];
                    if (cell.isDiscovered() && cell.isMined()) {
                        buffer.setCharAt(4, 'w');
                    }
                }
            }

            if (buffer != null) {
                int iIndex = 0;
                String sIniHeader = buffer.toString();
                for (int i = 1; i < TerrainManager.SLOPES_INIHEADER.length; i++) {
                    if (sIniHeader.equals(TerrainManager.SLOPES_INIHEADER[i])) {
                        iIndex = i;
                        break;
                    }
                }
                if (iIndex != 0) {
                    cellCurrent.getTerrain().setTerrainTileID(cellCurrent.getTerrain().getTerrainID() * TerrainManager.SLOPES_INIHEADER.length + iIndex);
                    //terrain.setTerrainTileID (terrain.getTerrainTileID () + iIndex);
                }
            }
        }
    }

    /**
     * Cambia los gráficos de todas las celdas según las adyacentes (slopes
     * outside)
     *
     * @param cells
     */
    public static void changeSlopes(Cell[][][] cells) {
        for (short x = 0; x < World.MAP_WIDTH; x++) {
            for (short y = 0; y < World.MAP_HEIGHT; y++) {
                for (short z = 1; z < World.MAP_DEPTH; z++) {
                    checkSlope(cells, x, y, z);
                }
            }
        }
    }

    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        mineTurns = in.readShort();
        fluidType = (byte) in.readShort();
        fluidCount = (byte) in.readShort();
        terrainID = in.readShort();
    }

    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeShort(mineTurns);
        out.writeShort(fluidType);
        out.writeShort(fluidCount);
        out.writeShort(terrainID);
    }
}
