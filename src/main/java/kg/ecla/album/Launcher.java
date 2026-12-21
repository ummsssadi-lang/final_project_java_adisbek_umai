package kg.ecla.album;

/**
 * Plain main class that does NOT extend Application.
 * The Windows installer (jpackage) starts the app through this class,
 * because then JavaFX can be loaded from the classpath.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
