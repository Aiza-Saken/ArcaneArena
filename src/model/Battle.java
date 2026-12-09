package model;

import exception.InsufficientManaException;
import exception.InvalidActionException;
import interfaces.BattleStrategy;

import java.util.ArrayList;
import java.util.List;

public class Battle {

    // A normal attack restores a bit of mana, so abilities can be used again.
    private static final int MANA_PER_ATTACK = 5;

    private final Hero hero;
    private final Enemy enemy;
    private final BattleStrategy strategy;
    private final List<String> battleLog;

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
        hero.restoreMana(MANA_PER_ATTACK);

        battleLog.add(hero.getName() + " attacks "
                + enemy.getName() + " for "
                + actualDamage + " damage (+" + MANA_PER_ATTACK + " mana).");
        logResultIfFinished();
    }

    public void playerSpecialAttack() throws InvalidActionException, InsufficientManaException {
        checkBattleStatus();

        int previousHp = enemy.getHp();

        hero.useSpecialAbility(enemy);

        int actualDamage = previousHp - enemy.getHp();

        battleLog.add(hero.getName()
                + " uses " + hero.getSpecialAbilityName() + " for "
                + actualDamage + " damage.");
        logResultIfFinished();
    }

    public void playerUseItem(String itemId) throws InvalidActionException {
        checkBattleStatus();

        String itemName = hero.getInventory().findById(itemId)
                .map(Item::getName)
                .orElse(itemId);

        hero.useItem(itemId);

        battleLog.add(hero.getName() + " uses " + itemName
                + ". HP: " + hero.getHp() + ", mana: " + hero.getMana() + ".");
    }

    public void enemyTurn() throws InvalidActionException {
        checkBattleStatus();

        int incomingDamage = enemy.attack();

        int reducedDamage =
                strategy.calculateReceivedDamage(incomingDamage);

        int previousHp = hero.getHp();

        hero.takeDamage(reducedDamage);

        int actualDamage = previousHp - hero.getHp();

        if (incomingDamage == 0) {
            battleLog.add(enemy.getName() + " misses!");
        } else {
            battleLog.add(enemy.getName() + " attacks "
                    + hero.getName() + " for "
                    + actualDamage + " damage.");
        }
        logResultIfFinished();
    }

    private void checkBattleStatus() throws InvalidActionException {
        if (isFinished()) {
            throw new InvalidActionException(
                    "Battle is already finished."
            );
        }
    }

    private void logResultIfFinished() {
        if (isFinished()) {
            battleLog.add("Battle finished! Winner: " + getWinner());
        }
    }

    public boolean isFinished() {
        return !hero.isAlive() || !enemy.isAlive();
    }

    public boolean isHeroWinner() {
        return hero.isAlive() && !enemy.isAlive();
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
