package com.prepai.model;

import java.util.List;
import java.util.OptionalDouble;

public record ResultData(
        AttemptSummary summary,
        int timeLimitSeconds,
        int notAnsweredCount,
        List<PositionResult> questionStatuses,
        OptionalDouble priorAverage
) {
}

