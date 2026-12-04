package model;

public class Warrior extends Hero {
    public Warrior(String name) {
        super(name, 140, 30, 22, 12);
    }
    @Override
    public void useSpecialAbility(Character target) {
        if (target == null || !target.isAlive()) {
            return;
        }
        target.takeDamage(getAttackPower() * 2);
    }
}