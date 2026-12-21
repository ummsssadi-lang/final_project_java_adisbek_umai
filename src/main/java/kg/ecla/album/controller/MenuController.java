package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import kg.ecla.album.App;
import kg.ecla.album.db.BackupService;
import kg.ecla.album.model.SceneCode;
import kg.ecla.album.security.Session;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Main menu, shown after a successful login.
 */
public class MenuController {

    @FXML
    private Label helloLabel;

    private final BackupService backupService = new BackupService();

    @FXML
    private void initialize() {
        helloLabel.setText("Привет, " + Session.getUser().getUsername() + "!");
    }

    /** "Начать историю": the six scenes one after another. */
    @FXML
    private void onStory() {
        SceneController.play(SceneCode.SMETANA, true);
    }

    @FXML
    private void onScenes() throws IOException {
        App.showScreen("scenes.fxml");
    }

    @FXML
    private void onAlbum() throws IOException {
        App.showScreen("album.fxml");
    }

    @FXML
    private void onWalk() throws IOException {
        App.showScreen("world.fxml");
    }

    @FXML
    private void onReport() throws IOException {
        App.showScreen("report.fxml");
    }

    /** Saves a copy of the whole database to a file chosen by the user. */
    @FXML
    private void onBackup() {
        FileChooser chooser = dbChooser("Куда сохранить бэкап");
        chooser.setInitialFileName("album-backup-" + LocalDate.now() + ".db");
        File file = chooser.showSaveDialog(helloLabel.getScene().getWindow());
        if (file == null) {
            return;
        }
        Path target = file.getName().contains(".") ? file.toPath() : Path.of(file.getPath() + ".db");
        try {
            backupService.backup(target);
            Dialogs.info("Бэкап готов", "Копия сохранена:\n" + target
                    + "\nИстории и секреты в ней зашифрованы.");
        } catch (IllegalArgumentException e) {
            Dialogs.error(e.getMessage(), null);
        } catch (Exception e) {
            Dialogs.error("Не удалось сделать бэкап, попробуйте ещё раз.", e);
        }
    }

    /** Replaces all data with a backup file, then asks to log in again. */
    @FXML
    private void onRestore() {
        File file = dbChooser("Выберите файл бэкапа").showOpenDialog(helloLabel.getScene().getWindow());
        if (file == null) {
            return;
        }
        boolean yes = Dialogs.confirm("Восстановление", "Текущие данные будут заменены данными из бэкапа. "
                + "Пароль станет тем, который был в момент бэкапа. Продолжить?", "Да, восстановить");
        if (!yes) {
            return;
        }
        try {
            backupService.restore(file.toPath());
            Session.logout();
            App.showScreen("login.fxml");
            Dialogs.info("Готово", "Данные восстановлены. Войдите снова.");
        } catch (IllegalArgumentException e) {
            Dialogs.error(e.getMessage() + ". Текущие данные не изменены.", null);
        } catch (Exception e) {
            Dialogs.error("Не удалось восстановить данные.", e);
        }
    }

    private static FileChooser dbChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("База альбома (*.db)", "*.db"));
        return chooser;
    }

    /** Logout: forget the user and the AES key, then go back to the login screen. */
    @FXML
    private void onLogout() throws IOException {
        Session.logout();
        App.showScreen("login.fxml");
    }
}
