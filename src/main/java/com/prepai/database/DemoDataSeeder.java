package com.prepai.database;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizAttempt;
import com.prepai.model.User;
import com.prepai.service.ScoreCalculator;
import com.prepai.util.TimeUtil;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DemoDataSeeder {

    private static final Logger LOGGER = Logger.getLogger(DemoDataSeeder.class.getName());

    public static final String DEMO_FULL_NAME = "Ananya Kumar";
    public static final String DEMO_EMAIL = "demo@example.com";
    public static final String DEMO_PASSWORD = "Demo1234";

    private static final Map<Integer, Double> CATEGORY_SKILLS = Map.of(
            5, 0.88,
            1, 0.78,
            2, 0.78,
            3, 0.75,
            4, 0.70,
            8, 0.66,
            6, 0.58,
            7, 0.45
    );

    private DemoDataSeeder() {
    }

    public static boolean seed(AppContext context) {
        try {
            if (context.getUserDao().emailExists(DEMO_EMAIL)) {
                LOGGER.info("Demo data already present");
                return false;
            }

            User user = context.getAuthService().register(DEMO_FULL_NAME, DEMO_EMAIL, DEMO_PASSWORD, DEMO_PASSWORD);
            int userId = user.getId();

            Random random = new Random(42);
            int totalAttempts = 23;

            int[] counts = {10, 20, 30, 20, 10, 20, 30, 10, 20, 20, 30, 10, 20, 10, 20, 30, 20, 10, 20, 30, 20, 10, 20};
            Difficulty[] difficulties = {
                    Difficulty.EASY, Difficulty.MEDIUM, Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD,
                    Difficulty.MEDIUM, Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD, Difficulty.MEDIUM,
                    Difficulty.EASY, Difficulty.HARD, Difficulty.MEDIUM, Difficulty.EASY, Difficulty.MEDIUM,
                    Difficulty.HARD, Difficulty.MEDIUM, Difficulty.EASY, Difficulty.HARD, Difficulty.MEDIUM,
                    Difficulty.HARD, Difficulty.MEDIUM, Difficulty.HARD
            };

            int[][] categorySelections = {
                    {1}, {2}, {3}, {4}, {5},
                    {6}, {7}, {8}, {1, 2}, {3, 4},
                    {5, 6}, {7, 8}, {1, 3}, {2, 4}, {5, 7},
                    {6, 8}, {1, 5}, {2, 6}, {3, 7}, {4, 8},
                    {1, 2, 5}, {3, 4, 5}, {5}
            };

            Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
            List<Instant> timestamps = new ArrayList<>();
            for (int i = 0; i < totalAttempts; i++) {
                if (i == totalAttempts - 1) {
                    timestamps.add(now.minus(3, ChronoUnit.HOURS));
                } else if (i == totalAttempts - 2) {
                    timestamps.add(now.minus(1, ChronoUnit.DAYS).minus(4, ChronoUnit.HOURS));
                } else {
                    int daysAgo = (int) (74 - ((double) i / (totalAttempts - 2) * 72));
                    int hourOffset = 8 + (i % 8);
                    int minOffset = (i * 13) % 60;
                    timestamps.add(now.minus(daysAgo, ChronoUnit.DAYS).minus(hourOffset, ChronoUnit.HOURS).minus(minOffset, ChronoUnit.MINUTES));
                }
            }
            Collections.sort(timestamps);

            for (int i = 0; i < totalAttempts; i++) {
                int qCount = counts[i];
                Difficulty difficulty = difficulties[i];
                Set<Integer> catIds = new HashSet<>();
                for (int cid : categorySelections[i]) {
                    catIds.add(cid);
                }

                List<McqQuestion> available = context.getQuestionDao().findByCategoriesAndDifficulty(catIds, difficulty);
                if (available.size() < qCount) {
                    for (int fallbackCid = 1; fallbackCid <= 8; fallbackCid++) {
                        if (!catIds.contains(fallbackCid)) {
                            catIds.add(fallbackCid);
                            available = context.getQuestionDao().findByCategoriesAndDifficulty(catIds, difficulty);
                            if (available.size() >= qCount) {
                                break;
                            }
                        }
                    }
                }

                List<McqQuestion> pool = new ArrayList<>(available);
                Collections.shuffle(pool, random);
                int actualCount = Math.min(qCount, pool.size());
                List<McqQuestion> selectedQuestions = pool.subList(0, actualCount);

                int timeLimit = actualCount * AppConfig.SECONDS_PER_QUESTION;
                boolean isAutoSubmitted = (i == 4 || i == 15);
                int timeTaken;
                if (isAutoSubmitted) {
                    timeTaken = timeLimit;
                } else {
                    double fraction = 0.55 + (random.nextDouble() * 0.38);
                    timeTaken = Math.max(30, (int) (timeLimit * fraction));
                }

                double trendBonus = ((double) i / (double) totalAttempts) * 0.10;

                List<AttemptAnswer> answers = new ArrayList<>();
                for (int pos = 1; pos <= actualCount; pos++) {
                    McqQuestion q = selectedQuestions.get(pos - 1);
                    double baseSkill = CATEGORY_SKILLS.getOrDefault(q.getCategoryId(), 0.65);
                    double effectiveAccuracy = Math.min(0.96, baseSkill + trendBonus);

                    AnswerOption selectedOption;
                    boolean isCorrect;

                    if (random.nextDouble() < 0.04) {
                        selectedOption = null;
                        isCorrect = false;
                    } else if (random.nextDouble() < effectiveAccuracy) {
                        selectedOption = q.getCorrectOption();
                        isCorrect = true;
                    } else {
                        List<AnswerOption> wrongOptions = new ArrayList<>();
                        for (AnswerOption opt : AnswerOption.values()) {
                            if (opt != q.getCorrectOption()) {
                                wrongOptions.add(opt);
                            }
                        }
                        selectedOption = wrongOptions.get(random.nextInt(wrongOptions.size()));
                        isCorrect = false;
                    }

                    answers.add(new AttemptAnswer(0, 0, q.getId(), pos, selectedOption, isCorrect));
                }

                ScoreCalculator.ScoreResult scoreResult = ScoreCalculator.calculate(actualCount, answers);
                String submittedAt = TimeUtil.parse(timestamps.get(i).toString()).toString();

                QuizAttempt attempt = new QuizAttempt(
                        0,
                        userId,
                        difficulty,
                        actualCount,
                        timeLimit,
                        timeTaken,
                        scoreResult.correctCount(),
                        scoreResult.wrongCount(),
                        scoreResult.unansweredCount(),
                        scoreResult.scorePercent(),
                        isAutoSubmitted,
                        submittedAt
                );

                context.getQuizAttemptDao().saveAttempt(attempt, catIds, answers);
            }

            LOGGER.info("Demo data seeding completed: 23 attempts successfully seeded for demo@example.com");
            return true;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to seed demo data", e);
            throw new RuntimeException("Demo data seeding failed", e);
        }
    }
}
