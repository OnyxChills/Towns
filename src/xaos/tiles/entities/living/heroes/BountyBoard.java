package xaos.tiles.entities.living.heroes;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.util.ArrayList;

import xaos.main.Game;
import xaos.main.GameEvents;
import xaos.main.GameView.MessageType;
import xaos.main.World;
import xaos.tiles.entities.living.LivingEntity;
import xaos.utils.ColorGL;
import xaos.utils.Messages;
import xaos.utils.Point3DShort;
import xaos.utils.Utils;

/**
 * The bounties of the town. A bounty has one hunter at most, and a hero hunts
 * one bounty at a time.
 */
public final class BountyBoard implements Externalizable {

    private static final long serialVersionUID = 7730215946120583417L;

    // A monster that dies this close to its hunter, of poison for example, counts as theirs
    private static final int HUNTER_NEAR_DISTANCE = 10;

    private ArrayList<Bounty> bounties = new ArrayList<Bounty>();

    public BountyBoard() {
    }

    /**
     * The bounties whose monster is still alive
     */
    public ArrayList<Bounty> getOpenBounties() {
        ArrayList<Bounty> open = new ArrayList<Bounty>();
        for (Bounty bounty : bounties) {
            if (!bounty.isMonsterDead()) {
                open.add(bounty);
            }
        }
        return open;
    }

    /**
     * @return the bounty on a living monster, or null
     */
    public Bounty getByMonster(int monsterID) {
        for (Bounty bounty : bounties) {
            if (bounty.getMonsterID() == monsterID && !bounty.isMonsterDead()) {
                return bounty;
            }
        }
        return null;
    }

    /**
     * @return the bounty that the hero hunts or has to collect, or null
     */
    public Bounty getByHunter(int heroID) {
        for (Bounty bounty : bounties) {
            if (bounty.getHunterID() == heroID) {
                return bounty;
            }
        }
        return null;
    }

    /**
     * Offers coins for a monster, or adds them to the bounty that it already has
     *
     * @return false if the town can't pay
     */
    public boolean offer(LivingEntity monster, int coins) {
        World world = Game.getWorld();
        if (coins <= 0 || coins > world.getCoins()) {
            return false;
        }

        world.setCoins(world.getCoins() - coins);
        Bounty bounty = getByMonster(monster.getID());
        if (bounty == null) {
            bounty = new Bounty(monster.getID(), monster.getLivingEntityData().getName(), coins);
            bounties.add(bounty);
        } else {
            bounty.addCoins(coins);
        }
        report("Bounty.Offered", ColorGL.YELLOW, monster, bounty.getCoins(), bounty.getMonsterName()); //$NON-NLS-1$
        return true;
    }

    /**
     * Gives the coins back to the town, unless a hero is already on it
     */
    public void cancel(int monsterID) {
        Bounty bounty = getByMonster(monsterID);
        if (bounty != null && !bounty.hasHunter()) {
            refund(bounty);
        }
    }

    public BountyOpinion getOpinion(Hero hero, Bounty bounty) {
        LivingEntity monster = World.getLivingEntityByID(bounty.getMonsterID());
        return monster == null ? null : BountyOpinion.of(hero, bounty, monster);
    }

    /**
     * Gives the hero the best paid bounty that they accept
     *
     * @return the bounty, or null if there is none for them
     */
    Bounty assign(Hero hero) {
        Bounty best = null;
        for (Bounty bounty : bounties) {
            if (bounty.hasHunter() || bounty.isMonsterDead() || (best != null && best.getCoins() >= bounty.getCoins())) {
                continue;
            }
            BountyOpinion opinion = getOpinion(hero, bounty);
            if (opinion != null && opinion.isAccepted()) {
                best = bounty;
            }
        }

        if (best != null) {
            best.setHunterID(hero.getID());
            report("Bounty.Hunts", ColorGL.GREEN, hero, name(hero), best.getMonsterName(), best.getCoins()); //$NON-NLS-1$
        }
        return best;
    }

    /**
     * The hero gives up, and the bounty is open again
     */
    void giveUp(Hero hero, Bounty bounty) {
        bounty.setHunterID(Bounty.NO_HUNTER);
        report("Bounty.GivesUp", ColorGL.ORANGE, hero, name(hero), bounty.getMonsterName()); //$NON-NLS-1$
    }

    void pay(Hero hero, Bounty bounty) {
        bounties.remove(bounty);
        hero.getHeroData().setCoins(hero.getHeroData().getCoins() + bounty.getCoins());
        report("Bounty.Paid", ColorGL.GREEN, hero, name(hero), bounty.getCoins(), bounty.getMonsterName()); //$NON-NLS-1$
    }

    /**
     * A hero gave the last blow. The hunter earns the bounty, also when a friend
     * helped. Without a hunter it's for the hero who did it.
     */
    public void killedByHero(LivingEntity monster, Hero hero) {
        Bounty bounty = getByMonster(monster.getID());
        if (bounty == null) {
            return;
        }
        if (!bounty.hasHunter()) {
            if (getByHunter(hero.getID()) != null) {
                // They can only collect one, so the town keeps these coins
                refund(bounty);
                return;
            }
            bounty.setHunterID(hero.getID());
        }
        bounty.setMonsterDead(true);
    }

    /**
     * Somebody died or left the map
     */
    public void livingRemoved(LivingEntity living) {
        Bounty bounty = getByMonster(living.getID());
        if (bounty != null) {
            LivingEntity hunter = bounty.hasHunter() ? World.getLivingEntityByID(bounty.getHunterID()) : null;
            boolean dead = living.getLivingEntityData().getHealthPoints() <= 0;
            if (dead && hunter != null && isNear(hunter.getCoordinates(), living.getCoordinates())) {
                bounty.setMonsterDead(true);
            } else {
                refund(bounty);
            }
        }

        bounty = getByHunter(living.getID());
        if (bounty != null) {
            if (bounty.isMonsterDead()) {
                refund(bounty);
            } else {
                bounty.setHunterID(Bounty.NO_HUNTER);
                report("Bounty.OpenAgain", ColorGL.ORANGE, living, bounty.getMonsterName()); //$NON-NLS-1$
            }
        }
    }

    /**
     * A hero on their way out of the town doesn't hunt anymore
     */
    public void releaseLeavingHunters() {
        for (Bounty bounty : bounties) {
            if (bounty.hasHunter() && !bounty.isMonsterDead()) {
                Hero hero = (Hero) World.getLivingEntityByID(bounty.getHunterID());
                if (hero == null) {
                    bounty.setHunterID(Bounty.NO_HUNTER);
                } else if (!hero.canChangeTask(false, false)) {
                    giveUp(hero, bounty);
                }
            }
        }
    }

    private void refund(Bounty bounty) {
        bounties.remove(bounty);
        Game.getWorld().setCoins(Game.getWorld().getCoins() + bounty.getCoins());
        GameEvents.message(MessageType.HEROES, Messages.getString("Bounty.Refunded", bounty.getCoins(), bounty.getMonsterName()), ColorGL.YELLOW); //$NON-NLS-1$
    }

    private static boolean isNear(Point3DShort a, Point3DShort b) {
        return a.z == b.z && Utils.getDistance(a, b) <= HUNTER_NEAR_DISTANCE;
    }

    private static String name(Hero hero) {
        return hero.getCitizenData().getFullName();
    }

    private static void report(String key, ColorGL color, LivingEntity living, Object... values) {
        GameEvents.message(MessageType.HEROES, Messages.getString(key, values), color, living.getCoordinates(), living.getID());
    }

    @SuppressWarnings("unchecked")
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        bounties = (ArrayList<Bounty>) in.readObject();
    }

    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeObject(bounties);
    }
}
