package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import kg.ecla.album.App;
import kg.ecla.album.model.SceneCode;
import kg.ecla.album.security.Session;

import java.io.IOException;

/**
 * Main menu, shown after a successful login.
 */
public class MenuController {

    @FXML
    private Label helloLabel;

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

    @FXML
    private void onBackup() {
        Dialogs.info("Бэкап", "Скоро будет.");
    }

    @FXML
    private void onRestore() {
        Dialogs.info("Восстановить", "Скоро будет.");
    }

    /** Logout: forget the user and the AES key, then go back to the login screen. */
    @FXML
    private void onLogout() throws IOException {
        Session.logout();
        App.showScreen("login.fxml");
    }
}
