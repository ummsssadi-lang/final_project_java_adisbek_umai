package kg.ecla.album;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import kg.ecla.album.controller.Dialogs;
import kg.ecla.album.db.Database;
import kg.ecla.album.db.UserDao;
import kg.ecla.album.security.Session;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Starting point of the JavaFX application.
 * It opens the main window and knows how to switch between screens.
 */
public class App extends Application {

    private static Stage stage;

    @Override
    public void start(Stage primaryStage) throws IOException, SQLException {
        Database.init();   // creates ~/.funnyalbum/album.db and the tables on first run
        // pixel font for the whole app (Press Start 2P, SIL Open Font License)
        Font.loadFont(App.class.getResourceAsStream("fonts/PressStart2P-Regular.ttf"), 11);
        stage = primaryStage;
        // any unexpected error shows a friendly window instead of closing the app
        // (runLater: the window is shown after the current event, never in the middle of drawing)
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> Platform.runLater(() ->
                Dialogs.error("Что-то пошло не так. Попробуйте ещё раз.", error)));
        stage.getIcons().add(new Image(App.class.getResourceAsStream("app-icon.png")));
        stage.setTitle("FunnyAlbum — Общага и Лицей: воспоминания Уми и Дони");
        stage.setMinWidth(800);
        stage.setMinHeight(560);
        // first run (no account yet) -> create account, otherwise -> login
        showScreen(new UserDao().hasAnyUser() ? "login.fxml" : "setup.fxml");
        stage.show();
    }

    /**
     * Replaces the content of the window with another FXML screen.
     *
     * @param fxmlName file name inside resources/kg/ecla/album, e.g. "login.fxml"
     * @return the controller of the new screen, so the caller can pass data to it
     */
    public static <T> T showScreen(String fxmlName) throws IOException {
        // every screen except login and setup needs a logged-in user
        boolean open = fxmlName.equals("login.fxml") || fxmlName.equals("setup.fxml");
        if (!open && !Session.isLoggedIn()) {
            fxmlName = "login.fxml";
        }
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxmlName));
        Parent root = loader.load();
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root, 900, 600));
        } else {
            stage.getScene().setRoot(root);
        }
        return loader.getController();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
