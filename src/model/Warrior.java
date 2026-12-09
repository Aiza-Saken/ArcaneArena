package model;

import exception.InsufficientManaException;

public class Warrior extends Hero {
    private static final int MANA_COST = 10;

    public Warrior(String name) {
        super(name, 140, 30, 22, 12);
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
        return "Mighty Strike";
    }

    @Override
    public int getSpecialAbilityCost() {
        return MANA_COST;
    }
}
