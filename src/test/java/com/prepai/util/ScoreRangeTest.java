package com.prepai.util;

import com.prepai.model.SequencedScorePoint;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoreRangeTest {

    @Test
    void testEmptyList() {
        List<SequencedScorePoint> empty = Collections.emptyList();
        assertTrue(ScoreRange.LAST_10.apply(empty).isEmpty());
        assertTrue(ScoreRange.LAST_30.apply(empty).isEmpty());
        assertTrue(ScoreRange.ALL.apply(empty).isEmpty());
        assertTrue(ScoreRange.findBest(empty).isEmpty());
    }

    @Test
    void testFiveItemsSlice() {
        List<SequencedScorePoint> list = createPoints(5);
        List<SequencedScorePoint> slice10 = ScoreRange.LAST_10.apply(list);
        assertEquals(5, slice10.size());
        assertEquals(1, slice10.get(0).sequenceNumber());
        assertEquals(5, slice10.get(4).sequenceNumber());

        List<SequencedScorePoint> slice30 = ScoreRange.LAST_30.apply(list);
        assertEquals(5, slice30.size());

        List<SequencedScorePoint> sliceAll = ScoreRange.ALL.apply(list);
        assertEquals(5, sliceAll.size());
    }

    @Test
    void testTwentyThreeItemsSlice() {
        List<SequencedScorePoint> list = createPoints(23);

        List<SequencedScorePoint> slice10 = ScoreRange.LAST_10.apply(list);
        assertEquals(10, slice10.size());
        assertEquals(14, slice10.get(0).sequenceNumber());
        assertEquals(23, slice10.get(9).sequenceNumber());

        List<SequencedScorePoint> slice30 = ScoreRange.LAST_30.apply(list);
        assertEquals(23, slice30.size());
        assertEquals(1, slice30.get(0).sequenceNumber());
        assertEquals(23, slice30.get(22).sequenceNumber());

        List<SequencedScorePoint> sliceAll = ScoreRange.ALL.apply(list);
        assertEquals(23, sliceAll.size());
    }

    @Test
    void testOneHundredTwentyItemsSlice() {
        List<SequencedScorePoint> list = createPoints(120);

        List<SequencedScorePoint> slice10 = ScoreRange.LAST_10.apply(list);
        assertEquals(10, slice10.size());
        assertEquals(111, slice10.get(0).sequenceNumber());
        assertEquals(120, slice10.get(9).sequenceNumber());

        List<SequencedScorePoint> slice30 = ScoreRange.LAST_30.apply(list);
        assertEquals(30, slice30.size());
        assertEquals(91, slice30.get(0).sequenceNumber());
        assertEquals(120, slice30.get(29).sequenceNumber());

        List<SequencedScorePoint> sliceAll = ScoreRange.ALL.apply(list);
        assertEquals(120, sliceAll.size());
        assertEquals(1, sliceAll.get(0).sequenceNumber());
        assertEquals(120, sliceAll.get(119).sequenceNumber());
    }

    @Test
    void testFindBestHighestScoreAndTieBreakByMostRecent() {
        List<SequencedScorePoint> points = List.of(
                new SequencedScorePoint(1, 101, "2026-09-01T10:00:00Z", 70.0),
                new SequencedScorePoint(2, 102, "2026-09-02T10:00:00Z", 90.0),
                new SequencedScorePoint(3, 103, "2026-09-03T10:00:00Z", 80.0),
                new SequencedScorePoint(4, 104, "2026-09-04T10:00:00Z", 90.0),
                new SequencedScorePoint(5, 105, "2026-09-05T10:00:00Z", 85.0)
        );

        Optional<SequencedScorePoint> best = ScoreRange.findBest(points);
        assertTrue(best.isPresent());
        assertEquals(4, best.get().sequenceNumber());
        assertEquals(104, best.get().attemptId());
        assertEquals(90.0, best.get().scorePercent(), 0.0001);
    }

    private List<SequencedScorePoint> createPoints(int count) {
        List<SequencedScorePoint> points = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            points.add(new SequencedScorePoint(
                    i,
                    100 + i,
                    "2026-08-" + String.format("%02d", ((i - 1) % 28) + 1) + "T10:00:00Z",
                    50.0 + (i % 50)
            ));
        }
        return points;
    }
}

