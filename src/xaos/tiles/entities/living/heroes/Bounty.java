package xaos.tiles.entities.living.heroes;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

/**
 * Coins that the town offers for one monster. The bounty holds the coins until
 * a hero earns them or the town gets them back.
 */
public final class Bounty implements Externalizable {

    private static final long serialVersionUID = 4127736650911820345L;

    public static final int NO_HUNTER = -1;

    private int monsterID;
    private String monsterName;
    private int coins;
    private int hunterID = NO_HUNTER;
    private boolean monsterDead; // The hunter still has to collect the coins

    public Bounty() {
    }

    public Bounty(int monsterID, String monsterName, int coins) {
        this.monsterID = monsterID;
        this.monsterName = monsterName;
        this.coins = coins;
    }

    public int getMonsterID() {
        return monsterID;
    }

    public String getMonsterName() {
        return monsterName;
    }

    public int getCoins() {
        return coins;
    }

    public void addCoins(int extraCoins) {
        coins += extraCoins;
    }

    public int getHunterID() {
        return hunterID;
    }

    public void setHunterID(int hunterID) {
        this.hunterID = hunterID;
    }

    public boolean hasHunter() {
        return hunterID != NO_HUNTER;
    }

    public boolean isMonsterDead() {
        return monsterDead;
    }

    public void setMonsterDead(boolean monsterDead) {
        this.monsterDead = monsterDead;
    }

    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        monsterID = in.readInt();
        monsterName = (String) in.readObject();
        coins = in.readInt();
        hunterID = in.readInt();
        monsterDead = in.readBoolean();
    }

    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeInt(monsterID);
        out.writeObject(monsterName);
        out.writeInt(coins);
        out.writeInt(hunterID);
        out.writeBoolean(monsterDead);
    }
}
