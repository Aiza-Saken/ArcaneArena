# Arcane Arena

Arcane Arena is a Java console turn-based RPG (topic **B1 — Turn-based RPG battle**).
The player creates a hero, fights enemies, uses special abilities and items,
gains experience, levels up, saves the game and competes on the leaderboard.

## Team

| Member | Responsibility |
|---|---|
| Aiza Saken | Character / Hero hierarchy, hero classes and abilities, interfaces |
| Aknur | Inventory, items, repositories (file saving), GameService |
| Yerdaulet | Enemies, battle system, battle strategies |

## Features

- Three hero classes with their own special abilities: **Warrior** (Mighty Strike), **Mage** (Fireball), **Archer** (Piercing Arrow)
- Three enemies with their own behaviour: **Goblin** (can miss), **Skeleton** (every 3rd attack is stronger), **Boss** (critical hits)
- Turn-based combat with two strategies: **Aggressive** (+50% damage) and **Defensive** (−30% received damage)
- HP and mana; normal attacks restore mana; not enough mana → `InsufficientManaException`
- Inventory: potions (health / mana) and weapons (equip for extra damage), search, sorting, statistics
- XP, level up, loot after victories
- Save / load game and a persistent leaderboard (`data/` folder)
- Statistics built with the Stream API

## How to run

Requirements: **JDK 17 or newer** (the project is set up for JDK 21).

**IntelliJ IDEA:** open the project folder → open `src/app/Main.java` → click **Run**.

**Terminal** (from the project folder):

```bash
javac -d out $(find src -name "*.java")
java -cp out app.Main
```

On Windows (PowerShell):

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out app.Main
```

Save files are created in the `data/` folder next to where you start the program.

## Project structure

```
src/
├── app/          Main, GameMenu (console UI)
├── exception/    InsufficientManaException, InvalidActionException
├── interfaces/   Attackable, Levelable, BattleStrategy
├── model/        Character → Hero → Warrior/Mage/Archer, Enemy → Goblin/Skeleton/Boss,
│                 Item → Weapon/Potion, Inventory, Battle, LeaderboardEntry, HeroFactory
├── repository/   Repository<T>, InMemoryRepository<T>, GameRepository, LeaderboardRepository
├── service/      GameService, BattleManager, AggressiveStrategy, DefensiveStrategy
└── util/         Base64Codec
```

## OOP concepts used

| Concept | Where |
|---|---|
| Encapsulation | private fields, validation in constructors (`Character`, `Item`, `LeaderboardEntry`) |
| Inheritance (3 levels) | `Character → Hero → Warrior / Mage / Archer`, `Character → Enemy → Goblin / Skeleton / Boss` |
| Polymorphism | `useSpecialAbility()`, `attack()`, `Item.use()`, `Item.toSaveLine()` |
| Abstraction | abstract `Character`, `Hero`, `Enemy`, `Item`; interfaces `Attackable`, `Levelable`, `BattleStrategy`, `Repository<T>` |
| Custom exceptions | `InsufficientManaException`, `InvalidActionException` |
| Generics | `Repository<T>`, `InMemoryRepository<T>` |
| Collections | `List`, `Set`, `Map` in `Inventory`; `LinkedHashMap` in `InMemoryRepository`, `HeroFactory` |
| Comparable / Comparator | `LeaderboardEntry` (by score / by level), `Inventory.getItemsSortedByValue()` |
| File I/O | `GameRepository`, `LeaderboardRepository` (`Path`, `Files`) |
| Stream API | `GameService` (reports, statistics), `Inventory`, `LeaderboardRepository` |
| Design patterns | **Strategy** (`BattleStrategy`), **Factory** (`HeroFactory`) |

## Screenshots

![Main menu](screenshots/menu.png)
![Battle and InsufficientManaException](screenshots/battle.png)
![Defeat](screenshots/defeat.png)
![Inventory](screenshots/inventory.png)
![Victory and level up](screenshots/victory.png)
![Mage battle](screenshots/mage.png)
![Leaderboard and statistics](screenshots/leaderboard.png)