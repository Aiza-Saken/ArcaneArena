package model;

import exception.InvalidActionException;
import interfaces.BattleStrategy;

import java.util.ArrayList;
import java.util.List;

public class Battle {

    private Hero hero;
    private Enemy enemy;
    private BattleStrategy strategy;
    private List<String> battleLog;

    public Battle(Hero hero, Enemy enemy, BattleStrategy strategy) {
        if (hero == null || enemy == null || strategy == null) {
            throw new IllegalArgumentException(
                    "Hero, enemy and strategy cannot be null."
            );
        }

        this.hero = hero;
        this.enemy = enemy;
        this.strategy = strategy;
        this.battleLog = new ArrayList<>();

        battleLog.add("Battle started!");
        battleLog.add(hero.getName() + " vs " + enemy.getName());
        battleLog.add("Strategy: " + strategy.getStrategyName());
    }

    public void playerAttack() throws InvalidActionException {
        checkBattleStatus();

        int damage = strategy.calculateAttackDamage(hero.attack());

        int previousHp = enemy.getHp();
        enemy.takeDamage(damage);
        int actualDamage = previousHp - enemy.getHp();

        battleLog.add(hero.getName() + " attacks "
                + enemy.getName() + " for "
                + actualDamage + " damage.");
    }

    public void playerSpecialAttack() throws InvalidActionException {
        checkBattleStatus();

        int previousHp = enemy.getHp();

        hero.useSpecialAbility(enemy);

        int actualDamage = previousHp - enemy.getHp();

        battleLog.add(hero.getName()
                + " uses special ability for "
                + actualDamage + " damage.");
    }

    public void enemyTurn() throws InvalidActionException {
        checkBattleStatus();

        int incomingDamage = enemy.attack();

        int reducedDamage =
                strategy.calculateReceivedDamage(incomingDamage);

        int previousHp = hero.getHp();

        hero.takeDamage(reducedDamage);

        int actualDamage = previousHp - hero.getHp();

        battleLog.add(enemy.getName() + " attacks "
                + hero.getName() + " for "
                + actualDamage + " damage.");
    }

    private void checkBattleStatus() throws InvalidActionException {
        if (isFinished()) {
            throw new InvalidActionException(
                    "Battle is already finished."
            );
        }
    }

    public boolean isFinished() {
        return !hero.isAlive() || !enemy.isAlive();
    }

    public String getWinner() {
        if (hero.isAlive() && !enemy.isAlive()) {
            return hero.getName();
        }

        if (enemy.isAlive() && !hero.isAlive()) {
            return enemy.getName();
        }

        return "No winner";
    }

    public List<String> getBattleLog() {
        return new ArrayList<>(battleLog);
    }

    public Hero getHero() {
        return hero;
    }

    public Enemy getEnemy() {
        return enemy;
    }

    public BattleStrategy getStrategy() {
        return strategy;
    }
}
