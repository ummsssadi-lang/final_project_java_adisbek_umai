package kg.ecla.album.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MemoryRulesTest {

    private static final LocalDate DATE = LocalDate.of(2019, 9, 5);

    private String check(String title, LocalDate date, int funny, String story) {
        return MemoryRules.findProblem(title, "Общага", Location.DORM_ROOM, date, funny, story, "");
    }

    @Test
    void acceptsCorrectMemory() {
        assertNull(check("Сметана", DATE, 10, "Доня спросила про сметану"));
    }

    @Test
    void rejectsEmptyOrTooLongTitle() {
        assertEquals("Введите название (до 60 символов).", check("   ", DATE, 5, "x"));
        assertEquals("Введите название (до 60 символов).", check("a".repeat(61), DATE, 5, "x"));
    }

    @Test
    void rejectsFutureAndTooOldDates() {
        assertEquals("Дата не может быть в будущем.", check("A", LocalDate.now().plusDays(1), 5, "x"));
        assertEquals("Дата не раньше 01.01.2015.", check("A", LocalDate.of(2014, 12, 31), 5, "x"));
    }

    @Test
    void rejectsFunnyLevelOutOfRange() {
        assertEquals("Смешность от 1 до 10.", check("A", DATE, 11, "x"));
        assertEquals("Смешность от 1 до 10.", check("A", DATE, 0, "x"));
    }

    @Test
    void rejectsMissingPlaceAndStory() {
        assertEquals("Выберите локацию.",
                MemoryRules.findProblem("A", "B", null, DATE, 5, "x", ""));
        assertEquals("Расскажите, что случилось (до 2000 символов).", check("A", DATE, 5, " "));
    }
}
