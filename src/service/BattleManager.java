package service;

import exception.InsufficientManaException;
import exception.InvalidActionException;
import interfaces.BattleStrategy;
import model.Battle;
import model.Enemy;
import model.Hero;

import java.util.ArrayList;
import java.util.List;

/**
 * Controls the turn order: after every player action the enemy answers.
 * It does not print anything - printing is the job of the ui (GameMenu).
 */
public class BattleManager {

    private Battle currentBattle;
    private int shownLogEntries;

    public void startBattle(Hero hero, Enemy enemy, BattleStrategy strategy) {
        currentBattle = new Battle(hero, enemy, strategy);
        shownLogEntries = 0;
    }

    public void playerTurn() throws InvalidActionException {
        checkBattle();
        currentBattle.playerAttack();
        enemyResponds();
    }

    // If there is not enough mana, the exception goes up to the menu
    // and the enemy does NOT attack (the turn is not lost).
    public void useSpecialAbility() throws InvalidActionException, InsufficientManaException {
        checkBattle();
        currentBattle.playerSpecialAttack();
        enemyResponds();
    }

    public void useItem(String itemId) throws InvalidActionException {
        checkBattle();
        currentBattle.playerUseItem(itemId);
        enemyResponds();
    }

    private void enemyResponds() throws InvalidActionException {
        if (!currentBattle.isFinished()) {
            currentBattle.enemyTurn();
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

    // Returns only the log lines that were not shown yet.
    public List<String> pollNewLogEntries() {
        if (currentBattle == null) {
            return List.of();
        }
        List<String> log = currentBattle.getBattleLog();
        List<String> fresh = new ArrayList<>(log.subList(shownLogEntries, log.size()));
        shownLogEntries = log.size();
        return fresh;
    }

    public boolean isBattleFinished() {
        return currentBattle != null && currentBattle.isFinished();
    }

    public boolean isHeroWinner() {
        return currentBattle != null && currentBattle.isHeroWinner();
    }

    public Battle getCurrentBattle() {
        return currentBattle;
    }
}
