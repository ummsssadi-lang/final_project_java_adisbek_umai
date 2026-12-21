package kg.ecla.album.scene;

import javafx.scene.media.AudioClip;
import kg.ecla.album.App;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Short sound effects (sounds/*.wav, made by tools/make_sounds.py).
 * The "Звук" button turns them on or off until the app is closed.
 */
public final class Sounds {

    private static final Map<String, AudioClip> CLIPS = new HashMap<>();
    private static boolean enabled = true;

    private Sounds() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean on) {
        enabled = on;
    }

    public static void play(String name) {
        if (!enabled) {
            return;
        }
        try {
            CLIPS.computeIfAbsent(name, Sounds::load).play();
        } catch (RuntimeException e) {
            enabled = false;          // no sound card: the game simply stays silent
        }
    }

    private static AudioClip load(String name) {
        URL url = App.class.getResource("sounds/" + name + ".wav");
        return new AudioClip(url.toExternalForm());
    }
}
