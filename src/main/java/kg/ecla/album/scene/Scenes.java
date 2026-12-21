package kg.ecla.album.scene;

import kg.ecla.album.model.SceneCode;

/** Creates the scene object for a scene code. */
public final class Scenes {

    private Scenes() {
    }

    public static SceneGame create(SceneCode code) {
        return switch (code) {
            case SMETANA -> new SmetanaScene();
            case HIDE -> new HideScene();
            case EXAM -> new ExamScene();
            case MAKEUP -> new MakeupScene();
            case QUIZ -> new QuizScene();
            default -> throw new IllegalStateException("Scene not ready yet: " + code);
        };
    }
}
