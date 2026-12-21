package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import kg.ecla.album.game.Characters;
import kg.ecla.album.game.PixelArt;

/**
 * Controller of the temporary start screen.
 * It will be replaced by the login screen on day 2.
 */
public class WelcomeController {

    private static final double SCALE = 8;   // one sprite pixel = 8x8 screen pixels

    @FXML
    private Label statusLabel;

    @FXML
    private Canvas heroesCanvas;

    @FXML
    private void initialize() {
        statusLabel.setText("Скоро здесь будет экран входа");
        GraphicsContext gc = heroesCanvas.getGraphicsContext2D();
        PixelArt.draw(gc, Characters.UMI, Characters.PALETTE, 16, 4, SCALE);
        PixelArt.draw(gc, Characters.DONYA, Characters.PALETTE, 176, 4, SCALE);
    }
}
