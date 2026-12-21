package kg.ecla.album.model;

/**
 * Result of one mini game round.
 * Each score belongs to a memory (foreign key memory_id),
 * so we can show "best scores per memory" with a JOIN.
 */
public class GameScore {

    private int id;
    private int memoryId;
    private String gameName;   // e.g. "Спрячь Доню" (see SceneCode.getGameName)
    private int score;
    private String playedOn;   // date as text YYYY-MM-DD

    public GameScore(int id, int memoryId, String gameName, int score, String playedOn) {
        this.id = id;
        this.memoryId = memoryId;
        this.gameName = gameName;
        this.score = score;
        this.playedOn = playedOn;
    }

    public int getId() { return id; }
    public int getMemoryId() { return memoryId; }
    public String getGameName() { return gameName; }
    public int getScore() { return score; }
    public String getPlayedOn() { return playedOn; }
}
