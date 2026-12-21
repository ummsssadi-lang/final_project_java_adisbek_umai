package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller of the temporary start screen.
 * It will be replaced by the login screen on day 2.
 */
public class WelcomeController {

    @FXML
    private Label statusLabel;

    @FXML
    private void initialize() {
        statusLabel.setText("Проект запущен. Скоро здесь будет экран входа.");
    }
}
