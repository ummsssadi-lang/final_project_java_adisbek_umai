package kg.ecla.album.model;

/**
 * One funny moment that happened with my friend.
 * This is the main entity of the app (full CRUD).
 * "story" and "secretNote" are kept ENCRYPTED in the database;
 * in this class they are always plain, readable text.
 */
public class Memory {

    private int id;
    private int userId;
    private String title;        // short name, e.g. "The burnt pizza"
    private String category;     // e.g. "School", "Trip", "Party"
    private Location place;      // where it happened (has its own picture)
    private String happenedOn;   // date as text YYYY-MM-DD
    private int funnyLevel;      // 1..10, how funny it was
    private String story;        // what happened (encrypted in DB)
    private String secretNote;   // private note (encrypted in DB)

    public Memory(int id, int userId, String title, String category, Location place, String happenedOn,
                  int funnyLevel, String story, String secretNote) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.category = category;
        this.place = place;
        this.happenedOn = happenedOn;
        this.funnyLevel = funnyLevel;
        this.story = story;
        this.secretNote = secretNote;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Location getPlace() { return place; }
    public void setPlace(Location place) { this.place = place; }
    /** For the TableView column "Место". */
    public String getPlaceTitle() { return place.getTitle(); }
    public String getHappenedOn() { return happenedOn; }
    public void setHappenedOn(String happenedOn) { this.happenedOn = happenedOn; }
    public int getFunnyLevel() { return funnyLevel; }
    public void setFunnyLevel(int funnyLevel) { this.funnyLevel = funnyLevel; }
    public String getStory() { return story; }
    public void setStory(String story) { this.story = story; }
    public String getSecretNote() { return secretNote; }
    public void setSecretNote(String secretNote) { this.secretNote = secretNote; }

    @Override
    public String toString() {
        return title;   // used when a Memory is shown in a ComboBox or ListView
    }
}
