package model;
import interfaces.Attackable;
public abstract class Character implements Attackable {
    private String name;
    private int hp;
    private int maxHp;
    private int mana;
    private int maxMana;
    private int attackPower;
    private int defense;
    protected Character(String name, int maxHp, int maxMana,
                        int attackPower, int defense) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (maxHp <= 0 || maxMana < 0 ||
                attackPower < 0 || defense < 0) {
            throw new IllegalArgumentException("Invalid character stats.");
        }
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.maxMana = maxMana;
        this.mana = maxMana;
        this.attackPower = attackPower;
        this.defense = defense;
    }
    @Override
    public int attack() {
        return attackPower;
    }
    @Override
    public void takeDamage(int rawDamage) {
        if (rawDamage < 0) {
            throw new IllegalArgumentException("Damage cannot be negative.");
        }
        int actualDamage = Math.max(0, rawDamage - defense);
        hp = Math.max(0, hp - actualDamage);
    }
    @Override
    public boolean isAlive() {
        return hp > 0;
    }
    public boolean useMana(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Mana amount cannot be negative.");
        }
        if (mana < amount) {
            return false;
        }
        mana -= amount;
        return true;
    }
    public void restoreHp(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Healing amount cannot be negative.");
        }
        hp = Math.min(maxHp, hp + amount);
    }
    public void restoreMana(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Mana amount cannot be negative.");
        }
        mana = Math.min(maxMana, mana + amount);
    }
    public void increaseMaxHp(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        maxHp += amount;
        hp = Math.min(maxHp, hp + amount);
    }
    public void increaseMaxMana(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        maxMana += amount;
        mana = Math.min(maxMana, mana + amount);
    }
    public void increaseAttackPower(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        attackPower += amount;
    }
    public void increaseDefense(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        defense += amount;
    }
    // Used only when a saved game is loaded.
    protected void setCurrentHp(int hp) {
        if (hp < 0 || hp > maxHp) {
            throw new IllegalArgumentException("HP must be between 0 and " + maxHp + ".");
        }
        this.hp = hp;
    }
    protected void setCurrentMana(int mana) {
        if (mana < 0 || mana > maxMana) {
            throw new IllegalArgumentException("Mana must be between 0 and " + maxMana + ".");
        }
        this.mana = mana;
    }
    public String getName() {
        return name;
    }
    public int getHp() {
        return hp;
    }
    public int getMaxHp() {
        return maxHp;
    }
    public int getMana() {
        return mana;
    }
    public int getMaxMana() {
        return maxMana;
    }
    public int getAttackPower() {
        return attackPower;
    }
    public int getDefense() {
        return defense;
    }
}