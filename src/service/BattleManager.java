package service;

import exception.InvalidActionException;
import interfaces.BattleStrategy;
import model.Battle;
import model.Enemy;
import model.Hero;

public class BattleManager {

    private Battle currentBattle;

    public void startBattle(Hero hero, Enemy enemy,
                            BattleStrategy strategy) {

        if (hero == null || enemy == null || strategy == null) {
            throw new IllegalArgumentException(
                    "Hero, enemy and strategy cannot be null."
            );
        }

        currentBattle = new Battle(hero, enemy, strategy);

        System.out.println("Battle has started!");
        System.out.println("Hero: " + hero.getName());
        System.out.println("Enemy: " + enemy.getName());
        System.out.println("Strategy: " + strategy.getStrategyName());
    }

    public void playerTurn() throws InvalidActionException {
        checkBattle();

        currentBattle.playerAttack();

        System.out.println("Player attacked!");

        if (currentBattle.isFinished()) {
            showResult();
        }
    }

    public void enemyTurn() throws InvalidActionException {
        checkBattle();

        currentBattle.enemyTurn();

        System.out.println("Enemy attacked!");

        if (currentBattle.isFinished()) {
            showResult();
        }
    }

    public void useSpecialAbility() throws InvalidActionException {
        checkBattle();

        currentBattle.playerSpecialAttack();

        System.out.println("Special ability used!");

        if (currentBattle.isFinished()) {
            showResult();
        }
    }

    private void checkBattle() throws InvalidActionException {
        if (currentBattle == null) {
            throw new InvalidActionException(
                    "No active battle."
            );
        }

        if (currentBattle.isFinished()) {
            throw new InvalidActionException(
                    "Battle is already finished."
            );
        }
    }

    public void showResult() {
        if (currentBattle == null) {
            return;
        }

        if (currentBattle.isFinished()) {
            System.out.println("Battle finished!");
            System.out.println("Winner: "
                    + currentBattle.getWinner());
        }
    }

    public Battle getCurrentBattle() {
        return currentBattle;
    }
}
