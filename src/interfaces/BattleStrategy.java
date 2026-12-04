
package interfaces;

public interface BattleStrategy {

    int calculateAttackDamage(int baseDamage);

    int calculateReceivedDamage(int incomingDamage);

    String getStrategyName();
}
