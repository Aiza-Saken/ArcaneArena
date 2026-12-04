package model;

public class Mage extends Hero{
    private static final int MANA_COST = 25;
    public Mage(String name) {
        super(name, 85, 120, 30, 5);
    }
    @Override
    public void useSpecialAbility(Character target) {
        if (target == null || !target.isAlive()) {
            return;
        }
        if (useMana(MANA_COST)) {
            target.takeDamage(getAttackPower() * 2);
        }
    }
}