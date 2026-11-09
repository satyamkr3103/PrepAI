package com.prepai.dao;

import com.prepai.config.AppContext;
import com.prepai.database.DatabaseManager;
import com.prepai.model.AnswerOption;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.OverallStats;
import com.prepai.model.QuizAttempt;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;
import com.prepai.model.ReviewItem;
import com.prepai.service.PracticeService;
import com.prepai.service.QuizService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BankIsolationTest {

    private DatabaseManager dbManager;
    private AppContext appContext;

    @BeforeEach
    public void setUp(@TempDir Path tempDir) throws Exception {
        String dbPath = tempDir.resolve("bank_isolation.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();
        appContext = new AppContext(dbManager);
    }

    @AfterEach
    public void tearDown() {
        appContext.getAppExecutor().shutdown();
    }

    @Test
    public void testBankIsolationAndAiAttemptLifecycle() throws Exception {
        QuestionDao questionDao = appContext.getQuestionDao();
        PracticeService practiceService = appContext.getPracticeService();
        QuizService quizService = appContext.getQuizService();
        QuizAttemptDao attemptDao = appContext.getQuizAttemptDao();
        AnalyticsDao analyticsDao = appContext.getAnalyticsDao();

        int initialBankCount = dbManager.getQuestionCount();
        assertEquals(240, initialBankCount);

        int userId = 1;
        appContext.getUserDao().insert("Student", "student_ai@test.com", "hash", "2026-11-09T00:00:00Z");

        List<PracticeService.PracticeCategoryItem> initialPractice = practiceService.loadPractice(userId);
        int initialCat1Count = questionDao.countAvailable(Set.of(1), Difficulty.EASY);

        List<McqQuestion> aiQuestionsToInsert = List.of(
                new McqQuestion(0, 1, Difficulty.EASY, "AI Question 1?", "A1", "B1", "C1", "D1", AnswerOption.A, "Exp 1"),
                new McqQuestion(0, 1, Difficulty.EASY, "AI Question 2?", "A2", "B2", "C2", "D2", AnswerOption.B, "Exp 2"),
                new McqQuestion(0, 1, Difficulty.EASY, "AI Question 3?", "A3", "B3", "C3", "D3", AnswerOption.C, "Exp 3"),
                new McqQuestion(0, 1, Difficulty.EASY, "AI Question 4?", "A4", "B4", "C4", "D4", AnswerOption.D, "Exp 4"),
                new McqQuestion(0, 1, Difficulty.EASY, "AI Question 5?", "A5", "B5", "C5", "D5", AnswerOption.A, "Exp 5")
        );

        List<McqQuestion> storedAi = questionDao.insertAiQuestions(1, Difficulty.EASY, aiQuestionsToInsert);
        assertEquals(5, storedAi.size());
        for (McqQuestion q : storedAi) {
            assertTrue(q.getId() > 0);
        }

        assertEquals(240, dbManager.getQuestionCount());
        assertEquals(initialCat1Count, questionDao.countAvailable(Set.of(1), Difficulty.EASY));

        List<PracticeService.PracticeCategoryItem> practiceAfterAi = practiceService.loadPractice(userId);
        assertEquals(initialPractice.size(), practiceAfterAi.size());
        for (int i = 0; i < initialPractice.size(); i++) {
            assertEquals(initialPractice.get(i).getCountFor(Difficulty.EASY), practiceAfterAi.get(i).getCountFor(Difficulty.EASY));
        }

        QuizService.PreparedQuiz prepared = quizService.prepare(new QuizSetup(Set.of(1), Difficulty.EASY, 10));
        for (McqQuestion q : prepared.session().getQuestions()) {
            assertTrue(q.getId() <= 240);
        }

        QuizSetup aiSetup = new QuizSetup(Set.of(1), Difficulty.EASY, 5, "Generics & Collections");
        QuizSession aiSession = new QuizSession(storedAi, aiSetup, 5 * 75);

        QuizService.AttemptSubmission submission = quizService.buildAttempt(
                aiSession,
                java.util.Map.of(
                        1, AnswerOption.A,
                        2, AnswerOption.B,
                        3, AnswerOption.C,
                        4, AnswerOption.D,
                        5, AnswerOption.A
                ),
                userId,
                false,
                120,
                "2026-11-09T01:00:00Z"
        );

        int attemptId = quizService.submit(submission);
        assertTrue(attemptId > 0);

        Optional<QuizAttempt> fetchedOpt = attemptDao.findById(attemptId);
        assertTrue(fetchedOpt.isPresent());
        QuizAttempt fetched = fetchedOpt.get();
        assertEquals("Generics & Collections", fetched.getTopic());
        assertEquals(100.0, fetched.getScorePercent(), 0.001);

        List<ReviewItem> reviewItems = attemptDao.findReviewItems(attemptId);
        assertEquals(5, reviewItems.size());
        assertEquals("AI Question 1?", reviewItems.get(0).question().getText());

        OverallStats overall = analyticsDao.overallStats(userId);
        List<CategoryPerformance> catPerf = analyticsDao.categoryPerformance(userId);
        int sumCategoryAnswered = catPerf.stream().mapToInt(CategoryPerformance::answered).sum();
        assertEquals(overall.questionsAnswered(), sumCategoryAnswered);
        assertEquals(5, overall.questionsAnswered());

        List<McqQuestion> orphanAi = questionDao.insertAiQuestions(1, Difficulty.EASY, List.of(
                new McqQuestion(0, 1, Difficulty.EASY, "Orphan AI?", "O1", "O2", "O3", "O4", AnswerOption.A, "Exp")
        ));
        assertEquals(1, orphanAi.size());

        int deleted = questionDao.deleteUnreferencedAiQuestions();
        assertEquals(1, deleted);

        List<ReviewItem> reviewItemsAfterCleanup = attemptDao.findReviewItems(attemptId);
        assertEquals(5, reviewItemsAfterCleanup.size());
    }
}
