package model;

public abstract class Enemy {
    private final String name;
    private int hp;
    private final int maxHp;
    private final int attack;
    private final int defense;

    protected Enemy(String name, int hp, int attack, int defense) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enemy name cannot be empty.");
        }
        if (hp <= 0 || attack < 0 || defense < 0) {
            throw new IllegalArgumentException("Invalid enemy stats.");
        }

        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.attack = attack;
        this.defense = defense;
    }

    public void takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage cannot be negative.");
        }

        int actualDamage = Math.max(0, damage - defense);
        hp = Math.max(0, hp - actualDamage);
    }

    public boolean isAlive() {
        return hp > 0;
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

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public abstract String getType();

    @Override
    public String toString() {
        return getType() + " " + name +
                " (HP: " + hp + "/" + maxHp +
                ", Attack: " + attack +
                ", Defense: " + defense + ")";
    }
}
