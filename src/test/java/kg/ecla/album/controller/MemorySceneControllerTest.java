package kg.ecla.album.controller;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemorySceneControllerTest {

    @Test
    void shortStoryIsOnePage() {
        assertEquals(List.of("Девочки, есть сметана?"),
                MemorySceneController.splitIntoPages("Девочки, есть сметана?"));
    }

    @Test
    void longStoryIsSplitWithoutBreakingWords() {
        String story = "слово ".repeat(100).trim();
        List<String> pages = MemorySceneController.splitIntoPages(story);
        assertTrue(pages.size() > 1);
        for (String page : pages) {
            assertTrue(page.length() <= 140);
            assertTrue(page.startsWith("слово") && page.endsWith("слово"));
        }
    }
}
