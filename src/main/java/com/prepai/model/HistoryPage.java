package com.prepai.model;

import java.util.List;

public record HistoryPage(
        List<AttemptSummary> rows,
        int totalFiltered,
        int page,
        int pageCount,
        OverallStats overallStats
) {
}

