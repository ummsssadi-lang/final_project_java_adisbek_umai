package kg.ecla.album.model;

import kg.ecla.album.game.Place;

/**
 * Where a memory happened. Every location has its own pixel picture
 * (shown on the memory card and in the scene) and belongs to one
 * building on the street map. In the database we store its name, e.g. "DORM_ROOM".
 */
public enum Location {
    DORM_ROOM("Комната в общаге", Place.DORM, "loc_dorm_room.png", true),
    DORM_DAY("Комната днём", Place.DORM, "loc_dorm_day.png", true),
    DORM_BED("Нижняя койка", Place.DORM, "loc_dorm_bed.png", true),
    LOUNGE("Комната отдыха", Place.DORM, "loc_lounge.png", true),
    WASHROOM("Умывалка", Place.DORM, "loc_washroom.png", true),
    CLASSROOM("Класс в лицее", Place.LYCEUM, "loc_classroom.png", true),
    SALON("Салон в Азия Молле", Place.MALL, "loc_salon.png", false),
    FOODCOURT("Фудкорт Азия Молла", Place.MALL, "loc_foodcourt.png", false);

    private final String title;
    private final Place building;
    private final String picture;
    private final boolean school;     // lyceum years: the heroes wear the school uniform

    Location(String title, Place building, String picture, boolean school) {
        this.title = title;
        this.building = building;
        this.picture = picture;
        this.school = school;
    }

    public String getTitle() { return title; }
    public Place getBuilding() { return building; }
    public String getPicture() { return picture; }
    public boolean isSchool() { return school; }

    @Override
    public String toString() {
        return title;   // shown in the ComboBox of the memory form
    }
}
