package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import kg.ecla.album.App;
import kg.ecla.album.db.ReportDao;
import kg.ecla.album.model.SceneCode;
import kg.ecla.album.scene.Art;
import kg.ecla.album.security.Session;

import java.io.IOException;
import java.util.Map;

/** "Все сцены": one tile per story scene with its best score; a click plays it. */
public class ScenesController {

    @FXML private FlowPane tilesPane;

    @FXML
    private void initialize() {
        Map<String, Integer> best = Map.of();
        try {
            best = new ReportDao().bestPerGame(Session.getUser().getId());
        } catch (Exception e) {
            Dialogs.error("Не удалось загрузить рекорды.", e);
        }
        for (SceneCode code : SceneCode.values()) {
            tilesPane.getChildren().add(makeTile(code, best.get(code.getGameName())));
        }
    }

    private VBox makeTile(SceneCode code, Integer bestScore) {
        ImageView picture = new ImageView(Art.image(code.getLocation().getPicture()));
        picture.setFitWidth(250);
        picture.setPreserveRatio(true);
        picture.setSmooth(false);
        Label number = new Label("Сцена " + code.getNumber());
        number.getStyleClass().add("scene-badge");
        Label title = new Label(code.getTitle());
        title.getStyleClass().add("card-title");
        title.setWrapText(true);
        title.setMaxWidth(250);
        title.setMinHeight(Region.USE_PREF_SIZE);      // show both lines, never "..."
        String game = !code.hasGame() ? "Без мини-игры"
                : bestScore == null ? "Ещё не играли" : "Рекорд: " + bestScore;
        Label info = new Label(game);
        info.getStyleClass().add("field-label");
        VBox tile = new VBox(6, picture, number, title, info);
        tile.getStyleClass().add("tile");
        tile.setOnMouseClicked(e -> SceneController.play(code, false));
        return tile;
    }

    @FXML
    private void onStory() {
        SceneController.play(SceneCode.SMETANA, true);
    }

    @FXML
    private void onBack() throws IOException {
        App.showScreen("menu.fxml");
    }
}
