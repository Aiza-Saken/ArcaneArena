package repository;

import exception.InvalidActionException;
import model.Hero;
import model.HeroFactory;
import model.Item;
import model.Potion;
import model.Weapon;
import util.Base64Codec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GameRepository {
    private static final String HEADER = "ARCANE_ARENA_SAVE_V2";
    private static final String NO_WEAPON = "-";

    private final Path savePath;

    public GameRepository(Path savePath) {
        this.savePath = Objects.requireNonNull(savePath);
    }

    public void saveGame(Hero hero) throws IOException {
        Objects.requireNonNull(hero, "Hero cannot be null.");

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.add(Base64Codec.encode(hero.getHeroClass()) + "\t"
                + Base64Codec.encode(hero.getName()));
        lines.add(hero.getLevel() + "\t" + hero.getXp() + "\t" + hero.getHp() + "\t"
                + hero.getMana() + "\t" + hero.getEnemiesDefeated());
        lines.add(hero.getEquippedWeapon()
                .map(Weapon::getId)
                .map(Base64Codec::encode)
                .orElse(NO_WEAPON));

        // No instanceof: every item knows how to save itself (polymorphism).
        hero.getInventory().getItems().stream()
                .map(Item::toSaveLine)
                .forEach(lines::add);

        Path parent = savePath.getParent();
        if (parent != null) Files.createDirectories(parent);

        Files.write(savePath, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public Optional<Hero> loadGame() throws IOException {
        if (!Files.exists(savePath)) return Optional.empty();

        List<String> lines = Files.readAllLines(savePath, StandardCharsets.UTF_8);
        if (lines.size() < 4 || !HEADER.equals(lines.get(0))) {
            throw new IOException("Save file has an unsupported format.");
        }

        try {
            String[] identity = lines.get(1).split("\t", -1);
            String[] stats = lines.get(2).split("\t", -1);
            if (identity.length != 2 || stats.length != 5) {
                throw new IllegalArgumentException("Invalid hero data.");
            }

            Hero hero = HeroFactory.create(Base64Codec.decode(identity[0]),
                    Base64Codec.decode(identity[1]));

            for (int i = 4; i < lines.size(); i++) {
                if (lines.get(i).isBlank()) continue;
                hero.getInventory().addItem(parseItem(lines.get(i)));
            }

            hero.restoreState(Integer.parseInt(stats[0]), Integer.parseInt(stats[1]),
                    Integer.parseInt(stats[2]), Integer.parseInt(stats[3]),
                    Integer.parseInt(stats[4]));

            String weaponLine = lines.get(3);
            if (!NO_WEAPON.equals(weaponLine)) {
                String weaponId = Base64Codec.decode(weaponLine);
                Weapon weapon = hero.getInventory().findById(weaponId)
                        .filter(Weapon.class::isInstance)
                        .map(Weapon.class::cast)
                        .orElseThrow(() -> new IllegalArgumentException("Equipped weapon not found."));
                hero.equipWeapon(weapon);
            }

            return Optional.of(hero);
        } catch (RuntimeException | InvalidActionException exception) {
            throw new IOException("Save file is damaged or contains invalid data.", exception);
        }
    }

    private Item parseItem(String line) {
        String[] parts = line.split("\t", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Damaged item record.");
        }

        return switch (parts[0]) {
            case Weapon.TYPE -> new Weapon(Base64Codec.decode(parts[1]),
                    Base64Codec.decode(parts[2]), Base64Codec.decode(parts[3]),
                    Integer.parseInt(parts[4]), Integer.parseInt(parts[5]),
                    Base64Codec.decode(parts[6]));
            case Potion.TYPE -> new Potion(Base64Codec.decode(parts[1]),
                    Base64Codec.decode(parts[2]), Base64Codec.decode(parts[3]),
                    Integer.parseInt(parts[4]), Integer.parseInt(parts[5]),
                    Integer.parseInt(parts[6]));
            default -> throw new IllegalArgumentException("Unknown item type: " + parts[0]);
        };
    }
}
