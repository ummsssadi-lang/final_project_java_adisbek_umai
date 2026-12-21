package kg.ecla.album.model;

/** Report row: how many memories happened in one location. */
public class PlaceCount {

    private final Location location;
    private final int count;

    public PlaceCount(Location location, int count) {
        this.location = location;
        this.count = count;
    }

    public Location getLocation() { return location; }
    public String getPlaceTitle() { return location.getTitle(); }
    public String getBuildingTitle() { return location.getBuilding().getTitle(); }
    public int getCount() { return count; }
}
