package model;
import interfaces.Levelable;
public abstract class Hero extends Character implements Levelable {
    private int level;
    private int xp;
    private int xpToNextLevel;
    protected Hero(String name, int maxHp, int maxMana,
                   int attackPower, int defense) {
        super(name, maxHp, maxMana, attackPower, defense);
        this.level = 1;
        this.xp = 0;
        this.xpToNextLevel = 100;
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
    public abstract void useSpecialAbility(Character target);
    public int getLevel() {
        return level;
    }
    public int getXp() {
        return xp;
    }
    public int getXpToNextLevel() {
        return xpToNextLevel;
    }
}