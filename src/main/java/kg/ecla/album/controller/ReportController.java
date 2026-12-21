package kg.ecla.album.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import kg.ecla.album.App;
import kg.ecla.album.db.MemoryDao;
import kg.ecla.album.db.ReportDao;
import kg.ecla.album.game.Friendship;
import kg.ecla.album.model.GameRecord;
import kg.ecla.album.model.Memory;
import kg.ecla.album.model.PlaceCount;
import kg.ecla.album.security.Session;

import java.io.IOException;
import java.util.List;

/**
 * Report screen: the 5 funniest memories, the records of the mini games
 * (a JOIN of memory and game_score), memories per place and the friendship level.
 */
public class ReportController {

    @FXML private TableView<Memory> topTable;
    @FXML private TableColumn<Memory, String> topTitle;
    @FXML private TableColumn<Memory, String> topDate;
    @FXML private TableColumn<Memory, Integer> topFunny;
    @FXML private TableView<PlaceCount> placeTable;
    @FXML private TableColumn<PlaceCount, String> placeName;
    @FXML private TableColumn<PlaceCount, String> placeBuilding;
    @FXML private TableColumn<PlaceCount, Integer> placeCount;
    @FXML private TableView<GameRecord> recordTable;
    @FXML private TableColumn<GameRecord, String> recGame;
    @FXML private TableColumn<GameRecord, String> recMemory;
    @FXML private TableColumn<GameRecord, Integer> recBest;
    @FXML private TableColumn<GameRecord, Integer> recAttempts;
    @FXML private TableColumn<GameRecord, String> recDate;
    @FXML private Label friendshipLabel;
    @FXML private Label fullHearts;
    @FXML private Label emptyHearts;
    @FXML private Label totalLabel;

    @FXML
    private void initialize() {
        bindColumns();
        int userId = Session.getUser().getId();
        try {
            ReportDao reportDao = new ReportDao();
            topTable.setItems(FXCollections.observableArrayList(
                    new MemoryDao(Session.getCrypto()).findTop5(userId)));
            List<PlaceCount> places = reportDao.countByPlace(userId);
            placeTable.setItems(FXCollections.observableArrayList(places));
            recordTable.setItems(FXCollections.observableArrayList(reportDao.findRecords(userId)));
            showFriendship(Friendship.percent(reportDao.bestPerGame(userId)));
            totalLabel.setText("Всего моментов: " + places.stream().mapToInt(PlaceCount::getCount).sum());
        } catch (Exception e) {
            Dialogs.error("Не удалось построить отчёт.", e);
        }
    }

    private void bindColumns() {
        topTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        topDate.setCellValueFactory(new PropertyValueFactory<>("happenedOn"));
        topFunny.setCellValueFactory(new PropertyValueFactory<>("funnyLevel"));
        placeName.setCellValueFactory(new PropertyValueFactory<>("placeTitle"));
        placeBuilding.setCellValueFactory(new PropertyValueFactory<>("buildingTitle"));
        placeCount.setCellValueFactory(new PropertyValueFactory<>("count"));
        recGame.setCellValueFactory(new PropertyValueFactory<>("gameName"));
        recMemory.setCellValueFactory(new PropertyValueFactory<>("memoryTitle"));
        recBest.setCellValueFactory(new PropertyValueFactory<>("bestScore"));
        recAttempts.setCellValueFactory(new PropertyValueFactory<>("attempts"));
        recDate.setCellValueFactory(new PropertyValueFactory<>("lastPlayed"));
    }

    private void showFriendship(int percent) {
        friendshipLabel.setText("Уровень дружбы: " + percent + "%");
        int full = Friendship.fullHearts(percent);
        fullHearts.setText("♥".repeat(full));
        emptyHearts.setText("♥".repeat(10 - full));
    }

    @FXML
    private void onBack() throws IOException {
        App.showScreen("menu.fxml");
    }
}
