package model;

import exception.InsufficientManaException;
import exception.InvalidActionException;
import interfaces.Levelable;

import java.util.Optional;

public abstract class Hero extends Character implements Levelable {
    private int level;
    private int xp;
    private int xpToNextLevel;
    private int enemiesDefeated;
    private final Inventory inventory;
    private Weapon equippedWeapon;

    protected Hero(String name, int maxHp, int maxMana,
                   int attackPower, int defense) {
        super(name, maxHp, maxMana, attackPower, defense);
        this.level = 1;
        this.xp = 0;
        this.xpToNextLevel = 100;
        this.enemiesDefeated = 0;
        this.inventory = new Inventory();
    }

    // Every hero class implements its own ability (polymorphism).
    public abstract void useSpecialAbility(Character target) throws InsufficientManaException;

    public abstract String getSpecialAbilityName();

    public abstract int getSpecialAbilityCost();

    // Shared by all subclasses: spend mana or throw the custom exception.
    protected void spendMana(int amount) throws InsufficientManaException {
        if (!useMana(amount)) {
            throw new InsufficientManaException(getName() + " needs " + amount
                    + " mana, but has only " + getMana() + ".");
        }
    }

    // Overrides Character.attack(): base damage plus the bonus of the equipped weapon.
    @Override
    public int attack() {
        int weaponBonus = equippedWeapon == null ? 0 : equippedWeapon.getDamageBonus();
        return super.attack() + weaponBonus;
    }

    // Uses any item: the item itself decides what happens (Potion heals, Weapon is equipped).
    public void useItem(String itemId) throws InvalidActionException {
        Item item = inventory.findById(itemId)
                .orElseThrow(() -> new InvalidActionException(
                        "There is no item with id '" + itemId + "' in the inventory."));
        item.use(this);
        if (item.isConsumable()) {
            inventory.removeItem(itemId);
        }
    }

    public void equipWeapon(Weapon weapon) throws InvalidActionException {
        if (weapon == null) {
            throw new IllegalArgumentException("Weapon cannot be null.");
        }
        if (inventory.findById(weapon.getId()).isEmpty()) {
            throw new InvalidActionException("The weapon must be in the inventory to equip it.");
        }
        equippedWeapon = weapon;
    }

    @Override
    public void gainXp(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("XP cannot be negative.");
        }
        xp += amount;
        while (xp >= xpToNextLevel) {
            xp -= xpToNextLevel;
            levelUp();
        }
    }

    @Override
    public void levelUp() {
        level++;
        increaseMaxHp(20);
        increaseMaxMana(10);
        increaseAttackPower(5);
        increaseDefense(2);
        xpToNextLevel += 50;
    }

    public void addDefeatedEnemy() {
        enemiesDefeated++;
    }

    // Restores a new level-1 hero to the state from the save file.
    public void restoreState(int level, int xp, int hp, int mana, int enemiesDefeated) {
        if (level < this.level || xp < 0 || enemiesDefeated < 0) {
            throw new IllegalArgumentException("Saved hero data is invalid.");
        }
        while (this.level < level) {
            levelUp();
        }
        if (xp >= xpToNextLevel) {
            throw new IllegalArgumentException("Saved XP is too high for this level.");
        }
        this.xp = xp;
        this.enemiesDefeated = enemiesDefeated;
        setCurrentHp(hp);
        setCurrentMana(mana);
    }

    public String getHeroClass() {
        return getClass().getSimpleName();
    }

    public int getLevel() {
        return level;
    }

    public int getXp() {
        return xp;
    }

    public int getXpToNextLevel() {
        return xpToNextLevel;
    }

    public int getEnemiesDefeated() {
        return enemiesDefeated;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Optional<Weapon> getEquippedWeapon() {
        return Optional.ofNullable(equippedWeapon);
    }

    @Override
    public String toString() {
        return getHeroClass() + " " + getName()
                + " | Level " + level + " (XP " + xp + "/" + xpToNextLevel + ")"
                + " | HP " + getHp() + "/" + getMaxHp()
                + " | Mana " + getMana() + "/" + getMaxMana()
                + " | Attack " + attack() + " | Defense " + getDefense()
                + " | Weapon: " + (equippedWeapon == null ? "none" : equippedWeapon.getName())
                + " | Enemies defeated: " + enemiesDefeated;
    }
}
