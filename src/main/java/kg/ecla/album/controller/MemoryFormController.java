package kg.ecla.album.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.converter.LocalDateStringConverter;
import kg.ecla.album.App;
import kg.ecla.album.model.Location;
import kg.ecla.album.model.Memory;
import kg.ecla.album.security.Session;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;

/**
 * Add / edit form for one memory, shown as a dialog. "Сохранить" checks every
 * field first; if something is wrong, the dialog stays open with a message.
 */
public class MemoryFormController {

    private static final int MAX_TITLE = 60;
    private static final int MAX_CATEGORY = 30;
    private static final int MAX_STORY = 2000;
    private static final int MAX_NOTE = 500;
    /** STRICT: a date like 31.02.2024 is an error, not silently changed to 29.02. */
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    @FXML private TextField titleField;
    @FXML private ComboBox<String> categoryBox;
    @FXML private ComboBox<Location> placeBox;
    @FXML private DatePicker datePicker;
    @FXML private Spinner<Integer> funnySpinner;
    @FXML private TextArea storyArea;
    @FXML private TextArea noteArea;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        categoryBox.getItems().addAll("Общага", "Учёба", "Красота", "Игры", "Прогулки");
        placeBox.getItems().addAll(Location.values());
        // dates are typed and shown as 31.12.2025 (in the database they are stored as 2025-12-31)
        datePicker.setConverter(new LocalDateStringConverter(DATE_FORMAT, DATE_FORMAT));
        datePicker.setPromptText("ДД.ММ.ГГГГ");
    }

    /**
     * Shows the form. For a new memory pass null.
     *
     * @return the filled memory if the user pressed "Сохранить", or empty if "Отмена"
     */
    public static Optional<Memory> open(Memory existing) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("memory-form.fxml"));
            Parent form = loader.load();
            MemoryFormController controller = loader.getController();
            if (existing != null) {
                controller.fill(existing);
            }
            Dialog<Memory> dialog = new Dialog<>();
            dialog.setTitle(existing == null ? "Новый момент" : "Изменить момент");
            dialog.getDialogPane().setContent(form);
            dialog.getDialogPane().getStylesheets().add(App.class.getResource("pixel.css").toExternalForm());
            ButtonType saveType = new ButtonType("Сохранить", ButtonType.OK.getButtonData());
            ButtonType cancelType = new ButtonType("Отмена", ButtonType.CANCEL.getButtonData());
            dialog.getDialogPane().getButtonTypes().addAll(saveType, cancelType);
            // check the fields BEFORE the dialog closes; consume() keeps it open
            Button save = (Button) dialog.getDialogPane().lookupButton(saveType);
            save.addEventFilter(ActionEvent.ACTION, e -> {
                if (!controller.isValid()) {
                    e.consume();
                }
            });
            dialog.setResultConverter(button -> button == saveType ? controller.toMemory(existing) : null);
            return dialog.showAndWait();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private void fill(Memory m) {
        titleField.setText(m.getTitle());
        categoryBox.setValue(m.getCategory());
        placeBox.setValue(m.getPlace());
        datePicker.setValue(LocalDate.parse(m.getHappenedOn()));
        funnySpinner.getValueFactory().setValue(m.getFunnyLevel());
        storyArea.setText(m.getStory());
        noteArea.setText(m.getSecretNote());
    }

    /** Checks every field and shows the first problem. */
    private boolean isValid() {
        String problem = findProblem();
        errorLabel.setText(problem == null ? "" : problem);
        return problem == null;
    }

    private String findProblem() {
        String title = titleField.getText().trim();
        String category = categoryText();
        if (title.isEmpty()) {
            return "Введи название.";
        }
        if (title.length() > MAX_TITLE) {
            return "Название: не больше " + MAX_TITLE + " символов.";
        }
        if (category.isEmpty()) {
            return "Выбери или введи категорию.";
        }
        if (category.length() > MAX_CATEGORY) {
            return "Категория: не больше " + MAX_CATEGORY + " символов.";
        }
        if (placeBox.getValue() == null) {
            return "Выбери место.";
        }
        LocalDate date = readDate();
        if (date == null) {
            return "Дата: ДД.ММ.ГГГГ, например 05.09.2019.";
        }
        if (date.isAfter(LocalDate.now())) {
            return "Дата не может быть в будущем.";
        }
        if (storyArea.getText().isBlank()) {
            return "Напиши, что случилось.";
        }
        if (storyArea.getText().length() > MAX_STORY) {
            return "История: не больше " + MAX_STORY + " символов.";
        }
        if (noteArea.getText().length() > MAX_NOTE) {
            return "Секрет: не больше " + MAX_NOTE + " символов.";
        }
        return null;
    }

    /** The date from the picker; typed text is read too. Returns null if it is not a real date. */
    private LocalDate readDate() {
        try {
            String typed = datePicker.getEditor().getText().trim();
            if (typed.isEmpty()) {
                return null;
            }
            LocalDate date = LocalDate.parse(typed, DATE_FORMAT);
            datePicker.setValue(date);
            return date;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String categoryText() {
        // in an editable ComboBox the typed text is in its editor
        String typed = categoryBox.getEditor().getText();
        return typed == null ? "" : typed.trim();
    }

    private Memory toMemory(Memory existing) {
        int id = existing == null ? 0 : existing.getId();
        return new Memory(id, Session.getUser().getId(), titleField.getText().trim(), categoryText(),
                placeBox.getValue(), datePicker.getValue().toString(), funnySpinner.getValue(),
                storyArea.getText().trim(), noteArea.getText().trim());
    }
}
