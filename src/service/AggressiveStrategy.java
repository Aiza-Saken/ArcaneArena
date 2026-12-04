package service;

import interfaces.BattleStrategy;

public class AggressiveStrategy implements BattleStrategy {

    @Override
    public int calculateAttackDamage(int baseDamage) {
        return (int) (baseDamage * 1.5);
    }

    @Override
    public int calculateReceivedDamage(int incomingDamage) {
        return incomingDamage;
    }

    @Override
    public String getStrategyName() {
        return "Aggressive";
    }
}