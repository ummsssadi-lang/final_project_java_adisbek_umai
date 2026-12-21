package kg.ecla.album.model;

import java.time.LocalDate;

/**
 * Validation rules of the memory form. Kept apart from the JavaFX controller,
 * so the rules can be checked with JUnit tests.
 */
public final class MemoryRules {

    public static final int MAX_TITLE = 60;
    public static final int MAX_CATEGORY = 30;
    public static final int MAX_STORY = 2000;
    public static final int MAX_NOTE = 500;
    public static final LocalDate FIRST_DATE = LocalDate.of(2015, 1, 1);

    private MemoryRules() {
    }

    /**
     * Checks all fields of the form.
     *
     * @param date null if the typed text was not a real date
     * @return the first problem as a message for the user, or null if everything is fine
     */
    public static String findProblem(String title, String category, Location place, LocalDate date,
                                     int funnyLevel, String story, String note) {
        if (title.isBlank() || title.trim().length() > MAX_TITLE) {
            return "Введите название (до " + MAX_TITLE + " символов).";
        }
        if (category.isBlank() || category.trim().length() > MAX_CATEGORY) {
            return "Выберите категорию (до " + MAX_CATEGORY + " символов).";
        }
        if (place == null) {
            return "Выберите локацию.";
        }
        if (date == null) {
            return "Дата: ДД.ММ.ГГГГ, например 05.09.2019.";
        }
        if (date.isAfter(LocalDate.now())) {
            return "Дата не может быть в будущем.";
        }
        if (date.isBefore(FIRST_DATE)) {
            return "Дата не раньше 01.01.2015.";
        }
        if (funnyLevel < 1 || funnyLevel > 10) {
            return "Смешность от 1 до 10.";
        }
        if (story.isBlank() || story.trim().length() > MAX_STORY) {
            return "Расскажите, что случилось (до " + MAX_STORY + " символов).";
        }
        if (note.length() > MAX_NOTE) {
            return "Заметка до " + MAX_NOTE + " символов.";
        }
        return null;
    }
}
