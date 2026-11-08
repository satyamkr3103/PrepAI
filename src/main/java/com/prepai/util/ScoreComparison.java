package com.prepai.util;

import java.util.Optional;
import java.util.OptionalDouble;

public final class ScoreComparison {

    private ScoreComparison() {
    }

    public static Optional<String> compare(double currentScore, OptionalDouble priorAverage) {
        if (priorAverage == null || priorAverage.isEmpty()) {
            return Optional.empty();
        }
        int currentWhole = (int) Math.round(currentScore);
        int averageWhole = (int) Math.round(priorAverage.getAsDouble());
        int diff = currentWhole - averageWhole;

        if (diff > 0) {
            String pointsWord = (diff == 1) ? Messages.POINT_SINGULAR : Messages.POINTS_PLURAL;
            return Optional.of(diff + " " + pointsWord + " " + Messages.ABOVE_YOUR_AVERAGE + " " + averageWhole + "%");
        } else if (diff < 0) {
            int absDiff = Math.abs(diff);
            String pointsWord = (absDiff == 1) ? Messages.POINT_SINGULAR : Messages.POINTS_PLURAL;
            return Optional.of(absDiff + " " + pointsWord + " " + Messages.BELOW_YOUR_AVERAGE + " " + averageWhole + "%");
        } else {
            return Optional.of(Messages.IN_LINE_WITH_YOUR_AVERAGE + " " + averageWhole + "%");
        }
    }
}

