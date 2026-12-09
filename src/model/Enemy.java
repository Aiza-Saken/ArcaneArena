package model;

import java.util.Random;

public abstract class Enemy extends Character {

    // One random generator shared by all enemies.
    protected static final Random RANDOM = new Random();

    protected Enemy(String name, int maxHp, int maxMana,
                    int attackPower, int defense) {

        super(name, maxHp, maxMana, attackPower, defense);
    }

    public abstract String getType();

    // How much XP the hero gets for defeating this enemy.
    public abstract int getXpReward();

    @Override
    public String toString() {
        return getType() + " " + getName()
                + " (HP: " + getHp() + "/" + getMaxHp()
                + ", Attack: " + getAttackPower()
                + ", Defense: " + getDefense()
                + ", XP: " + getXpReward() + ")";
    }
}
