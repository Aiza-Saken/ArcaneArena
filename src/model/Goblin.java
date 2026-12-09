package model;

public class Goblin extends Enemy {
    private static final int MISS_CHANCE_PERCENT = 20;

    public Goblin() {
        super("Goblin", 60, 0, 12, 3);
    }

    // Goblins are clumsy: sometimes they miss.
    @Override
    public int attack() {
        if (RANDOM.nextInt(100) < MISS_CHANCE_PERCENT) {
            return 0;
        }
        return super.attack();
    }

    @Override
    public String getType() {
        return "GOBLIN";
    }

    @Override
    public int getXpReward() {
        return 40;
    }
}
