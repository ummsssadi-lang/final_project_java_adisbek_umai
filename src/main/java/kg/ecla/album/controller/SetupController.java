package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import kg.ecla.album.App;
import kg.ecla.album.db.MemoryDao;
import kg.ecla.album.db.StarterMemories;
import kg.ecla.album.db.UserDao;
import kg.ecla.album.model.Memory;
import kg.ecla.album.model.User;
import kg.ecla.album.security.Crypto;

import java.util.Arrays;
import java.util.Base64;

/**
 * "Create account" screen, shown only on the first run (when the user table is empty).
 */
public class SetupController {

    private static final int MIN_PASSWORD = 8;
    private static final String NAME_PATTERN = "[A-Za-zА-Яа-яЁё0-9_]{3,20}";

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmField;
    @FXML
    private Label errorLabel;

    private final UserDao userDao = new UserDao();

    @FXML
    private void onCreate() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getText().toCharArray();
        char[] confirm = confirmField.getText().toCharArray();
        try {
            String problem = validate(username, password, confirm);
            if (problem != null) {
                errorLabel.setText(problem);
                return;
            }
            User user = userDao.create(username, password);
            addStarterMemories(user, password);
            App.showScreen("login.fxml");
        } catch (Exception e) {
            // never show a stack trace to the user
            errorLabel.setText("Не удалось создать аккаунт. Попробуй ещё раз.");
        } finally {
            Arrays.fill(password, '\0');   // wipe our copies of the password
            Arrays.fill(confirm, '\0');
        }
    }

    /** Puts our six stories into the new album, encrypted with the new user's key. */
    private void addStarterMemories(User user, char[] password) throws Exception {
        Crypto crypto = new Crypto(password, Base64.getDecoder().decode(user.getKeySalt()));
        MemoryDao memoryDao = new MemoryDao(crypto);
        for (Memory m : StarterMemories.forUser(user.getId())) {
            memoryDao.insert(m);
        }
    }

    /** Returns a message for the user, or null if everything is fine. */
    private String validate(String username, char[] password, char[] confirm) {
        if (username.isEmpty()) {
            return "Введи имя пользователя.";
        }
        if (!username.matches(NAME_PATTERN)) {
            return "Имя: от 3 до 20 букв, цифр или _.";
        }
        if (password.length < MIN_PASSWORD) {
            return "Пароль должен быть не короче " + MIN_PASSWORD + " символов.";
        }
        if (!Arrays.equals(password, confirm)) {
            return "Пароли не совпадают.";
        }
        return null;
    }
}
