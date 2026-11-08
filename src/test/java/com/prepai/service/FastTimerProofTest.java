package com.prepai.service;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.config.LaunchOptions;
import com.prepai.database.DatabaseManager;
import com.prepai.model.Difficulty;
import com.prepai.model.QuizAttempt;
import com.prepai.model.QuizSetup;
import com.prepai.model.User;
import com.prepai.util.DisplayFormat;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FastTimerProofTest {

    @AfterEach
    void tearDown() {
        AppConfig.init(LaunchOptions.defaults());
    }

    @Test
    void testFastTimerOptionEndToEnd(@TempDir Path tempDir) throws Exception {
        String dbPath = tempDir.resolve("fast_timer.db").toString();
        LaunchOptions opt = LaunchOptions.parse("--dev", "--seconds-per-question=2", "--db=" + dbPath);
        AppConfig.init(opt);

        DatabaseManager dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();
        AppContext context = new AppContext(dbManager);

        User user = context.getUserDao().insert("Timer Student", "timer@university.edu", "hash", TimeUtil.nowUtc());
        context.getSessionManager().setCurrentUser(user);

        String practiceReceipt10Q = DisplayFormat.timeLimit(10);
        System.out.println("FAST TIMER PROOF: Practice receipt for 10 questions = " + practiceReceipt10Q);
        assertEquals("00:20", practiceReceipt10Q);

        QuizSetup setup = new QuizSetup(Set.of(1), Difficulty.EASY, 10);
        QuizService.PreparedQuiz prepared = context.getQuizService().prepare(setup);
        int sessionLimit = prepared.session().getTimeLimitSeconds();
        System.out.println("FAST TIMER PROOF: Session time limit seconds = " + sessionLimit);
        assertEquals(20, sessionLimit);

        QuizAttempt attempt = new QuizAttempt(
                0, user.getId(), Difficulty.EASY, 10, sessionLimit, 15,
                8, 2, 0, 80.0, false, TimeUtil.nowUtc()
        );
        int savedId = context.getQuizAttemptDao().saveAttempt(attempt, Set.of(1), List.of());
        QuizAttempt saved = context.getQuizAttemptDao().findById(savedId).orElseThrow();
        System.out.println("FAST TIMER PROOF: Saved attempt time_limit_seconds = " + saved.getTimeLimitSeconds());
        assertEquals(20, saved.getTimeLimitSeconds());
    }
}
