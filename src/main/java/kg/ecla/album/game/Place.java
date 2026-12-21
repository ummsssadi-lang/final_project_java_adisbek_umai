package kg.ecla.album.game;

/**
 * The buildings on the street. Each one is a place where our funny
 * moments happened; doorX is the x of its door on the street picture.
 */
public enum Place {
    LYCEUM("Лицей", 85),
    DORM("Общага", 230),
    MALL("Азия Молл", 386);

    private final String title;
    private final int doorX;

    Place(String title, int doorX) {
        this.title = title;
        this.doorX = doorX;
    }

    public String getTitle() { return title; }
    public int getDoorX() { return doorX; }
}
