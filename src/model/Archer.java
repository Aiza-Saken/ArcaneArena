package model;

public class Archer extends Hero{
    private static final int MANA_COST = 15;
    public Archer(String name) {
        super(name, 100, 65, 25, 7);
    }
    @Override
    public void useSpecialAbility(Character target) {
        if (target == null || !target.isAlive()) {
            return;
        }
        if (useMana(MANA_COST)) {
            target.takeDamage((int) (getAttackPower() * 1.5));
        }
    }
}