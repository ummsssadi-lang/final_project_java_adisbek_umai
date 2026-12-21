package kg.ecla.album.game;

/**
 * The two streets of the walk. In real life the lyceum and Asia Mall are in
 * different parts of the city, so each has its own street picture; a bus stop
 * on each street takes you to the other one.
 */
public enum Street {
    LYCEUM("street_lyceum.png", 420, "Едем к Азия Моллу!"),
    MALL("street_mall.png", 60, "Едем обратно к лицею!");

    private final String picture;
    private final int busStopX;
    private final String busMessage;

    Street(String picture, int busStopX, String busMessage) {
        this.picture = picture;
        this.busStopX = busStopX;
        this.busMessage = busMessage;
    }

    public String getPicture() { return picture; }
    public int getBusStopX() { return busStopX; }
    public String getBusMessage() { return busMessage; }

    /** Where the bus from this street goes. */
    public Street other() {
        return this == LYCEUM ? MALL : LYCEUM;
    }
}
