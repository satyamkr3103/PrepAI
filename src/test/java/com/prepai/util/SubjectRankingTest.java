package com.prepai.util;

import com.prepai.model.Category;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.SubjectRank;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubjectRankingTest {

    private final List<Category> standardCategories = List.of(
            new Category(1, "Java", 1),
            new Category(2, "OOP", 2),
            new Category(3, "DSA", 3),
            new Category(4, "Algorithms", 4),
            new Category(5, "DBMS", 5),
            new Category(6, "Operating Systems", 6),
            new Category(7, "Computer Networks", 7),
            new Category(8, "Aptitude", 8)
    );

    @Test
    void testConstants() {
        assertEquals(5, SubjectRanking.MIN_ANSWERED_FOR_TAG);
        assertEquals(2, SubjectRanking.MIN_ELIGIBLE_SUBJECTS);
        assertEquals("STRONGEST", SubjectRanking.TAG_STRONGEST);
        assertEquals("NEEDS WORK", SubjectRanking.TAG_NEEDS_WORK);
    }

    @Test
    void testAllUnattemptedSortedBySortOrderWithNoTags() {
        List<SubjectRank> ranked = SubjectRanking.rank(standardCategories, Collections.emptyList());
        assertEquals(8, ranked.size());

        for (int i = 0; i < 8; i++) {
            SubjectRank r = ranked.get(i);
            assertEquals(i + 1, r.sortOrder());
            assertEquals(0, r.answered());
            assertEquals(0, r.correct());
            assertNull(r.tag());
            assertFalse(r.isAttempted());
        }

        assertTrue(SubjectRanking.findStrongest(ranked).isEmpty());
        assertTrue(SubjectRanking.findWeakest(ranked).isEmpty());
    }

    @Test
    void testAccuracyOrderingAndTies() {
        List<CategoryPerformance> perfs = List.of(
                new CategoryPerformance(1, "Java", 10, 8),
                new CategoryPerformance(2, "OOP", 20, 16),
                new CategoryPerformance(3, "DSA", 10, 8),
                new CategoryPerformance(5, "DBMS", 10, 9),
                new CategoryPerformance(7, "Computer Networks", 10, 5)
        );

        List<SubjectRank> ranked = SubjectRanking.rank(standardCategories, perfs);

        assertEquals("DBMS", ranked.get(0).name());
        assertEquals(90.0, ranked.get(0).accuracyPercent(), 0.001);
        assertEquals(SubjectRanking.TAG_STRONGEST, ranked.get(0).tag());

        assertEquals("OOP", ranked.get(1).name());
        assertEquals(80.0, ranked.get(1).accuracyPercent(), 0.001);
        assertEquals(20, ranked.get(1).answered());

        assertEquals("Java", ranked.get(2).name());
        assertEquals(80.0, ranked.get(2).accuracyPercent(), 0.001);
        assertEquals(1, ranked.get(2).sortOrder());

        assertEquals("DSA", ranked.get(3).name());
        assertEquals(80.0, ranked.get(3).accuracyPercent(), 0.001);
        assertEquals(3, ranked.get(3).sortOrder());

        assertEquals("Computer Networks", ranked.get(4).name());
        assertEquals(50.0, ranked.get(4).accuracyPercent(), 0.001);
        assertEquals(SubjectRanking.TAG_NEEDS_WORK, ranked.get(4).tag());

        assertEquals("Algorithms", ranked.get(5).name());
        assertFalse(ranked.get(5).isAttempted());
        assertEquals("Operating Systems", ranked.get(6).name());
        assertFalse(ranked.get(6).isAttempted());
        assertEquals("Aptitude", ranked.get(7).name());
        assertFalse(ranked.get(7).isAttempted());

        Optional<SubjectRank> strongest = SubjectRanking.findStrongest(ranked);
        assertTrue(strongest.isPresent());
        assertEquals("DBMS", strongest.get().name());

        Optional<SubjectRank> weakest = SubjectRanking.findWeakest(ranked);
        assertTrue(weakest.isPresent());
        assertEquals("Computer Networks", weakest.get().name());
    }

    @Test
    void testFewerThanFiveAnswersNotEligibleForTag() {
        List<CategoryPerformance> perfs = List.of(
                new CategoryPerformance(5, "DBMS", 4, 4),
                new CategoryPerformance(1, "Java", 10, 7),
                new CategoryPerformance(4, "Algorithms", 10, 5)
        );

        List<SubjectRank> ranked = SubjectRanking.rank(standardCategories, perfs);

        assertEquals("DBMS", ranked.get(0).name());
        assertEquals(100.0, ranked.get(0).accuracyPercent(), 0.001);
        assertNull(ranked.get(0).tag());

        assertEquals("Java", ranked.get(1).name());
        assertEquals(70.0, ranked.get(1).accuracyPercent(), 0.001);
        assertEquals(SubjectRanking.TAG_STRONGEST, ranked.get(1).tag());

        assertEquals("Algorithms", ranked.get(2).name());
        assertEquals(50.0, ranked.get(2).accuracyPercent(), 0.001);
        assertEquals(SubjectRanking.TAG_NEEDS_WORK, ranked.get(2).tag());
    }

    @Test
    void testFewerThanTwoEligibleGivesNoTags() {
        List<CategoryPerformance> perfs = List.of(
                new CategoryPerformance(1, "Java", 10, 8),
                new CategoryPerformance(2, "OOP", 3, 3)
        );

        List<SubjectRank> ranked = SubjectRanking.rank(standardCategories, perfs);

        for (SubjectRank r : ranked) {
            assertNull(r.tag());
        }
        assertTrue(SubjectRanking.findStrongest(ranked).isEmpty());
        assertTrue(SubjectRanking.findWeakest(ranked).isEmpty());
    }
}

