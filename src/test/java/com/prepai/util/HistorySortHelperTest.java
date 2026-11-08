package com.prepai.util;

import com.prepai.model.AttemptSort;
import com.prepai.model.SortDirection;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HistorySortHelperTest {

    @Test
    void testToggleSameSortFlipsDirection() {
        SortDirection dir1 = HistorySortHelper.toggleOrSelect(AttemptSort.DATE, SortDirection.DESC, AttemptSort.DATE);
        assertEquals(SortDirection.ASC, dir1);

        SortDirection dir2 = HistorySortHelper.toggleOrSelect(AttemptSort.DATE, SortDirection.ASC, AttemptSort.DATE);
        assertEquals(SortDirection.DESC, dir2);
    }

    @Test
    void testSelectNewSortDefaultsToDesc() {
        SortDirection dir = HistorySortHelper.toggleOrSelect(AttemptSort.DATE, SortDirection.ASC, AttemptSort.SCORE);
        assertEquals(SortDirection.DESC, dir);

        SortDirection dirDiff = HistorySortHelper.toggleOrSelect(AttemptSort.DATE, SortDirection.DESC, AttemptSort.DIFFICULTY);
        assertEquals(SortDirection.DESC, dirDiff);
    }
}

