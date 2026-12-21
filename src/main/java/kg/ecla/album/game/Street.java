package kg.ecla.album.game;

/**
 * The two streets of the walk. In real life the lyceum and Asia Mall are in
 * different parts of the city, so each has its own street picture. The walk
 * menu "⋮ > Воспоминания" moves the heroes from one place to another.
 */
public enum Street {
    LYCEUM("street_lyceum.png"),
    MALL("street_mall.png");

    private final String picture;

    Street(String picture) {
        this.picture = picture;
    }

    public String getPicture() { return picture; }
}
