package com.prepai;

import com.prepai.config.AppContext;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.PrepAIException;
import com.prepai.model.AnalyticsData;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptSort;
import com.prepai.model.Difficulty;
import com.prepai.model.HistoryPage;
import com.prepai.model.HistoryQuery;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;
import com.prepai.model.ResultData;
import com.prepai.model.SortDirection;
import com.prepai.model.Theme;
import com.prepai.model.User;
import com.prepai.service.AnalyticsService;
import com.prepai.service.AttemptService;
import com.prepai.service.AuthService;
import com.prepai.service.DashboardService;
import com.prepai.service.DashboardService.DashboardData;
import com.prepai.service.QuizService;
import com.prepai.service.QuizService.PreparedQuiz;
import com.prepai.service.SettingsService;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EndToEndFlowTest {

    @Test
    void testFullEndToEndUserFlow(@TempDir Path tempDir) throws Exception {
        Path dbPath = tempDir.resolve("e2e_test.db");
        DatabaseManager dbManager = new DatabaseManager(dbPath.toString());
        dbManager.initialize();

        AppContext context = new AppContext(dbManager);
        AuthService authService = context.getAuthService();
        QuizService quizService = context.getQuizService();
        DashboardService dashboardService = context.getDashboardService();
        AnalyticsService analyticsService = context.getAnalyticsService();
        AttemptService attemptService = context.getAttemptService();
        SettingsService settingsService = context.getSettingsService();

        User user1 = authService.register("Alice Smith", "alice@prep.edu", "Password123!", "Password123!");
        assertNotNull(user1);
        assertEquals("Alice Smith", user1.getFullName());

        User loginUser1 = authService.login("alice@prep.edu", "Password123!");
        assertNotNull(loginUser1);
        assertEquals(user1.getId(), loginUser1.getId());
        context.getSessionManager().setCurrentUser(loginUser1);

        QuizSetup setup = new QuizSetup(Set.of(1), Difficulty.EASY, 10);
        PreparedQuiz prepared = quizService.prepare(setup);
        QuizSession session = prepared.session();
        assertEquals(10, session.getTotalQuestions());

        List<McqQuestion> questions = session.getQuestions();
        Map<Integer, AnswerOption> answers = new HashMap<>();

        for (int i = 0; i < 7; i++) {
            McqQuestion q = questions.get(i);
            int position = i + 1;
            AnswerOption chosen = (i < 5) ? q.getCorrectOption() : (q.getCorrectOption() == AnswerOption.A ? AnswerOption.B : AnswerOption.A);
            session.select(position, chosen);
            answers.put(position, chosen);
        }

        assertEquals(7, session.answeredCount());

        QuizService.AttemptSubmission submission = quizService.buildAttempt(
                session,
                session.getAnswersSnapshot(),
                user1.getId(),
                false,
                120,
                TimeUtil.nowUtc()
        );
        int attemptId = quizService.submit(submission);
        assertEquals(1, attemptId);

        ResultData resultData = attemptService.loadResult(user1.getId(), attemptId);
        assertNotNull(resultData);
        assertEquals(50.0, resultData.summary().scorePercent(), 0.001);
        assertEquals(5, resultData.summary().correct());
        assertEquals(10, resultData.summary().total());
        assertEquals(3, resultData.notAnsweredCount());

        DashboardData dashboardData = dashboardService.loadDashboard(user1.getId());
        assertEquals(7, dashboardData.overallStats().questionsAnswered());
        assertEquals(1, dashboardData.overallStats().quizzesTaken());
        assertEquals(50.0, dashboardData.overallStats().averageScore(), 0.001);
        assertEquals(50.0, dashboardData.overallStats().bestScore(), 0.001);
        assertEquals(1, dashboardData.recentAttempts().size());
        assertEquals(attemptId, dashboardData.recentAttempts().get(0).id());

        AnalyticsData analyticsData = analyticsService.loadAnalytics(user1.getId());
        assertEquals(7, analyticsData.overallStats().questionsAnswered());
        assertEquals(1, analyticsData.overallStats().quizzesTaken());
        assertEquals(50.0, analyticsData.overallStats().averageScore(), 0.001);
        assertEquals(50.0, analyticsData.overallStats().bestScore(), 0.001);
        assertEquals(1, analyticsData.scorePoints().size());
        assertEquals(50.0, analyticsData.scorePoints().get(0).scorePercent(), 0.001);

        HistoryPage historyPage = attemptService.loadHistory(
                user1.getId(),
                new HistoryQuery(null, null, AttemptSort.DATE, SortDirection.DESC, 1, 10)
        );
        assertEquals(1, historyPage.totalFiltered());
        assertEquals(50.0, historyPage.rows().get(0).scorePercent(), 0.001);
        assertEquals(5, historyPage.rows().get(0).correct());
        assertEquals(10, historyPage.rows().get(0).total());

        settingsService.saveTheme(user1.getId(), Theme.DARK);
        assertEquals(Theme.DARK, settingsService.getUserTheme(user1.getId()));

        context.getSessionManager().clear();

        User user2 = authService.register("Bob Jones", "bob@prep.edu", "SecretPass99#", "SecretPass99#");
        assertNotNull(user2);
        context.getSessionManager().setCurrentUser(user2);

        assertThrows(PrepAIException.class, () -> attemptService.loadResult(user2.getId(), attemptId));
        assertThrows(PrepAIException.class, () -> attemptService.loadReview(user2.getId(), attemptId));

        HistoryPage bobHistory = attemptService.loadHistory(
                user2.getId(),
                new HistoryQuery(null, null, AttemptSort.DATE, SortDirection.DESC, 1, 10)
        );
        assertEquals(0, bobHistory.totalFiltered());

        DashboardData bobDashboard = dashboardService.loadDashboard(user2.getId());
        assertEquals(0, bobDashboard.overallStats().questionsAnswered());
        assertEquals(0, bobDashboard.overallStats().quizzesTaken());
        assertEquals(0.0, bobDashboard.overallStats().averageScore(), 0.001);

        assertEquals(Theme.LIGHT, settingsService.getUserTheme(user2.getId()));

        context.getSessionManager().clear();

        User reloadedUser1 = authService.login("alice@prep.edu", "Password123!");
        context.getSessionManager().setCurrentUser(reloadedUser1);
        assertEquals(Theme.DARK, settingsService.getUserTheme(reloadedUser1.getId()));
    }
}
