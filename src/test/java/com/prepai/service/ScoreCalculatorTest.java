package com.prepai.service;

import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ScoreCalculatorTest {

    @Test
    public void testFullCorrect() {
        List<AttemptAnswer> answers = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.B, true)
        );
        ScoreCalculator.ScoreResult res = ScoreCalculator.calculate(2, answers);
        assertEquals(2, res.totalQuestions());
        assertEquals(2, res.correctCount());
        assertEquals(0, res.wrongCount());
        assertEquals(0, res.unansweredCount());
        assertEquals(100.0, res.scorePercent(), 0.0001);
    }

    @Test
    public void testUnansweredCountsAsIncorrect() {
        List<AttemptAnswer> answers = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.C, false),
                new AttemptAnswer(0, 0, 3, 3, null, false)
        );
        ScoreCalculator.ScoreResult res = ScoreCalculator.calculate(3, answers);
        assertEquals(3, res.totalQuestions());
        assertEquals(1, res.correctCount());
        assertEquals(1, res.wrongCount());
        assertEquals(1, res.unansweredCount());
        assertEquals(100.0 / 3.0, res.scorePercent(), 0.000001);
    }

    @Test
    public void testCountsAddUpWithMissingListElements() {
        List<AttemptAnswer> answers = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.D, false)
        );
        ScoreCalculator.ScoreResult res = ScoreCalculator.calculate(10, answers);
        assertEquals(10, res.totalQuestions());
        assertEquals(1, res.correctCount());
        assertEquals(1, res.wrongCount());
        assertEquals(8, res.unansweredCount());
        assertEquals(10, res.correctCount() + res.wrongCount() + res.unansweredCount());
        assertEquals(10.0, res.scorePercent(), 0.0001);
    }

    @Test
    public void testNullAnswersList() {
        ScoreCalculator.ScoreResult res = ScoreCalculator.calculate(5, null);
        assertEquals(5, res.totalQuestions());
        assertEquals(0, res.correctCount());
        assertEquals(0, res.wrongCount());
        assertEquals(5, res.unansweredCount());
        assertEquals(0.0, res.scorePercent(), 0.0001);
    }

    @Test
    public void testFullPrecisionScorePercent() {
        List<AttemptAnswer> answers = List.of(
                new AttemptAnswer(0, 0, 1, 1, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 2, 2, AnswerOption.B, true),
                new AttemptAnswer(0, 0, 3, 3, AnswerOption.C, true),
                new AttemptAnswer(0, 0, 4, 4, AnswerOption.D, true),
                new AttemptAnswer(0, 0, 5, 5, AnswerOption.A, true),
                new AttemptAnswer(0, 0, 6, 6, AnswerOption.B, true),
                new AttemptAnswer(0, 0, 7, 7, AnswerOption.C, true)
        );
        ScoreCalculator.ScoreResult res = ScoreCalculator.calculate(23, answers);
        double expected = (7.0 / 23.0) * 100.0;
        assertEquals(expected, res.scorePercent(), 0.000000001);
    }

    @Test
    public void testInvalidTotalQuestions() {
        assertThrows(IllegalArgumentException.class, () -> ScoreCalculator.calculate(0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> ScoreCalculator.calculate(-5, List.of()));
    }
}
