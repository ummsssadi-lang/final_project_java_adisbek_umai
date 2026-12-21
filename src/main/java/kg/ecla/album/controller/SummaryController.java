package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import kg.ecla.album.App;
import kg.ecla.album.db.ReportDao;
import kg.ecla.album.game.Friendship;
import kg.ecla.album.model.SceneCode;
import kg.ecla.album.security.Session;

import java.io.IOException;
import java.util.Map;

/** Final summary: the best score of all five mini games and the friendship level. */
public class SummaryController {

    @FXML private GridPane scoresGrid;
    @FXML private Label friendshipLabel;
    @FXML private Label fullHearts;
    @FXML private Label emptyHearts;
    @FXML private Label verdictLabel;

    @FXML
    private void initialize() {
        Map<String, Integer> best = Map.of();
        try {
            best = new ReportDao().bestPerGame(Session.getUser().getId());
        } catch (Exception e) {
            Dialogs.error("Не удалось загрузить рекорды.", e);
        }
        int row = 0;
        for (SceneCode code : SceneCode.values()) {
            if (code.hasGame()) {
                Integer score = best.get(code.getGameName());
                scoresGrid.addRow(row++, new Label(code.getGameName()),
                        new Label(score == null ? "-" : score + " / 100"));
            }
        }
        int percent = Friendship.percent(best);
        friendshipLabel.setText("Уровень дружбы: " + percent + "%");
        int full = Friendship.fullHearts(percent);
        fullHearts.setText("♥".repeat(full));
        emptyHearts.setText("♥".repeat(10 - full));
        verdictLabel.setText(percent >= 80 ? "Уми и Доня: дружба на всю жизнь!"
                : percent >= 50 ? "Хорошо! Сыграйте ещё, чтобы побить рекорды."
                : "Есть куда расти: пройдите мини-игры ещё раз.");
    }

    @FXML
    private void onAgain() {
        SceneController.play(SceneCode.SMETANA, true);
    }

    @FXML
    private void onReport() throws IOException {
        App.showScreen("report.fxml");
    }

    @FXML
    private void onMenu() throws IOException {
        App.showScreen("menu.fxml");
    }
}
