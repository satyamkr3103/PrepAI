package com.prepai.model;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

public record AnalyticsData(
        OverallStats overallStats,
        List<SequencedScorePoint> scorePoints,
        OptionalDouble allTimeAverage,
        List<SubjectRank> rankedSubjects,
        Optional<SubjectRank> strongest,
        Optional<SubjectRank> weakest
) {
}

