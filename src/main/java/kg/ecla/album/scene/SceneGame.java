package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

import java.util.List;

/**
 * One story scene with its mini game. The scene screen calls these methods:
 * begin() once, then update() and draw() about 60 times per second, and the
 * input methods when the player presses keys or uses the mouse.
 */
public abstract class SceneGame {

    public static final double WIDTH = 900;
    public static final double HEIGHT = 390;

    protected SceneHost host;
    /** Seconds since the scene started (for animations). */
    protected double time;

    public void attach(SceneHost sceneHost) {
        this.host = sceneHost;
    }

    /** Starts the scene, usually with a few lines of dialog. */
    public abstract void begin();

    public void update(double dt) {
        time += dt;
    }

    public abstract void draw(GraphicsContext g);

    /** The instructions shown before the scene starts; the player starts it with "ОК". */
    public abstract Briefing getBriefing();

    /** The keys this scene uses, shown under the canvas while the mini game runs. */
    public abstract String getHint();

    /** Extra buttons for the result panel (e.g. "Сохранить PNG"); none by default. */
    public List<Button> getResultButtons() {
        return List.of();
    }

    public void keyPressed(KeyCode key) {
    }

    public void keyReleased(KeyCode key) {
    }

    public void mousePressed(double x, double y, MouseButton button) {
    }

    public void mouseDragged(double x, double y, MouseButton button) {
    }

    public void mouseReleased(double x, double y, MouseButton button) {
    }

    /** The mouse moved without a button pressed. */
    public void mouseMoved(double x, double y) {
    }
}
