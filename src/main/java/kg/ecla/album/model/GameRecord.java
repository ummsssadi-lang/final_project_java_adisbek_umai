package kg.ecla.album.model;

/**
 * One row of the "records" report: the result of a JOIN of game_score with memory.
 * Getters are read by the TableView of the report screen.
 */
public class GameRecord {

    private final String gameName;
    private final String memoryTitle;
    private final int bestScore;
    private final int attempts;
    private final String lastPlayed;

    public GameRecord(String gameName, String memoryTitle, int bestScore, int attempts, String lastPlayed) {
        this.gameName = gameName;
        this.memoryTitle = memoryTitle;
        this.bestScore = bestScore;
        this.attempts = attempts;
        this.lastPlayed = lastPlayed;
    }

    public String getGameName() { return gameName; }
    public String getMemoryTitle() { return memoryTitle; }
    public int getBestScore() { return bestScore; }
    public int getAttempts() { return attempts; }
    public String getLastPlayed() { return lastPlayed; }
}
