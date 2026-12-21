package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import kg.ecla.album.App;

import java.io.IOException;

/**
 * Controller of the temporary start screen with the two heroes.
 * It will be replaced by the login screen on day 2.
 */
public class WelcomeController {

    @FXML
    private Label statusLabel;

    @FXML
    private void initialize() {
        statusLabel.setText("Скоро здесь будет экран входа");
    }

    /** Opens the night street (later it will open only after login). */
    @FXML
    private void onWalk() throws IOException {
        App.showScreen("world.fxml");
    }
}
