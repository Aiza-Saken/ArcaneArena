package service;

import interfaces.BattleStrategy;

public class DefensiveStrategy implements BattleStrategy {

    @Override
    public int calculateAttackDamage(int baseDamage) {
        return baseDamage;
    }

    @Override
    public int calculateReceivedDamage(int incomingDamage) {
        return (int) (incomingDamage * 0.7);
    }

    @Override
    public String getStrategyName() {
        return "Defensive";
    }
}