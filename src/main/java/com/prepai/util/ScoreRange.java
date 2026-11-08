package com.prepai.util;

import com.prepai.model.SequencedScorePoint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public enum ScoreRange {

    LAST_10("Last 10", 10),
    LAST_30("Last 30", 30),
    ALL("All", Integer.MAX_VALUE);

    private final String displayName;
    private final int limit;

    ScoreRange(String displayName, int limit) {
        this.displayName = displayName;
        this.limit = limit;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getLimit() {
        return limit;
    }

    public List<SequencedScorePoint> apply(List<SequencedScorePoint> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        int size = list.size();
        if (size <= limit) {
            return Collections.unmodifiableList(new ArrayList<>(list));
        }
        return Collections.unmodifiableList(new ArrayList<>(list.subList(size - limit, size)));
    }

    public static Optional<SequencedScorePoint> findBest(List<SequencedScorePoint> slice) {
        if (slice == null || slice.isEmpty()) {
            return Optional.empty();
        }
        SequencedScorePoint best = null;
        double maxScore = -1.0;
        for (SequencedScorePoint pt : slice) {
            if (pt != null && pt.scorePercent() >= maxScore) {
                maxScore = pt.scorePercent();
                best = pt;
            }
        }
        return Optional.ofNullable(best);
    }
}

