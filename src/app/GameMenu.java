package app;

import exception.InsufficientManaException;
import exception.InvalidActionException;
import interfaces.BattleStrategy;
import model.Boss;
import model.Enemy;
import model.Goblin;
import model.Hero;
import model.HeroFactory;
import model.Inventory;
import model.Item;
import model.LeaderboardEntry;
import model.Potion;
import model.Skeleton;
import service.AggressiveStrategy;
import service.BattleManager;
import service.DefensiveStrategy;
import service.GameService;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Supplier;

/**
 * Console user interface. Reads input, calls GameService / BattleManager,
 * and prints results. Wrong input never crashes the program.
 */
public class GameMenu {
    private static final int MAX_NAME_LENGTH = 20;
    private static final int LEADERBOARD_SIZE = 10;

    private final Scanner scanner = new Scanner(System.in);
    private final GameService gameService;

    // Enemy types are created on demand through method references.
    private final List<Supplier<Enemy>> enemyTypes = List.of(Goblin::new, Skeleton::new, Boss::new);
    private final List<BattleStrategy> strategies =
            List.of(new AggressiveStrategy(), new DefensiveStrategy());

    private Hero hero;

    public GameMenu(GameService gameService) {
        this.gameService = gameService;
    }

    public void start() {
        System.out.println("=================================");
        System.out.println("        A R C A N E   A R E N A  ");
        System.out.println("=================================");
        loadLeaderboard();

        try {
            boolean running = true;
            while (running) {
                running = (hero == null) ? showMainMenu() : showGameMenu();
            }
        } catch (NoSuchElementException exception) {
            // Happens when the input stream is closed (for example Ctrl+D).
            System.out.println("\nInput closed.");
        } finally {
            saveLeaderboard();
        }
        System.out.println("Goodbye!");
    }

    // ===================== menus =====================

    private boolean showMainMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. New game");
        System.out.println("2. Load game");
        System.out.println("3. Leaderboard");
        System.out.println("0. Exit");

        switch (readInt("Choose: ", 0, 3)) {
            case 1 -> newGame();
            case 2 -> loadGame();
            case 3 -> showLeaderboard();
            case 0 -> {
                return false;
            }
            default -> throw new IllegalStateException("Unexpected menu option.");
        }
        return true;
    }

    private boolean showGameMenu() {
        System.out.println("\n--- " + hero.getName() + " (" + hero.getHeroClass()
                + ", level " + hero.getLevel() + ", HP " + hero.getHp() + "/" + hero.getMaxHp() + ") ---");
        System.out.println("1. Fight");
        System.out.println("2. Hero status");
        System.out.println("3. Inventory");
        System.out.println("4. Rest (restore HP and mana)");
        System.out.println("5. Save game");
        System.out.println("6. Leaderboard");
        System.out.println("7. Statistics");
        System.out.println("0. Back to main menu");

        switch (readInt("Choose: ", 0, 7)) {
            case 1 -> fight();
            case 2 -> System.out.println(hero);
            case 3 -> inventoryMenu();
            case 4 -> rest();
            case 5 -> saveGame();
            case 6 -> showLeaderboard();
            case 7 -> showStatistics();
            case 0 -> {
                System.out.println("Unsaved progress is lost. Returning to main menu.");
                hero = null;
            }
            default -> throw new IllegalStateException("Unexpected menu option.");
        }
        return true;
    }

    // ===================== new game / save / load =====================

    private void newGame() {
        List<String> classes = HeroFactory.getAvailableClasses();
        System.out.println("Choose your hero class:");
        for (int i = 0; i < classes.size(); i++) {
            System.out.println((i + 1) + ". " + classes.get(i));
        }
        String heroClass = classes.get(readInt("Class: ", 1, classes.size()) - 1);
        String name = readName("Hero name: ");

        hero = gameService.createHero(heroClass, name);
        System.out.println("Welcome, " + hero.getName() + "!");
        System.out.println(hero);
    }

    private void loadGame() {
        try {
            Optional<Hero> loaded = gameService.loadProgress();
            if (loaded.isEmpty()) {
                System.out.println("No saved game found.");
                return;
            }
            hero = loaded.get();
            System.out.println("Game loaded: " + hero);
        } catch (IOException exception) {
            System.out.println("Could not load the game: " + exception.getMessage());
        }
    }

    private void saveGame() {
        try {
            gameService.saveProgress(hero);
            System.out.println("Game saved.");
        } catch (IOException exception) {
            System.out.println("Could not save the game: " + exception.getMessage());
        }
    }

    // ===================== battle =====================

    private void fight() {
        System.out.println("Choose an enemy:");
        for (int i = 0; i < enemyTypes.size(); i++) {
            System.out.println((i + 1) + ". " + enemyTypes.get(i).get());
        }
        Enemy enemy = enemyTypes.get(readInt("Enemy: ", 1, enemyTypes.size()) - 1).get();

        System.out.println("Choose a strategy:");
        for (int i = 0; i < strategies.size(); i++) {
            System.out.println((i + 1) + ". " + strategies.get(i).getStrategyName());
        }
        BattleStrategy strategy = strategies.get(readInt("Strategy: ", 1, strategies.size()) - 1);

        BattleManager manager = new BattleManager();
        manager.startBattle(hero, enemy, strategy);
        printLog(manager);

        while (!manager.isBattleFinished()) {
            System.out.println("\n" + hero.getName() + ": HP " + hero.getHp() + "/" + hero.getMaxHp()
                    + ", mana " + hero.getMana() + "/" + hero.getMaxMana()
                    + "   |   " + enemy.getName() + ": HP " + enemy.getHp() + "/" + enemy.getMaxHp());
            System.out.println("1. Attack");
            System.out.println("2. " + hero.getSpecialAbilityName()
                    + " (" + hero.getSpecialAbilityCost() + " mana)");
            System.out.println("3. Drink a potion");
            System.out.println("4. Run away");

            int choice = readInt("Action: ", 1, 4);
            if (choice == 4) {
                System.out.println("You ran away from the battle.");
                return;
            }

            try {
                if (choice == 1) {
                    manager.playerTurn();
                } else if (choice == 2) {
                    manager.useSpecialAbility();
                } else {
                    Optional<Potion> potion = choosePotion();
                    if (potion.isPresent()) {
                        manager.useItem(potion.get().getId());
                    }
                }
            } catch (InsufficientManaException exception) {
                System.out.println("Not enough mana! " + exception.getMessage());
            } catch (InvalidActionException exception) {
                System.out.println("Action failed: " + exception.getMessage());
            }
            printLog(manager);
        }

        finishBattle(manager, enemy);
    }

    private void finishBattle(BattleManager manager, Enemy enemy) {
        if (manager.isHeroWinner()) {
            System.out.println("\n*** VICTORY! ***");
            gameService.rewardVictory(hero, enemy).forEach(System.out::println);
            saveLeaderboard();
        } else {
            System.out.println("\n*** DEFEAT ***");
            hero.restoreHp(hero.getMaxHp() / 2);
            System.out.println("You wake up in the camp with " + hero.getHp() + " HP.");
        }
    }

    private Optional<Potion> choosePotion() {
        List<Potion> potions = gameService.getPotions(hero.getInventory());
        if (potions.isEmpty()) {
            System.out.println("You have no potions.");
            return Optional.empty();
        }
        for (int i = 0; i < potions.size(); i++) {
            System.out.println((i + 1) + ". " + potions.get(i));
        }
        System.out.println("0. Cancel");
        int choice = readInt("Potion: ", 0, potions.size());
        return choice == 0 ? Optional.empty() : Optional.of(potions.get(choice - 1));
    }

    private void printLog(BattleManager manager) {
        manager.pollNewLogEntries().forEach(line -> System.out.println("  > " + line));
    }

    private void rest() {
        hero.restoreHp(hero.getMaxHp());
        hero.restoreMana(hero.getMaxMana());
        System.out.println("You rested. HP and mana are full.");
    }

    // ===================== inventory =====================

    private void inventoryMenu() {
        Inventory inventory = hero.getInventory();
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n--- INVENTORY (" + inventory.getItemCount() + " items, total value "
                    + inventory.getTotalValue() + ") ---");
            System.out.println("1. Show items (most valuable first)");
            System.out.println("2. Show item names A-Z");
            System.out.println("3. Search item by name");
            System.out.println("4. Use / equip item");
            System.out.println("5. Items by type");
            System.out.println("0. Back");

            switch (readInt("Choose: ", 0, 5)) {
                case 1 -> printItems(inventory.getItemsSortedByValue());
                case 2 -> gameService.getSortedItemNames(inventory)
                        .forEach(name -> System.out.println(" - " + name));
                case 3 -> printItems(inventory.findItemsByName(readName("Search text: ")));
                case 4 -> useItemFromInventory(inventory);
                case 5 -> inventory.getTypeCounts()
                        .forEach((type, count) -> System.out.println(" - " + type + ": " + count));
                case 0 -> inMenu = false;
                default -> throw new IllegalStateException("Unexpected menu option.");
            }
        }
    }

    private void useItemFromInventory(Inventory inventory) {
        List<Item> items = inventory.getItemsSortedByValue();
        if (items.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }
        printItems(items);
        System.out.println("0. Cancel");
        int choice = readInt("Item: ", 0, items.size());
        if (choice == 0) {
            return;
        }
        Item item = items.get(choice - 1);
        try {
            hero.useItem(item.getId());
            System.out.println("Used " + item.getName() + ". " + hero);
        } catch (InvalidActionException exception) {
            System.out.println("Cannot use item: " + exception.getMessage());
        }
    }

    private void printItems(List<Item> items) {
        if (items.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i));
        }
    }

    // ===================== leaderboard and statistics =====================

    private void showLeaderboard() {
        List<LeaderboardEntry> top = gameService.getTopPlayers(LEADERBOARD_SIZE);
        System.out.println("\n--- LEADERBOARD ---");
        if (top.isEmpty()) {
            System.out.println("No results yet. Win a battle to get on the board!");
            return;
        }
        for (int i = 0; i < top.size(); i++) {
            System.out.println((i + 1) + ". " + top.get(i));
        }
    }

    private void showStatistics() {
        System.out.println("\n--- STATISTICS ---");
        System.out.println("Your score: " + gameService.calculateScore(hero));
        System.out.println("Inventory value: " + hero.getInventory().getTotalValue());
        System.out.println("Enemies defeated by all players: " + gameService.calculateTotalDefeatedEnemies());
        System.out.printf("Average player level: %.1f%n", gameService.calculateAverageLevel());

        Map<String, Long> byClass = gameService.countPlayersByHeroClass();
        System.out.println("Players by class: " + (byClass.isEmpty() ? "none" : byClass));

        gameService.findBestPlayer()
                .ifPresent(best -> System.out.println("Best player: " + best));
    }

    private void loadLeaderboard() {
        try {
            gameService.loadLeaderboard();
        } catch (IOException exception) {
            System.out.println("Warning: leaderboard could not be loaded (" + exception.getMessage()
                    + "). Starting with an empty leaderboard.");
        }
    }

    private void saveLeaderboard() {
        try {
            gameService.saveLeaderboard();
        } catch (IOException exception) {
            System.out.println("Warning: leaderboard could not be saved: " + exception.getMessage());
        }
    }

    // ===================== safe input =====================

    // Repeats the question until the user types a whole number in [min, max].
    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException exception) {
                System.out.println("'" + line + "' is not a number. Try again.");
            }
        }
    }

    // Repeats the question until the user types a non-empty, not too long text.
    private String readName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("This cannot be empty.");
            } else if (line.length() > MAX_NAME_LENGTH) {
                System.out.println("Maximum " + MAX_NAME_LENGTH + " characters.");
            } else {
                return line;
            }
        }
    }
}
