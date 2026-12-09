package app;
import repository.GameRepository;
import repository.LeaderboardRepository;
import service.GameService;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        GameRepository gameRepository =
                new GameRepository(Path.of("data", "savegame.txt"));
        LeaderboardRepository leaderboardRepository =
                new LeaderboardRepository(Path.of("data", "leaderboard.txt"));
        GameService gameService = new GameService(gameRepository, leaderboardRepository);
        new GameMenu(gameService).start();
    }
}
