package com.prepai.util;

import com.prepai.model.AnswerOption;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.ReviewFilter;
import com.prepai.model.ReviewItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReviewNavigatorTest {

    private List<ReviewItem> items;
    private ReviewNavigator navigator;

    @BeforeEach
    void setUp() {
        items = new ArrayList<>();
        items.add(createItem(1, true, AnswerOption.A));
        items.add(createItem(2, false, AnswerOption.B));
        items.add(createItem(3, false, null));
        items.add(createItem(4, true, AnswerOption.C));
        items.add(createItem(5, false, AnswerOption.D));
        navigator = new ReviewNavigator(items);
    }

    private ReviewItem createItem(int pos, boolean isCorrect, AnswerOption selected) {
        McqQuestion q = new McqQuestion(
                pos,
                1,
                Difficulty.MEDIUM,
                "Question " + pos,
                "Opt A",
                "Opt B",
                "Opt C",
                "Opt D",
                AnswerOption.A,
                "Explanation " + pos
        );
        return new ReviewItem(pos, q, selected, isCorrect);
    }

    @Test
    void testCountsPerFilter() {
        assertEquals(5, navigator.getCount(ReviewFilter.ALL));
        assertEquals(2, navigator.getCount(ReviewFilter.CORRECT));
        assertEquals(3, navigator.getCount(ReviewFilter.INCORRECT));
    }

    @Test
    void testFilterAllNavigation() {
        assertEquals(5, navigator.getFilteredCount());
        assertEquals(1, navigator.getCurrentItem().position());
        assertFalse(navigator.hasPrevious());
        assertTrue(navigator.hasNext());

        assertTrue(navigator.next());
        assertEquals(2, navigator.getCurrentItem().position());

        assertTrue(navigator.next());
        assertEquals(3, navigator.getCurrentItem().position());

        assertTrue(navigator.previous());
        assertEquals(2, navigator.getCurrentItem().position());
    }

    @Test
    void testFilterIncorrectMaintainsSelectionIfMatches() {
        navigator.selectPosition(3);
        assertEquals(3, navigator.getCurrentItem().position());

        navigator.setFilter(ReviewFilter.INCORRECT);
        assertEquals(ReviewFilter.INCORRECT, navigator.getCurrentFilter());
        assertEquals(3, navigator.getFilteredCount());
        assertEquals(3, navigator.getCurrentItem().position());
    }

    @Test
    void testFilterIncorrectFallsBackToFirstIfCurrentMissing() {
        navigator.selectPosition(1);
        assertEquals(1, navigator.getCurrentItem().position());

        navigator.setFilter(ReviewFilter.INCORRECT);
        assertEquals(ReviewFilter.INCORRECT, navigator.getCurrentFilter());
        assertEquals(2, navigator.getCurrentItem().position());
    }

    @Test
    void testEmptyFilter() {
        List<ReviewItem> allCorrect = new ArrayList<>();
        allCorrect.add(createItem(1, true, AnswerOption.A));
        ReviewNavigator nav = new ReviewNavigator(allCorrect);

        nav.setFilter(ReviewFilter.INCORRECT);
        assertEquals(0, nav.getFilteredCount());
        assertNull(nav.getCurrentItem());
        assertFalse(nav.hasPrevious());
        assertFalse(nav.hasNext());
        assertFalse(nav.previous());
        assertFalse(nav.next());
    }

    @Test
    void testSelectPositionNotInCurrentFilterSwitchesToAll() {
        navigator.setFilter(ReviewFilter.CORRECT);
        assertEquals(2, navigator.getFilteredCount());

        navigator.selectPosition(2);
        assertEquals(ReviewFilter.ALL, navigator.getCurrentFilter());
        assertEquals(2, navigator.getCurrentItem().position());
    }
}

