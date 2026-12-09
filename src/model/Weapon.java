package model;

import exception.InvalidActionException;
import util.Base64Codec;

public class Weapon extends Item {
    public static final String TYPE = "WEAPON";
    private final int damageBonus;
    private final String weaponType;

    public Weapon(String id, String name, String description, int value,
                  int damageBonus, String weaponType) {
        super(id, name, description, value);

        if (damageBonus < 0) {
            throw new IllegalArgumentException("Damage bonus cannot be negative.");
        }
        if (weaponType == null || weaponType.isBlank()) {
            throw new IllegalArgumentException("Weapon type cannot be empty.");
        }

        this.damageBonus = damageBonus;
        this.weaponType = weaponType;
    }

    @Override
    public void use(Hero hero) throws InvalidActionException {
        hero.equipWeapon(this);
    }

    @Override
    public boolean isConsumable() {
        return false;
    }

    @Override
    public String toSaveLine() {
        return TYPE + "\t" + Base64Codec.encode(getId()) + "\t"
                + Base64Codec.encode(getName()) + "\t"
                + Base64Codec.encode(getDescription()) + "\t"
                + getValue() + "\t" + damageBonus + "\t"
                + Base64Codec.encode(weaponType);
    }

    @Override
    public String getType() {
        return TYPE;
    }

    public int getDamageBonus() { return damageBonus; }
    public String getWeaponType() { return weaponType; }

    @Override
    public String toString() {
        return super.toString() + " [+" + damageBonus + " damage, " + weaponType + "]";
    }
}
