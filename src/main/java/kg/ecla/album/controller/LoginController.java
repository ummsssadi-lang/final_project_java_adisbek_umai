package kg.ecla.album.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.Duration;
import kg.ecla.album.App;
import kg.ecla.album.db.UserDao;
import kg.ecla.album.model.User;
import kg.ecla.album.security.Crypto;
import kg.ecla.album.security.LoginGuard;
import kg.ecla.album.security.PasswordUtil;
import kg.ecla.album.security.Session;

import java.util.Arrays;
import java.util.Base64;

/**
 * Login screen. Checks the password against the PBKDF2 hash, creates the AES key
 * in memory, and blocks login for 30 seconds after 5 wrong passwords in a row.
 */
public class LoginController {

    /** One message for any mistake: we never say whether the name or the password was wrong. */
    private static final String GENERAL_ERROR = "Неверное имя пользователя или пароль";

    /** static: the counter survives when the login screen is opened again. */
    private static final LoginGuard GUARD = new LoginGuard();

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;
    @FXML
    private Label messageLabel;

    private final UserDao userDao = new UserDao();
    private Timeline countdown;

    @FXML
    private void initialize() {
        if (GUARD.isLocked()) {
            startCountdown();
        }
    }

    @FXML
    private void onLogin() {
        if (GUARD.isLocked()) {
            return;
        }
        String username = usernameField.getText().trim();
        char[] password = passwordField.getText().toCharArray();
        passwordField.clear();
        if (username.isEmpty() || password.length == 0) {
            messageLabel.setText("Введи имя пользователя и пароль.");
            return;
        }
        // 600 000 PBKDF2 rounds take about a second, so they run in the background
        // and the window does not freeze
        Task<Session.Login> check = new Task<>() {
            @Override
            protected Session.Login call() throws Exception {
                try {
                    return checkPassword(username, password);
                } finally {
                    Arrays.fill(password, '\0');      // wipe the password from memory
                }
            }
        };
        check.setOnSucceeded(e -> onChecked(check.getValue()));
        check.setOnFailed(e -> {
            loginButton.setDisable(false);
            messageLabel.setText("Не удалось войти. Попробуй ещё раз.");
        });
        loginButton.setDisable(true);
        messageLabel.setText("Проверяем...");
        Thread thread = new Thread(check, "login-check");
        thread.setDaemon(true);
        thread.start();
    }

    /** Runs in the background: returns the user and the AES key, or null if the name or password is wrong. */
    private Session.Login checkPassword(String username, char[] password) throws Exception {
        User user = userDao.findByUsername(username);
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            return null;
        }
        // the AES key is made here, from the password, and kept only in memory
        Crypto crypto = new Crypto(password, Base64.getDecoder().decode(user.getKeySalt()));
        return new Session.Login(user, crypto);
    }

    /** Back on the JavaFX thread after the check. */
    private void onChecked(Session.Login login) {
        loginButton.setDisable(false);
        if (login == null) {
            onWrongPassword();
            return;
        }
        GUARD.reset();
        Session.login(login.user(), login.crypto());
        try {
            App.showScreen("menu.fxml");
        } catch (Exception e) {
            messageLabel.setText("Не удалось войти. Попробуй ещё раз.");
        }
    }

    private void onWrongPassword() {
        if (GUARD.recordFailure()) {
            startCountdown();
        } else {
            messageLabel.setText(GENERAL_ERROR);
        }
    }

    /** Disables the button and shows the seconds left, once per second. */
    private void startCountdown() {
        loginButton.setDisable(true);
        showSecondsLeft();
        countdown = new Timeline(new KeyFrame(Duration.seconds(1), e -> showSecondsLeft()));
        countdown.setCycleCount(Timeline.INDEFINITE);
        countdown.play();
    }

    private void showSecondsLeft() {
        if (GUARD.isLocked()) {
            messageLabel.setText("Слишком много попыток. Подожди " + GUARD.secondsLeft() + " сек.");
        } else {
            countdown.stop();
            loginButton.setDisable(false);
            messageLabel.setText("");
        }
    }
}
