package repository;

import model.LeaderboardEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.stream.Collectors;

public class LeaderboardRepository {
    private final Path filePath;
    private final InMemoryRepository<LeaderboardEntry> entries =
            new InMemoryRepository<>(LeaderboardEntry::getPlayerName);

    public LeaderboardRepository(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath);
    }

    public void addEntry(LeaderboardEntry entry) {
        entries.save(entry);
    }

    public List<LeaderboardEntry> getAllEntries() {
        return entries.findAll();
    }

    public List<LeaderboardEntry> getTopPlayers(int limit) {
        if (limit < 0) throw new IllegalArgumentException("Limit cannot be negative.");

        return entries.findAll().stream()
                .sorted()
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<LeaderboardEntry> getPlayersByMinimumLevel(int minimumLevel) {
        return entries.findAll().stream()
                .filter(entry -> entry.getLevel() >= minimumLevel)
                .sorted(LeaderboardEntry.BY_LEVEL)
                .collect(Collectors.toList());
    }

    public void saveToFile() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) Files.createDirectories(parent);

        List<String> lines = new ArrayList<>();
        lines.add("ARCANE_ARENA_LEADERBOARD_V1");

        for (LeaderboardEntry entry : entries.findAll()) {
            lines.add(encode(entry.getPlayerName()) + "\t"
                    + encode(entry.getHeroClass()) + "\t"
                    + entry.getLevel() + "\t"
                    + entry.getExperience() + "\t"
                    + entry.getEnemiesDefeated() + "\t"
                    + entry.getScore());
        }

        Files.write(filePath, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public void loadFromFile() throws IOException {
        if (!Files.exists(filePath)) return;

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !"ARCANE_ARENA_LEADERBOARD_V1".equals(lines.get(0))) {
            throw new IOException("Leaderboard file has an unsupported format.");
        }

        InMemoryRepository<LeaderboardEntry> loaded =
                new InMemoryRepository<>(LeaderboardEntry::getPlayerName);

        try {
            for (int i = 1; i < lines.size(); i++) {
                if (lines.get(i).isBlank()) continue;
                String[] p = lines.get(i).split("\\t", -1);
                if (p.length != 6) throw new IllegalArgumentException("Invalid row.");

                loaded.save(new LeaderboardEntry(decode(p[0]), decode(p[1]),
                        Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                        Integer.parseInt(p[4]), Integer.parseInt(p[5])));
            }

            // Replace current contents only after the entire file was parsed successfully.
            for (LeaderboardEntry entry : entries.findAll()) {
                entries.deleteById(entry.getPlayerName());
            }
            for (LeaderboardEntry entry : loaded.findAll()) {
                entries.save(entry);
            }
        } catch (RuntimeException exception) {
            throw new IOException("Leaderboard file is damaged.", exception);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
