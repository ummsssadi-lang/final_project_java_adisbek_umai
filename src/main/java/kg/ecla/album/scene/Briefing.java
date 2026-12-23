package kg.ecla.album.scene;

import java.util.List;

/**
 * The instructions of a scene, shown before it starts (and again with the
 * "Правила" button): the goal, how to play, and how the points are counted.
 */
public record Briefing(String goal, List<String> steps, String points) {
}
