package app;

import model.Hero;
import model.Warrior;
import model.Enemy;
import model.Goblin;
import model.Skeleton;
import model.Boss;
import service.BattleManager;
import service.AggressiveStrategy;
import service.DefensiveStrategy;
import interfaces.BattleStrategy;

public class Main {
    public static void main(String[] args) {

        Hero hero = new Warrior("Aragorn");
        Enemy enemy = new Boss();

        BattleStrategy strategy = new DefensiveStrategy();

        BattleManager manager = new BattleManager();

        try {
            manager.startBattle(hero, enemy, strategy);

            manager.playerTurn();
            manager.enemyTurn();

            System.out.println("\n=== BATTLE LOG ===");

            for (String log :
                    manager.getCurrentBattle().getBattleLog()) {
                System.out.println(log);
            }

            System.out.println("\nHero HP: " + hero.getHp());
            System.out.println("Enemy HP: " + enemy.getHp());

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
