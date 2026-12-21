package kg.ecla.album.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import kg.ecla.album.App;
import kg.ecla.album.db.MemoryDao;
import kg.ecla.album.model.Memory;
import kg.ecla.album.security.Session;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * The album: every memory as a card (click = open its scene) and the same
 * memories in a TableView with search, add, edit and delete. After every
 * change both views are loaded again from the database.
 */
public class AlbumController {

    @FXML private TextField searchField;
    @FXML private FlowPane cardsPane;
    @FXML private TableView<Memory> memoryTable;
    @FXML private TableColumn<Memory, String> titleColumn;
    @FXML private TableColumn<Memory, String> categoryColumn;
    @FXML private TableColumn<Memory, String> placeColumn;
    @FXML private TableColumn<Memory, String> dateColumn;
    @FXML private TableColumn<Memory, Integer> funnyColumn;
    @FXML private Label statusLabel;

    private MemoryDao memoryDao;

    @FXML
    private void initialize() {
        memoryDao = new MemoryDao(Session.getCrypto());
        // each column reads a getter of Memory: "title" -> getTitle()
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        placeColumn.setCellValueFactory(new PropertyValueFactory<>("placeTitle"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("happenedOn"));
        funnyColumn.setCellValueFactory(new PropertyValueFactory<>("funnyLevel"));
        memoryTable.setRowFactory(table -> {
            var row = new javafx.scene.control.TableRow<Memory>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    onEdit();
                }
            });
            return row;
        });
        // search while typing
        searchField.textProperty().addListener((obs, oldText, newText) -> refresh());
        refresh();
    }

    /** Loads the memories (all, or only those matching the search) into the table and the cards. */
    private void refresh() {
        try {
            int userId = Session.getUser().getId();
            String text = searchField.getText().trim();
            List<Memory> memories = text.isEmpty()
                    ? memoryDao.findAll(userId)
                    : memoryDao.search(userId, text);
            memoryTable.setItems(FXCollections.observableArrayList(memories));
            cardsPane.getChildren().clear();
            for (Memory m : memories) {
                cardsPane.getChildren().add(makeCard(m));
            }
        } catch (Exception e) {
            showError("Не удалось загрузить альбом.");
        }
    }

    /** One card: the picture of the location, the title, the date and how funny it was. */
    private VBox makeCard(Memory m) {
        ImageView picture = new ImageView(new Image(
                App.class.getResourceAsStream("sprites/" + m.getPlace().getPicture())));
        picture.setFitWidth(300);
        picture.setPreserveRatio(true);
        picture.setSmooth(false);
        Label title = new Label(m.getTitle());
        title.setWrapText(true);
        title.setMaxWidth(300);
        title.getStyleClass().add("card-title");
        Label info = new Label(m.getPlace().getTitle() + " · " + m.getHappenedOn());
        info.getStyleClass().add("field-label");
        Label funny = new Label("Смешно: " + m.getFunnyLevel() + "/10");
        funny.getStyleClass().add("field-label");
        VBox card = new VBox(6, picture, title, info, funny);
        card.getStyleClass().add("card");
        card.setOnMouseClicked(e -> openScene(m));
        return card;
    }

    private void openScene(Memory m) {
        try {
            MemorySceneController scene = App.showScreen("memory-scene.fxml");
            scene.show(m);
        } catch (IOException e) {
            showError("Не удалось открыть воспоминание.");
        }
    }

    @FXML
    private void onAdd() {
        Optional<Memory> result = MemoryFormController.open(null);
        result.ifPresent(m -> save(() -> memoryDao.insert(m), "Момент добавлен."));
    }

    @FXML
    private void onEdit() {
        Memory selected = memoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Сначала выбери момент в таблице.");
            return;
        }
        Optional<Memory> result = MemoryFormController.open(selected);
        result.ifPresent(m -> save(() -> memoryDao.update(m), "Изменения сохранены."));
    }

    @FXML
    private void onDelete() {
        Memory selected = memoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Сначала выбери момент в таблице.");
            return;
        }
        ButtonType yes = new ButtonType("Да, удалить", ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("Нет", ButtonBar.ButtonData.NO);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить «" + selected.getTitle() + "»? Рекорды этого момента тоже удалятся.", yes, no);
        confirm.setHeaderText("Удаление");
        confirm.getDialogPane().getStylesheets().add(App.class.getResource("pixel.css").toExternalForm());
        if (confirm.showAndWait().orElse(no) == yes) {
            save(() -> memoryDao.delete(selected.getId(), selected.getUserId()), "Момент удалён.");
        }
    }

    /** Something that talks to the database and may fail. */
    private interface DbAction {
        void run() throws Exception;
    }

    /** Runs a database change, refreshes the views, and shows a message instead of crashing. */
    private void save(DbAction action, String doneMessage) {
        try {
            action.run();
            refresh();
            showInfo(doneMessage);
        } catch (Exception e) {
            showError("Не удалось сохранить. Попробуй ещё раз.");
        }
    }

    private void showInfo(String text) {
        statusLabel.getStyleClass().setAll("label", "info");
        statusLabel.setText(text);
    }

    private void showError(String text) {
        statusLabel.getStyleClass().setAll("label", "error");
        statusLabel.setText(text);
    }

    @FXML
    private void onBack() throws IOException {
        App.showScreen("menu.fxml");
    }
}
