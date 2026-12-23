package xaos.tiles.entities.living.heroes;

import xaos.data.LivingEntityData;
import xaos.main.World;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.utils.Messages;

/**
 * What a hero thinks of a bounty, and why. There is no luck in it, so the
 * reason that the player reads is the one that the hero acts on.
 */
public final class BountyOpinion {

    private static final int MIN_HEALTH_PCT = 70;
    private static final int COINS_PER_MONSTER_LEVEL = 5;
    private static final int COINS_STEP = 5;

    // From these odds on, the hero asks nothing extra for the danger
    private static final double SAFE_ODDS = 2.5;

    private final boolean accepted;
    private final String reason;

    private BountyOpinion(boolean accepted, String reason) {
        this.accepted = accepted;
        this.reason = reason;
    }

    public boolean isAccepted() {
        return accepted;
    }

    /**
     * What the hero says, in their own words
     */
    public String getReason() {
        return reason;
    }

    static BountyOpinion of(Hero hero, Bounty bounty, LivingEntity monster) {
        double odds = getOdds(hero.getLivingEntityData(), monster.getLivingEntityData());
        int moral = Math.max(0, Math.min(100, hero.getLivingEntityData().getMoral()));

        // The boldest heroes accept a fight that they would rather lose
        double minOdds = 1.3 - (moral * 0.007);
        if (odds < minOdds) {
            return new BountyOpinion(false, Messages.getString("Bounty.TooDangerous")); //$NON-NLS-1$
        }

        int missing = getPrice(monster, odds, moral) - bounty.getCoins();
        if (missing > 0) {
            return new BountyOpinion(false, Messages.getString("Bounty.MoreCoins", missing)); //$NON-NLS-1$
        }

        if (World.getCell(hero.getCoordinates()).getAstarZoneID() != World.getCell(monster.getCoordinates()).getAstarZoneID()) {
            return new BountyOpinion(false, Messages.getString("Bounty.NoWay")); //$NON-NLS-1$
        }

        LivingEntityData data = hero.getLivingEntityData();
        if (data.getHealthPoints() * 100L < (long) data.getHealthPointsMAXCurrent() * MIN_HEALTH_PCT) {
            return new BountyOpinion(false, Messages.getString("Bounty.Wounded")); //$NON-NLS-1$
        }

        return new BountyOpinion(true, Messages.getString("Bounty.Accepts")); //$NON-NLS-1$
    }

    private static int getPrice(LivingEntity monster, double odds, int moral) {
        int level = Math.max(1, LivingEntityManager.getItem(monster.getIniHeader()).getLevel());
        double danger = Math.max(1, SAFE_ODDS / odds);
        double caution = 1.5 - (moral / 100.0);
        double price = level * COINS_PER_MONSTER_LEVEL * danger * caution;
        return Math.max(1, (int) Math.ceil(price / COINS_STEP)) * COINS_STEP;
    }

    /**
     * How much longer the hero lasts than the monster if they fight alone and at
     * full health: 1 is an even fight, 2 means twice as long
     */
    private static double getOdds(LivingEntityData hero, LivingEntityData monster) {
        double heroLasts = hero.getHealthPointsMAXCurrent() / getDamagePerTurn(monster, hero);
        double monsterLasts = monster.getHealthPoints() / getDamagePerTurn(hero, monster);
        return heroLasts / Math.max(1, monsterLasts);
    }

    private static double getDamagePerTurn(LivingEntityData attacker, LivingEntityData victim) {
        int hitPCT = LivingEntity.getHitPCT(attacker.getAttackCurrent(), victim.getDefenseCurrent());
        int speed = Math.max(1, Math.min(100, attacker.getAttackSpeedCurrent()));
        return Math.max(1, attacker.getDamageCurrent()) * (hitPCT / 100.0) * (speed / 100.0);
    }
}
