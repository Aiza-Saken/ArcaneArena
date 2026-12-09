package service;

import model.Enemy;
import model.Hero;
import model.HeroFactory;
import model.Inventory;
import model.Item;
import model.LeaderboardEntry;
import model.Potion;
import model.Weapon;
import repository.GameRepository;
import repository.LeaderboardRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

public class GameService {
    private static final int POTION_DROP_CHANCE_PERCENT = 50;
    private static final Random RANDOM = new Random();

    private final GameRepository gameRepository;
    private final LeaderboardRepository leaderboardRepository;

    public GameService(GameRepository gameRepository,
                       LeaderboardRepository leaderboardRepository) {
        this.gameRepository = Objects.requireNonNull(gameRepository);
        this.leaderboardRepository = Objects.requireNonNull(leaderboardRepository);
    }

    public Hero createHero(String heroClass, String name) {
        Hero hero = HeroFactory.create(heroClass, name);
        hero.getInventory().addItem(createHealthPotion());
        hero.getInventory().addItem(new Potion(newItemId(), "Mana Potion",
                "Restores 30 mana", 25, 0, 30));
        hero.getInventory().addItem(new Weapon(newItemId(), "Iron Dagger",
                "A simple but sharp dagger", 30, 4, "Dagger"));
        return hero;
    }

    public void saveProgress(Hero hero) throws IOException {
        gameRepository.saveGame(hero);
    }

    public Optional<Hero> loadProgress() throws IOException {
        return gameRepository.loadGame();
    }

    public List<String> rewardVictory(Hero hero, Enemy enemy) {
        List<String> messages = new ArrayList<>();
        int levelBefore = hero.getLevel();

        hero.gainXp(enemy.getXpReward());
        hero.addDefeatedEnemy();
        messages.add("You gained " + enemy.getXpReward() + " XP.");

        if (hero.getLevel() > levelBefore) {
            messages.add("LEVEL UP! " + hero.getName() + " is now level " + hero.getLevel() + ".");
        }

        if (RANDOM.nextInt(100) < POTION_DROP_CHANCE_PERCENT) {
            Potion loot = createHealthPotion();
            hero.getInventory().addItem(loot);
            messages.add("The enemy dropped: " + loot.getName() + ".");
        }

        leaderboardRepository.addEntry(createLeaderboardEntry(hero));
        return messages;
    }

    private LeaderboardEntry createLeaderboardEntry(Hero hero) {
        return new LeaderboardEntry(hero.getName(), hero.getHeroClass(), hero.getLevel(),
                hero.getXp(), hero.getEnemiesDefeated(), calculateScore(hero));
    }

    public int calculateScore(Hero hero) {
        return (hero.getLevel() - 1) * 100 + hero.getXp() + hero.getEnemiesDefeated() * 50;
    }

    private Potion createHealthPotion() {
        return new Potion(newItemId(), "Health Potion", "Restores 40 HP", 20, 40, 0);
    }

    private String newItemId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    public void saveLeaderboard() throws IOException {
        leaderboardRepository.saveToFile();
    }

    public void loadLeaderboard() throws IOException {
        leaderboardRepository.loadFromFile();
    }

    public List<LeaderboardEntry> getTopPlayers(int limit) {
        return leaderboardRepository.getTopPlayers(limit);
    }

    public List<Potion> getPotions(Inventory inventory) {
        return inventory.getItems().stream()
                .filter(item -> Potion.TYPE.equals(item.getType()))
                .map(Potion.class::cast)
                .collect(Collectors.toList());
    }

    public List<String> getSortedItemNames(Inventory inventory) {
        return inventory.getItems().stream()
                .map(Item::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }

    public int calculateTotalDefeatedEnemies() {
        return leaderboardRepository.getAllEntries().stream()
                .mapToInt(LeaderboardEntry::getEnemiesDefeated)
                .sum();
    }

    public double calculateAverageLevel() {
        return leaderboardRepository.getAllEntries().stream()
                .mapToInt(LeaderboardEntry::getLevel)
                .average()
                .orElse(0);
    }

    public Map<String, Long> countPlayersByHeroClass() {
        return leaderboardRepository.getAllEntries().stream()
                .collect(Collectors.groupingBy(LeaderboardEntry::getHeroClass,
                        TreeMap::new, Collectors.counting()));
    }

    public Optional<LeaderboardEntry> findBestPlayer() {
        return leaderboardRepository.getAllEntries().stream()
                .max(Comparator.comparingInt(LeaderboardEntry::getScore));
    }
}
