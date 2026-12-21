package kg.ecla.album.model;

import kg.ecla.album.game.Place;

/**
 * Where a memory happened. Every location has its own pixel picture
 * (shown on the memory card and in the scene) and belongs to one
 * building on the street map. In the database we store its name, e.g. "DORM_ROOM".
 */
public enum Location {
    DORM_ROOM("Комната в общаге", Place.DORM, "loc_dorm_room.png"),
    DORM_BED("Нижняя койка", Place.DORM, "loc_dorm_bed.png"),
    LOUNGE("Комната отдыха", Place.DORM, "loc_lounge.png"),
    WASHROOM("Умывалка", Place.DORM, "loc_washroom.png"),
    CLASSROOM("Класс в лицее", Place.LYCEUM, "loc_classroom.png"),
    SALON("Салон в Азия Молле", Place.MALL, "loc_salon.png");

    private final String title;
    private final Place building;
    private final String picture;

    Location(String title, Place building, String picture) {
        this.title = title;
        this.building = building;
        this.picture = picture;
    }

    public String getTitle() { return title; }
    public Place getBuilding() { return building; }
    public String getPicture() { return picture; }

    @Override
    public String toString() {
        return title;   // shown in the ComboBox of the memory form
    }
}
