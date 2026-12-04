package model;

public class Weapon extends Item {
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
    public String getType() {
        return "WEAPON";
    }

    public int getDamageBonus() { return damageBonus; }
    public String getWeaponType() { return weaponType; }
}
