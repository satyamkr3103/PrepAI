package com.prepai.service;

import com.prepai.ai.AiPromptBuilder;
import com.prepai.ai.AiQuestionParser;
import com.prepai.ai.GroqClient;
import com.prepai.config.AppConfig;
import com.prepai.dao.CategoryDao;
import com.prepai.dao.QuestionDao;
import com.prepai.exception.AiException;
import com.prepai.exception.DatabaseException;
import com.prepai.exception.ValidationException;
import com.prepai.model.Category;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

public class AiQuizService {

    private final QuestionDao questionDao;
    private final CategoryDao categoryDao;
    private final GroqClient groqClient;
    private final Random random;

    public AiQuizService(QuestionDao questionDao, CategoryDao categoryDao, GroqClient groqClient) {
        this(questionDao, categoryDao, groqClient, new Random());
    }

    public AiQuizService(QuestionDao questionDao, CategoryDao categoryDao, GroqClient groqClient, Random random) {
        this.questionDao = Objects.requireNonNull(questionDao, "QuestionDao cannot be null");
        this.categoryDao = Objects.requireNonNull(categoryDao, "CategoryDao cannot be null");
        this.groqClient = Objects.requireNonNull(groqClient, "GroqClient cannot be null");
        this.random = (random != null) ? random : new Random();
    }

    public QuizService.PreparedQuiz generate(int subjectId, String topic, Difficulty difficulty, int count)
            throws AiException, DatabaseException, ValidationException {
        Objects.requireNonNull(difficulty, "Difficulty cannot be null");

        if (count < AppConfig.AI_MIN_QUESTIONS || count > AppConfig.AI_MAX_QUESTIONS) {
            throw new ValidationException("Question count must be between "
                    + AppConfig.AI_MIN_QUESTIONS + " and " + AppConfig.AI_MAX_QUESTIONS);
        }

        Optional<Category> categoryOpt = categoryDao.findAll().stream()
                .filter(c -> c.getId() == subjectId)
                .findFirst();
        if (categoryOpt.isEmpty()) {
            throw new ValidationException("Subject not found for id: " + subjectId);
        }
        String subjectName = categoryOpt.get().getName();

        String cleanTopic = AiPromptBuilder.sanitizeTopic(topic);
        AiPromptBuilder.PromptBundle prompt = AiPromptBuilder.buildPrompt(subjectName, cleanTopic, difficulty, count);

        String rawResponse = groqClient.complete(prompt, count);
        List<McqQuestion> parsed = AiQuestionParser.parse(subjectId, difficulty, rawResponse, random);

        List<McqQuestion> stored = questionDao.insertAiQuestions(subjectId, difficulty, parsed);
        int actualCount = stored.size();
        int timeLimitSeconds = actualCount * AppConfig.secondsPerQuestion();

        QuizSetup setup = new QuizSetup(Set.of(subjectId), difficulty, actualCount, cleanTopic);
        QuizSession session = new QuizSession(stored, setup, timeLimitSeconds);

        return new QuizService.PreparedQuiz(session, count, actualCount);
    }

    public int cleanupUnreferencedQuestions() throws DatabaseException {
        return questionDao.deleteUnreferencedAiQuestions();
    }
}
