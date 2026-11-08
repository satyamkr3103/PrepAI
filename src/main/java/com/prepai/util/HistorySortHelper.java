package com.prepai.util;

import com.prepai.model.AttemptSort;
import com.prepai.model.SortDirection;

public final class HistorySortHelper {

    private HistorySortHelper() {
    }

    public static SortDirection toggleOrSelect(AttemptSort currentSort, SortDirection currentDir, AttemptSort newSort) {
        if (currentSort == newSort) {
            return (currentDir == SortDirection.ASC) ? SortDirection.DESC : SortDirection.ASC;
        }
        return SortDirection.DESC;
    }
}

