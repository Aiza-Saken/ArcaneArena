package model;

import exception.InsufficientManaException;

public class Mage extends Hero {
    private static final int MANA_COST = 25;

    public Mage(String name) {
        super(name, 85, 120, 30, 5);
    }

    @Override
    public void useSpecialAbility(Character target) throws InsufficientManaException {
        if (target == null || !target.isAlive()) {
            return;
        }
        spendMana(MANA_COST);
        target.takeDamage(attack() * 2);
    }

    @Override
    public String getSpecialAbilityName() {
        return "Fireball";
    }

    @Override
    public int getSpecialAbilityCost() {
        return MANA_COST;
    }
}
