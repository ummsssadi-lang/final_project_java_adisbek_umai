package kg.ecla.album.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import kg.ecla.album.App;

/**
 * Small pixel-styled message windows used by all screens.
 * Technical details go only to the log (never passwords or story texts).
 */
public final class Dialogs {

    private static final System.Logger LOG = System.getLogger("kg.ecla.album");

    private Dialogs() {
    }

    /** Shows a friendly error window and writes the technical reason to the log. */
    public static void error(String text, Throwable cause) {
        if (cause != null) {
            LOG.log(System.Logger.Level.WARNING, cause.getClass().getSimpleName() + ": " + cause.getMessage());
        }
        Alert alert = new Alert(Alert.AlertType.ERROR, text, new ButtonType("ОК", ButtonBar.ButtonData.OK_DONE));
        alert.setHeaderText("Упс!");
        style(alert);
        alert.showAndWait();
    }

    public static void info(String header, String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, text, new ButtonType("ОК", ButtonBar.ButtonData.OK_DONE));
        alert.setHeaderText(header);
        style(alert);
        alert.showAndWait();
    }

    /** Asks a yes/no question; returns true only if the user pressed the yes button. */
    public static boolean confirm(String header, String text, String yesLabel) {
        ButtonType yes = new ButtonType(yesLabel, ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("Отмена", ButtonBar.ButtonData.NO);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, yes, no);
        alert.setHeaderText(header);
        style(alert);
        return alert.showAndWait().orElse(no) == yes;
    }

    private static void style(Alert alert) {
        alert.setTitle("FunnyAlbum");
        alert.getDialogPane().getStylesheets().add(App.class.getResource("pixel.css").toExternalForm());
        alert.getDialogPane().setMinWidth(480);
    }
}
