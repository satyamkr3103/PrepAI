package com.prepai.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizSessionTest {

    private List<McqQuestion> sampleQuestions;
    private QuizSetup setup;
    private QuizSession session;

    @BeforeEach
    void setUp() {
        sampleQuestions = List.of(
                new McqQuestion(1, 1, Difficulty.EASY, "Q1", "A1", "B1", "C1", "D1", AnswerOption.A, "Exp1"),
                new McqQuestion(2, 1, Difficulty.EASY, "Q2", "A2", "B2", "C2", "D2", AnswerOption.B, "Exp2"),
                new McqQuestion(3, 1, Difficulty.EASY, "Q3", "A3", "B3", "C3", "D3", AnswerOption.C, "Exp3"),
                new McqQuestion(4, 1, Difficulty.EASY, "Q4", "A4", "B4", "C4", "D4", AnswerOption.D, "Exp4"),
                new McqQuestion(5, 1, Difficulty.EASY, "Q5", "A5", "B5", "C5", "D5", AnswerOption.A, "Exp5")
        );
        setup = new QuizSetup(Set.of(1), Difficulty.EASY, 5);
        session = new QuizSession(sampleQuestions, setup, 375);
    }

    @Test
    void testInitialState() {
        assertEquals(5, session.getTotalQuestions());
        assertEquals(375, session.getTimeLimitSeconds());
        assertEquals(0, session.getCurrentIndex());
        assertEquals(1, session.getCurrentQuestion().getId());
        assertTrue(session.isFirst());
        assertFalse(session.isLast());
        assertEquals(0, session.answeredCount());
        assertEquals(List.of(1, 2, 3, 4, 5), session.unansweredPositions());
    }

    @Test
    void testNavigationBounds() {
        session.previous();
        assertEquals(0, session.getCurrentIndex());

        session.next();
        assertEquals(1, session.getCurrentIndex());

        session.goTo(4);
        assertEquals(4, session.getCurrentIndex());
        assertTrue(session.isLast());

        session.next();
        assertEquals(4, session.getCurrentIndex());

        session.goTo(10);
        assertEquals(4, session.getCurrentIndex());

        session.goTo(-2);
        assertEquals(4, session.getCurrentIndex());
    }

    @Test
    void testSelectionAndClear() {
        session.select(1, AnswerOption.A);
        session.select(3, AnswerOption.C);

        assertEquals(AnswerOption.A, session.getSelectedAnswer(1));
        assertEquals(AnswerOption.C, session.getSelectedAnswer(3));
        assertNull(session.getSelectedAnswer(2));
        assertTrue(session.isAnswered(1));
        assertFalse(session.isAnswered(2));
        assertEquals(2, session.answeredCount());
        assertEquals(List.of(2, 4, 5), session.unansweredPositions());

        session.clear(1);
        assertNull(session.getSelectedAnswer(1));
        assertFalse(session.isAnswered(1));
        assertEquals(1, session.answeredCount());
        assertEquals(List.of(1, 2, 4, 5), session.unansweredPositions());
    }

    @Test
    void testSnapshotImmutability() {
        session.select(1, AnswerOption.A);
        Map<Integer, AnswerOption> snap = session.getAnswersSnapshot();
        assertEquals(1, snap.size());
        assertEquals(AnswerOption.A, snap.get(1));

        assertThrows(UnsupportedOperationException.class, () -> snap.put(2, AnswerOption.B));

        session.select(2, AnswerOption.B);
        assertEquals(1, snap.size());
        assertEquals(2, session.getAnswersSnapshot().size());
    }

    @Test
    void testInvalidPositionBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> session.select(0, AnswerOption.A));
        assertThrows(IndexOutOfBoundsException.class, () -> session.select(6, AnswerOption.A));
        assertThrows(IndexOutOfBoundsException.class, () -> session.clear(0));
    }
}

