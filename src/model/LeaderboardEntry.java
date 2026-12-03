package model;

import java.util.Comparator;

public class LeaderboardEntry implements Comparable<LeaderboardEntry>{
    private final String playerName;
    private final String heroClass;
    private final int level;
    private final int experience;
    private final int enemiesDefeated;
    private final int score;

    public LeaderboardEntry(String playerName, String heroClass, int level,
                            int experience, int enemiesDefeated, int score) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be empty.");
        }
        if (heroClass == null || heroClass.isBlank()) {
            throw new IllegalArgumentException("Hero class cannot be empty.");
        }
        if (level < 1 || experience < 0 || enemiesDefeated < 0 || score < 0) {
            throw new IllegalArgumentException("Leaderboard values are invalid.");
        }

        this.playerName = playerName;
        this.heroClass = heroClass;
        this.level = level;
        this.experience = experience;
        this.enemiesDefeated = enemiesDefeated;
        this.score = score;
    }

    public String getPlayerName() { return playerName; }
    public String getHeroClass() { return heroClass; }
    public int getLevel() { return level; }
    public int getExperience() { return experience; }
    public int getEnemiesDefeated() { return enemiesDefeated; }
    public int getScore() { return score; }

    @Override
    public int compareTo(LeaderboardEntry other) {
        return Integer.compare(other.score, this.score);
    }

    public static final Comparator<LeaderboardEntry> BY_LEVEL =
            Comparator.comparingInt(LeaderboardEntry::getLevel).reversed()
                    .thenComparing(Comparator.comparingInt(
                            LeaderboardEntry::getScore).reversed());

    @Override
    public String toString() {
        return playerName + " | " + heroClass + " | level " + level
                + " | score " + score;
    }
}
