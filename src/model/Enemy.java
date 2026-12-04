package model;

public abstract class Enemy extends Character {

    protected Enemy(String name, int maxHp, int maxMana,
                    int attackPower, int defense) {

        super(name, maxHp, maxMana, attackPower, defense);
    }

    public abstract String getType();

    // Совместимость со старым кодом стратегий
    public int getAttack() {
        return getAttackPower();
    }

    @Override
    public String toString() {
        return getType() + " " + getName()
                + " (HP: " + getHp() + "/" + getMaxHp()
                + ", Attack: " + getAttackPower()
                + ", Defense: " + getDefense() + ")";
    }
}
