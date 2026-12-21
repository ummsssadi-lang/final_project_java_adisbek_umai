package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import kg.ecla.album.App;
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

    @FXML
    private void onAlbum() throws IOException {
        App.showScreen("album.fxml");
    }

    @FXML
    private void onWalk() throws IOException {
        App.showScreen("world.fxml");
    }

    /** Logout: forget the user and the AES key, then go back to the login screen. */
    @FXML
    private void onLogout() throws IOException {
        Session.logout();
        App.showScreen("login.fxml");
    }
}
