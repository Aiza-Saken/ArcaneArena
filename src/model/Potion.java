package model;

public class Potion extends Item {
    private final int healthRestore;
    private final int manaRestore;

    public Potion(String id, String name, String description, int value,
                  int healthRestore, int manaRestore) {
        super(id, name, description, value);

        if (healthRestore < 0 || manaRestore < 0) {
            throw new IllegalArgumentException("Restoration values cannot be negative.");
        }
        if (healthRestore == 0 && manaRestore == 0) {
            throw new IllegalArgumentException("A potion must restore health or mana.");
        }

        this.healthRestore = healthRestore;
        this.manaRestore = manaRestore;
    }

    @Override
    public String getType() {
        return "POTION";
    }

    public int getHealthRestore() { return healthRestore; }
    public int getManaRestore() { return manaRestore; }
}