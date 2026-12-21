package kg.ecla.album.scene;

/** One line of dialog: who speaks and what they say. */
public record Line(String speaker, String text) {

    public static Line of(String speaker, String text) {
        return new Line(speaker, text);
    }
}
