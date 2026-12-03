package service;

import model.Inventory;
import model.Item;
import model.LeaderboardEntry;
import model.Potion;
import repository.GameRepository;
import repository.LeaderboardRepository;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class GameService {
    private final GameRepository gameRepository;
    private final LeaderboardRepository leaderboardRepository;

    public GameService(GameRepository gameRepository,
                       LeaderboardRepository leaderboardRepository) {
        this.gameRepository = Objects.requireNonNull(gameRepository);
        this.leaderboardRepository = Objects.requireNonNull(leaderboardRepository);
    }

    public void saveProgress(String playerName, String heroClass, int level,
                             int experience, int health, int mana, Inventory inventory)
            throws IOException {
        gameRepository.saveGame(playerName, heroClass, level,
                experience, health, mana, inventory);
    }

    public Optional<GameRepository.GameSaveData> loadProgress() throws IOException {
        return gameRepository.loadGame();
    }

    public void submitResult(LeaderboardEntry entry) {
        leaderboardRepository.addEntry(entry);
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

    // Stream pipeline 1: find potions in the inventory.
    public List<Potion> getPotions(Inventory inventory) {
        return inventory.getItems().stream()
                .filter(item -> item instanceof Potion)
                .map(item -> (Potion) item)
                .collect(Collectors.toList());
    }

    // Stream pipeline 2: create a list of item names in alphabetical order.
    public List<String> getSortedItemNames(Inventory inventory) {
        return inventory.getItems().stream()
                .map(Item::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }

    // Stream pipeline 3: calculate the total value of all items.
    public int calculateInventoryValue(Inventory inventory) {
        return inventory.getItems().stream()
                .mapToInt(Item::getValue)
                .sum();
    }

    // Stream pipeline 4: report how many enemies were defeated by leaderboard players.
    public int calculateTotalDefeatedEnemies() {
        return leaderboardRepository.getAllEntries().stream()
                .mapToInt(LeaderboardEntry::getEnemiesDefeated)
                .sum();
    }
}
