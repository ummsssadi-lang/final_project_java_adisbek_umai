package kg.ecla.album.scene;

import javafx.scene.Node;
import javafx.stage.Window;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * What the scene screen offers to a scene: the dialog box, answer buttons,
 * the score in the header, sounds, and saving the result. The scene itself
 * only draws on the canvas and reacts to keys and the mouse.
 */
public interface SceneHost {

    /** Shows the lines one after another (typed letter by letter), then runs "then". */
    void say(List<Line> lines, Runnable then);

    /** Shows a question with answer buttons; keys 1..4 work too. onPick gets the index. */
    void choose(String speaker, String question, List<String> options, IntConsumer onPick);

    /** Puts the scene's own buttons (palette, "Готово!") under the canvas. */
    void setControls(Node... controls);

    void setScore(int score);

    void setHint(String hint);

    void playSound(String name);

    /** Ends the mini game: saves the score to game_score (null = nothing to save) and shows the result. */
    void finish(Integer score, String summary);

    /** Shows a friendly error window (details go to the log only). */
    void showError(String text, Throwable cause);

    /** The window, for FileChooser. */
    Window getWindow();
}
