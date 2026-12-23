package kg.ecla.album.controller;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Window;
import kg.ecla.album.App;
import kg.ecla.album.db.GameScoreDao;
import kg.ecla.album.db.MemoryDao;
import kg.ecla.album.model.Memory;
import kg.ecla.album.model.SceneCode;
import kg.ecla.album.scene.Art;
import kg.ecla.album.scene.Briefing;
import kg.ecla.album.scene.Line;
import kg.ecla.album.scene.SceneGame;
import kg.ecla.album.scene.SceneHost;
import kg.ecla.album.scene.Scenes;
import kg.ecla.album.scene.Sounds;
import kg.ecla.album.security.Session;

import java.io.IOException;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * The screen of one story scene: header (title, score, sound, menu), the canvas
 * of the scene, and under it the dialog box, the answer buttons or the result.
 * The scene itself (SceneGame) only draws and plays; this class does the rest,
 * including saving the score to game_score at the end.
 */
public class SceneController implements SceneHost {

    private static final double LETTERS_PER_SECOND = 45;

    /** "Начать историю": after a scene the "Дальше" button opens the next one. */
    private static boolean storyMode;

    @FXML private BorderPane root;
    @FXML private Canvas canvas;
    @FXML private Label titleLabel;
    @FXML private Label scoreLabel;
    @FXML private Label hintLabel;
    @FXML private Button soundButton;
    @FXML private VBox dialogBox;
    @FXML private Label speakerLabel;
    @FXML private Label textLabel;
    @FXML private FlowPane choicesBox;
    @FXML private HBox controlsBox;
    @FXML private VBox resultBox;
    @FXML private Label resultLabel;
    @FXML private HBox resultButtons;
    @FXML private VBox briefingBox;
    @FXML private Label briefingTitle;
    @FXML private Label briefingGoal;
    @FXML private VBox briefingSteps;
    @FXML private Label briefingPoints;
    @FXML private Button briefingOk;

    private SceneCode code;
    private Memory memory;
    private SceneGame game;
    private AnimationTimer timer;
    private boolean paused;
    private boolean finished;
    private boolean started;          // the player pressed "ОК" in the instructions
    private boolean briefing;         // the instructions are on the screen

    // dialog state: the lines being shown, how many letters are visible, what comes after
    private List<Line> lines;
    private int lineIndex;
    private double shownLetters;
    private Runnable afterDialog;
    private IntConsumer choiceHandler;

    /** Opens the scene screen and starts a scene. */
    public static void play(SceneCode code, boolean story) {
        storyMode = story;
        try {
            SceneController controller = App.showScreen("scene.fxml");
            controller.start(code);
        } catch (Exception e) {
            Dialogs.error("Не удалось открыть сцену.", e);
        }
    }

    @FXML
    private void initialize() {
        root.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        root.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            if (isPlaying()) {
                game.keyReleased(e.getCode());
            }
        });
        canvas.setOnMousePressed(e -> {
            if (lines != null) {
                advanceDialog();
            } else if (isPlaying()) {
                game.mousePressed(e.getX(), e.getY(), e.getButton());
            }
        });
        canvas.setOnMouseDragged(e -> {
            if (isPlaying()) {
                game.mouseDragged(e.getX(), e.getY(), e.getButton());
            }
        });
        canvas.setOnMouseReleased(e -> {
            if (isPlaying()) {
                game.mouseReleased(e.getX(), e.getY(), e.getButton());
            }
        });
        canvas.setOnMouseMoved(e -> {
            if (isPlaying()) {
                game.mouseMoved(e.getX(), e.getY());
            }
        });
        dialogBox.setOnMouseClicked(e -> advanceDialog());
        updateSoundButton();
        // keys go to the focused node; the canvas takes the focus so the filter above sees them
        canvas.setFocusTraversable(true);
        Platform.runLater(canvas::requestFocus);
    }

    private void start(SceneCode sceneCode) throws Exception {
        code = sceneCode;
        memory = new MemoryDao(Session.getCrypto()).findOrCreateStory(Session.getUser().getId(), code);
        titleLabel.setText("Сцена " + code.getNumber() + ". " + code.getTitle());
        setScore(0);
        scoreLabel.setVisible(code.hasGame());
        game = Scenes.create(code);
        game.attach(this);
        startLoop();
        showBriefing();
    }

    /** Shows the instructions of the scene; the scene starts (or goes on) with "ОК". */
    private void showBriefing() {
        Briefing b = game.getBriefing();
        briefingTitle.setText("Правила: " + code.getTitle());
        briefingGoal.setText("Цель: " + b.goal());
        briefingSteps.getChildren().clear();
        for (int i = 0; i < b.steps().size(); i++) {
            Label step = new Label((i + 1) + ". " + b.steps().get(i));
            step.setWrapText(true);
            briefingSteps.getChildren().add(step);
        }
        briefingPoints.setText("Очки: " + b.points());
        briefing = true;
        briefingBox.setVisible(true);
        briefingBox.setManaged(true);
        if (!started) {
            showOnly(null);
        }
        hintLabel.setText("Прочитай правила и нажми «ОК, играть!» или Enter");
        Platform.runLater(briefingOk::requestFocus);
    }

    @FXML
    private void onBriefingOk() {
        if (!briefing) {
            return;
        }
        briefing = false;
        briefingBox.setVisible(false);
        briefingBox.setManaged(false);
        canvas.requestFocus();
        if (!started) {
            started = true;
            hintLabel.setText("Space или клик: дальше · Esc: пауза");
            game.begin();
        } else {
            paused = false;
            hintLabel.setText(lines != null ? "Space или клик: дальше · Esc: пауза" : game.getHint());
        }
    }

    @FXML
    private void onRules() {
        if (game == null || finished || briefing) {
            return;
        }
        if (started) {
            paused = true;
        }
        showBriefing();
    }

    /** Is the mini game itself running (no dialog, no pause, not finished)? */
    private boolean isPlaying() {
        return game != null && started && !briefing && lines == null && choiceHandler == null && !paused
                && !finished;
    }

    private void startLoop() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        timer = new AnimationTimer() {
            private long last;

            @Override
            public void handle(long now) {
                double dt = last == 0 ? 0 : Math.min((now - last) / 1e9, 0.05);
                last = now;
                if (!paused) {
                    game.update(dt);           // animations go on while a dialog line is shown
                    typeLetters(dt);
                }
                g.setImageSmoothing(false);
                game.draw(g);
                if (paused) {
                    drawPause(g);
                }
            }
        };
        timer.start();
    }

    private void drawPause(GraphicsContext g) {
        g.setFill(Color.rgb(0, 0, 0, 0.55));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        Art.text(g, "ПАУЗА", canvas.getWidth() / 2, 180, 28, Art.YELLOW, TextAlignment.CENTER);
        Art.text(g, "Esc: продолжить", canvas.getWidth() / 2, 230, 12, Art.CREAM, TextAlignment.CENTER);
    }

    private void onKeyPressed(KeyEvent e) {
        KeyCode key = e.getCode();
        if (briefing) {
            if (key == KeyCode.ENTER || key == KeyCode.SPACE) {
                onBriefingOk();
            }
            e.consume();
            return;
        }
        if (key == KeyCode.ESCAPE) {
            if (!finished) {
                paused = !paused;
            }
            e.consume();
            return;
        }
        if (finished || paused) {
            return;                       // buttons of the result panel keep working
        }
        if (lines != null) {
            if (key == KeyCode.SPACE || key == KeyCode.ENTER) {
                advanceDialog();
            }
        } else if (choiceHandler != null) {
            int index = digit(key);
            if (index >= 0 && index < choicesBox.getChildren().size()) {
                pick(index);
            }
        } else {
            game.keyPressed(key);
        }
        e.consume();                      // so Space does not press a focused button
    }

    /** 1..9 on the main keyboard or the numpad -> 0..8, any other key -> -1. */
    private static int digit(KeyCode key) {
        String name = key.getName();      // "1" or "Numpad 1"
        char last = name.charAt(name.length() - 1);
        return Character.isDigit(last) && key.isDigitKey() ? last - '1' : -1;
    }

    // ---------- dialog ----------

    @Override
    public void say(List<Line> newLines, Runnable then) {
        lines = newLines;
        lineIndex = 0;
        afterDialog = then;
        showOnly(dialogBox);
        hintLabel.setText("Space или клик: дальше · Esc: пауза");
        choicesBox.getChildren().clear();
        showLine();
    }

    private void showLine() {
        Line line = lines.get(lineIndex);
        speakerLabel.setText(line.speaker());
        textLabel.setText("");
        shownLetters = 0;
    }

    /** Types the current line letter by letter. */
    private void typeLetters(double dt) {
        if (lines == null) {
            return;
        }
        String text = lines.get(lineIndex).text();
        int before = (int) shownLetters;
        shownLetters = Math.min(text.length(), shownLetters + dt * LETTERS_PER_SECOND);
        int now = (int) shownLetters;
        if (now != before) {
            textLabel.setText(text.substring(0, now));
            if (now % 3 == 0) {
                Sounds.play("blip");
            }
        }
    }

    /** Space or click: first shows the whole line, then goes to the next one. */
    private void advanceDialog() {
        if (lines == null || paused) {
            return;
        }
        String text = lines.get(lineIndex).text();
        if (shownLetters < text.length()) {
            shownLetters = text.length();
            textLabel.setText(text);
        } else if (lineIndex + 1 < lines.size()) {
            lineIndex++;
            showLine();
        } else {
            lines = null;
            showOnly(controlsBox);
            hintLabel.setText(game.getHint());
            if (afterDialog != null) {
                afterDialog.run();
            }
        }
    }

    @Override
    public void choose(String speaker, String question, List<String> options, IntConsumer onPick) {
        lines = null;
        showOnly(dialogBox);
        speakerLabel.setText(speaker);
        textLabel.setText(question);
        choicesBox.getChildren().clear();
        for (int i = 0; i < options.size(); i++) {
            int index = i;
            Button button = new Button((i + 1) + ". " + options.get(i));
            button.getStyleClass().add("choice");
            button.setOnAction(e -> pick(index));
            choicesBox.getChildren().add(button);
        }
        choiceHandler = onPick;
        hintLabel.setText("Клик или клавиши 1-" + options.size() + ": ответить · Esc: пауза");
    }

    private void pick(int index) {
        IntConsumer handler = choiceHandler;
        choiceHandler = null;
        choicesBox.getChildren().clear();
        showOnly(controlsBox);
        hintLabel.setText(game.getHint());
        handler.accept(index);
    }

    // ---------- the rest of SceneHost ----------

    @Override
    public void setControls(Node... controls) {
        controlsBox.getChildren().setAll(controls);
    }

    @Override
    public void setScore(int score) {
        scoreLabel.setText("Очки: " + score);
    }

    @Override
    public void setHint(String hint) {
        hintLabel.setText(hint);
    }

    @Override
    public void playSound(String name) {
        Sounds.play(name);
    }

    @Override
    public void showError(String text, Throwable cause) {
        Dialogs.error(text, cause);
    }

    @Override
    public Window getWindow() {
        return root.getScene().getWindow();
    }

    @Override
    public void finish(Integer score, String summary) {
        finished = true;
        lines = null;
        choiceHandler = null;
        String saved = "";
        if (score != null) {
            setScore(score);
            try {
                new GameScoreDao().insert(memory.getId(), code.getGameName(), score);
                saved = "\nРезультат сохранён: " + score + " очков из 100.";
            } catch (Exception e) {
                Dialogs.error("Не удалось сохранить результат, попробуйте ещё раз.", e);
            }
        }
        Sounds.play("win");
        resultLabel.setText(summary + saved);
        fillResultButtons();
        showOnly(resultBox);
        hintLabel.setText("");
    }

    private void fillResultButtons() {
        resultButtons.getChildren().clear();
        SceneCode next = code.next();
        if (storyMode && next != null) {
            resultButtons.getChildren().add(button("Дальше: сцена " + next.getNumber(), () -> play(next, true)));
        }
        if (next == null) {
            resultButtons.getChildren().add(button("Итоги", () -> open("summary.fxml")));
        }
        resultButtons.getChildren().add(button("Сыграть ещё", () -> play(code, storyMode)));
        for (Button extra : game.getResultButtons()) {
            extra.getStyleClass().add("secondary");
            resultButtons.getChildren().add(extra);
        }
        resultButtons.getChildren().add(button("Все сцены", () -> open("scenes.fxml")));
        resultButtons.getChildren().getFirst().getStyleClass().remove("secondary");
    }

    private Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("secondary");
        b.setOnAction(e -> {
            timer.stop();
            action.run();
        });
        return b;
    }

    private void showOnly(Node visible) {
        for (Node n : List.of(dialogBox, controlsBox, resultBox)) {
            n.setVisible(n == visible);
            n.setManaged(n == visible);
        }
    }

    private void updateSoundButton() {
        soundButton.setText(Sounds.isEnabled() ? "Звук: вкл" : "Звук: выкл");
    }

    @FXML
    private void onSound() {
        Sounds.setEnabled(!Sounds.isEnabled());
        updateSoundButton();
    }

    /** Leaving before the end saves nothing. */
    @FXML
    private void onMenu() {
        timer.stop();
        open("menu.fxml");
    }

    private void open(String fxml) {
        try {
            App.showScreen(fxml);
        } catch (IOException e) {
            Dialogs.error("Не удалось открыть экран.", e);
        }
    }
}
