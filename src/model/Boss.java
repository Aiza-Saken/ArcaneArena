package model;

public class Boss extends Enemy {
    private static final int CRITICAL_CHANCE_PERCENT = 25;

    public Boss() {
        super("Dark Lord", 200, 0, 25, 10);
    }

    // The boss can land a critical hit with double damage.
    @Override
    public int attack() {
        int damage = super.attack();
        if (RANDOM.nextInt(100) < CRITICAL_CHANCE_PERCENT) {
            return damage * 2;
        }
        return damage;
    }

    @Override
    public String getType() {
        return "BOSS";
    }

    @Override
    public int getXpReward() {
        return 150;
    }
}
