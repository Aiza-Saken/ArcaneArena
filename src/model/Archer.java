package model;

import exception.InsufficientManaException;

public class Archer extends Hero {
    private static final int MANA_COST = 15;

    public Archer(String name) {
        super(name, 100, 65, 25, 7);
    }

    @Override
    public void useSpecialAbility(Character target) throws InsufficientManaException {
        if (target == null || !target.isAlive()) {
            return;
        }
        spendMana(MANA_COST);
        target.takeDamage((int) (attack() * 1.5));
    }

    @Override
    public String getSpecialAbilityName() {
        return "Piercing Arrow";
    }

    @Override
    public int getSpecialAbilityCost() {
        return MANA_COST;
    }
}
