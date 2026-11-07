package com.prepai.database;

import com.prepai.dao.CategoryDao;
import com.prepai.dao.QuestionDao;
import com.prepai.dao.sqlite.SqliteCategoryDao;
import com.prepai.dao.sqlite.SqliteQuestionDao;
import com.prepai.exception.DatabaseException;
import com.prepai.model.Category;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SeedValidationTest {

    private static DatabaseManager dbManager;
    private static CategoryDao categoryDao;
    private static QuestionDao questionDao;

    @BeforeAll
    static void setupDatabase(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("seed_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        categoryDao = new SqliteCategoryDao(dbManager);
        questionDao = new SqliteQuestionDao(dbManager);
    }

    @Test
    void testTotalQuestionsAndCategories() throws DatabaseException {
        int qCount = dbManager.getQuestionCount();
        int cCount = dbManager.getCategoryCount();

        assertEquals(8, cCount, "Must have exactly 8 categories");
        assertTrue(qCount >= 240, "Must have at least 240 total questions");
    }

    @Test
    void testEveryCategoryHasTenQuestionsPerDifficulty() throws DatabaseException {
        List<Category> categories = categoryDao.findAll();
        assertEquals(8, categories.size());

        for (Category cat : categories) {
            for (Difficulty diff : Difficulty.values()) {
                int count = questionDao.countAvailable(Set.of(cat.getId()), diff);
                assertTrue(count >= 10, "Category " + cat.getName() + " must have >= 10 " + diff + " questions, found: " + count);
            }
        }
    }

    @Test
    void testQuestionFieldIntegrityAndLetterDistribution() throws DatabaseException {
        List<Category> categories = categoryDao.findAll();
        Set<String> uniqueQuestionTexts = new HashSet<>();

        for (Category cat : categories) {
            Map<String, Integer> letterCounts = new HashMap<>();
            int categoryTotal = 0;

            for (Difficulty diff : Difficulty.values()) {
                List<McqQuestion> questions = questionDao.findByCategoriesAndDifficulty(Set.of(cat.getId()), diff);
                for (McqQuestion q : questions) {
                    categoryTotal++;

                    assertNotNull(q.getText());
                    assertFalse(q.getText().isBlank(), "Question text cannot be blank");
                    assertTrue(uniqueQuestionTexts.add(q.getText()), "Duplicate question text: " + q.getText());

                    assertNotNull(q.getOptionA());
                    assertFalse(q.getOptionA().isBlank());
                    assertNotNull(q.getOptionB());
                    assertFalse(q.getOptionB().isBlank());
                    assertNotNull(q.getOptionC());
                    assertFalse(q.getOptionC().isBlank());
                    assertNotNull(q.getOptionD());
                    assertFalse(q.getOptionD().isBlank());

                    Set<String> options = Set.of(
                            q.getOptionA().trim().toLowerCase(),
                            q.getOptionB().trim().toLowerCase(),
                            q.getOptionC().trim().toLowerCase(),
                            q.getOptionD().trim().toLowerCase()
                    );
                    assertEquals(4, options.size(), "All 4 options must be distinct for: " + q.getText());

                    assertNotNull(q.getCorrectOption());
                    String correctLetter = q.getCorrectOption().name();
                    assertTrue(Set.of("A", "B", "C", "D").contains(correctLetter));
                    letterCounts.put(correctLetter, letterCounts.getOrDefault(correctLetter, 0) + 1);

                    assertNotNull(q.getExplanation());
                    assertFalse(q.getExplanation().isBlank(), "Explanation cannot be blank for: " + q.getText());
                }
            }

            for (Map.Entry<String, Integer> entry : letterCounts.entrySet()) {
                double share = (double) entry.getValue() / categoryTotal;
                assertTrue(share <= 0.35, "Category " + cat.getName() + " letter " + entry.getKey()
                        + " share " + share + " exceeds 35% (" + entry.getValue() + "/" + categoryTotal + ")");
            }
        }
    }
}

