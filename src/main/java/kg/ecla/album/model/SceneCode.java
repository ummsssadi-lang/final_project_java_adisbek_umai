package kg.ecla.album.model;

/**
 * The six story scenes, in story order. A story memory in the album has one of
 * these codes in the column memory.scene_code, so a mini game knows which memory
 * its score belongs to. gameName is the name saved in game_score (null = no mini game).
 */
public enum SceneCode {
    SMETANA(1, "Девочки, есть сметана?", null, Location.DORM_ROOM),
    HIDE(2, "Спрячь Доню", "Спрячь Доню", Location.DORM_BED),
    EXAM(3, "Экзамен БЧТ", "Экзамен БЧТ", Location.CLASSROOM),
    MAKEUP(4, "Накрась Доню", "Накрась Доню", Location.DORM_DAY),
    QUIZ(5, "Тайный телефон Аблы", "Телефон Аблы", Location.LOUNGE),
    BROWS(6, "Брови-брёвна и 0 ресниц", "Брови-брёвна", Location.SALON);

    private final int number;
    private final String title;
    private final String gameName;
    private final Location location;

    SceneCode(int number, String title, String gameName, Location location) {
        this.number = number;
        this.title = title;
        this.gameName = gameName;
        this.location = location;
    }

    public int getNumber() { return number; }
    public String getTitle() { return title; }
    public String getGameName() { return gameName; }
    public Location getLocation() { return location; }
    public boolean hasGame() { return gameName != null; }

    /** The scene that comes after this one, or null after the last scene. */
    public SceneCode next() {
        SceneCode[] all = values();
        return ordinal() + 1 < all.length ? all[ordinal() + 1] : null;
    }

    /** How many scenes have a mini game (used for the friendship level). */
    public static int gameCount() {
        int count = 0;
        for (SceneCode code : values()) {
            if (code.hasGame()) {
                count++;
            }
        }
        return count;
    }
}
