package repository;

import model.Inventory;
import model.Item;
import model.Potion;
import model.Weapon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class GameRepository {
    private final Path savePath;

    public GameRepository(Path savePath) {
        this.savePath = Objects.requireNonNull(savePath);
    }

    public void saveGame(String playerName, String heroClass, int level,
                         int experience, int health, int mana, Inventory inventory)
            throws IOException {
        validateSaveData(playerName, heroClass, level, experience, health, mana);
        Objects.requireNonNull(inventory, "Inventory cannot be null.");

        List<String> lines = new ArrayList<>();
        lines.add("ARCANE_ARENA_SAVE_V1");
        lines.add(encode(playerName));
        lines.add(encode(heroClass));
        lines.add(level + "\t" + experience + "\t" + health + "\t" + mana);

        for (Item item : inventory.getItems()) {
            if (item instanceof Weapon) {
                Weapon weapon = (Weapon) item;
                lines.add("WEAPON\t" + encode(weapon.getId()) + "\t"
                        + encode(weapon.getName()) + "\t"
                        + encode(weapon.getDescription()) + "\t"
                        + weapon.getValue() + "\t" + weapon.getDamageBonus()
                        + "\t" + encode(weapon.getWeaponType()));
            } else if (item instanceof Potion) {
                Potion potion = (Potion) item;
                lines.add("POTION\t" + encode(potion.getId()) + "\t"
                        + encode(potion.getName()) + "\t"
                        + encode(potion.getDescription()) + "\t"
                        + potion.getValue() + "\t" + potion.getHealthRestore()
                        + "\t" + potion.getManaRestore());
            }
        }

        createParentDirectory();
        Files.write(savePath, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public Optional<GameSaveData> loadGame() throws IOException {
        if (!Files.exists(savePath)) return Optional.empty();

        List<String> lines = Files.readAllLines(savePath, StandardCharsets.UTF_8);
        if (lines.size() < 4 || !"ARCANE_ARENA_SAVE_V1".equals(lines.get(0))) {
            throw new IOException("Save file is missing or has an unsupported format.");
        }

        try {
            String playerName = decode(lines.get(1));
            String heroClass = decode(lines.get(2));
            String[] stats = lines.get(3).split("\\t");

            if (stats.length != 4) throw new IllegalArgumentException("Invalid stats line.");

            int level = Integer.parseInt(stats[0]);
            int experience = Integer.parseInt(stats[1]);
            int health = Integer.parseInt(stats[2]);
            int mana = Integer.parseInt(stats[3]);

            validateSaveData(playerName, heroClass, level, experience, health, mana);

            Inventory inventory = new Inventory();
            for (int i = 4; i < lines.size(); i++) {
                if (lines.get(i).isBlank()) continue;
                String[] parts = lines.get(i).split("\\t", -1);

                if ("WEAPON".equals(parts[0]) && parts.length == 7) {
                    inventory.addItem(new Weapon(decode(parts[1]), decode(parts[2]),
                            decode(parts[3]), Integer.parseInt(parts[4]),
                            Integer.parseInt(parts[5]), decode(parts[6])));
                } else if ("POTION".equals(parts[0]) && parts.length == 7) {
                    inventory.addItem(new Potion(decode(parts[1]), decode(parts[2]),
                            decode(parts[3]), Integer.parseInt(parts[4]),
                            Integer.parseInt(parts[5]), Integer.parseInt(parts[6])));
                } else {
                    throw new IllegalArgumentException("Unknown or damaged item record.");
                }
            }

            return Optional.of(new GameSaveData(playerName, heroClass, level,
                    experience, health, mana, inventory));
        } catch (RuntimeException exception) {
            throw new IOException("Save file is damaged or contains invalid data.", exception);
        }
    }

    private void createParentDirectory() throws IOException {
        Path parent = savePath.getParent();
        if (parent != null) Files.createDirectories(parent);
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static void validateSaveData(String playerName, String heroClass,
                                         int level, int experience, int health, int mana) {
        if (playerName == null || playerName.isBlank()
                || heroClass == null || heroClass.isBlank()
                || level < 1 || experience < 0 || health < 0 || mana < 0) {
            throw new IllegalArgumentException("Game save data is invalid.");
        }
    }

    public static class GameSaveData {
        private final String playerName;
        private final String heroClass;
        private final int level;
        private final int experience;
        private final int health;
        private final int mana;
        private final Inventory inventory;

        public GameSaveData(String playerName, String heroClass, int level,
                            int experience, int health, int mana, Inventory inventory) {
            this.playerName = playerName;
            this.heroClass = heroClass;
            this.level = level;
            this.experience = experience;
            this.health = health;
            this.mana = mana;
            this.inventory = inventory;
        }

        public String getPlayerName() { return playerName; }
        public String getHeroClass() { return heroClass; }
        public int getLevel() { return level; }
        public int getExperience() { return experience; }
        public int getHealth() { return health; }
        public int getMana() { return mana; }
        public Inventory getInventory() { return inventory; }
    }
}

