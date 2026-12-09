package model;

public class Skeleton extends Enemy {
    private static final int BONE_THROW_BONUS = 10;
    private int attackCounter;

    public Skeleton() {
        super("Skeleton", 80, 0, 15, 5);
    }

    // Every third attack is a stronger bone throw.
    @Override
    public int attack() {
        attackCounter++;
        if (attackCounter % 3 == 0) {
            return super.attack() + BONE_THROW_BONUS;
        }
        return super.attack();
    }

    @Override
    public String getType() {
        return "SKELETON";
    }

    @Override
    public int getXpReward() {
        return 60;
    }
}
