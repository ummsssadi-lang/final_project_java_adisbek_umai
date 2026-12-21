package kg.ecla.album.game;

/**
 * The buildings of the walk. Each one is a place where our funny moments
 * happened; doorX is the x of its door on its street picture.
 */
public enum Place {
    LYCEUM("Лицей", Street.LYCEUM, 85),
    DORM("Общага", Street.LYCEUM, 230),
    MALL("Азия Молл", Street.MALL, 386);

    private final String title;
    private final Street street;
    private final int doorX;

    Place(String title, Street street, int doorX) {
        this.title = title;
        this.street = street;
        this.doorX = doorX;
    }

    public String getTitle() { return title; }
    public Street getStreet() { return street; }
    public int getDoorX() { return doorX; }
}
