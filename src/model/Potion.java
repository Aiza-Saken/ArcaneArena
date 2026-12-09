package model;

import exception.InvalidActionException;
import util.Base64Codec;

public class Potion extends Item {
    public static final String TYPE = "POTION";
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
    public void use(Hero hero) throws InvalidActionException {
        boolean healsSomething = healthRestore > 0 && hero.getHp() < hero.getMaxHp();
        boolean restoresMana = manaRestore > 0 && hero.getMana() < hero.getMaxMana();
        if (!healsSomething && !restoresMana) {
            throw new InvalidActionException("You are already full, the potion would be wasted.");
        }
        hero.restoreHp(healthRestore);
        hero.restoreMana(manaRestore);
    }
    @Override
    public boolean isConsumable() {
        return true;
    }

    @Override
    public String toSaveLine() {
        return TYPE + "\t" + Base64Codec.encode(getId()) + "\t"
                + Base64Codec.encode(getName()) + "\t"
                + Base64Codec.encode(getDescription()) + "\t"
                + getValue() + "\t" + healthRestore + "\t" + manaRestore;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    public int getHealthRestore() { return healthRestore; }
    public int getManaRestore() { return manaRestore; }

    @Override
    public String toString() {
        return super.toString() + " [+" + healthRestore + " HP, +" + manaRestore + " mana]";
    }
}
