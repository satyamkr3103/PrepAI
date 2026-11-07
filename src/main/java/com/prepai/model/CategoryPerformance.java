package com.prepai.model;

public record CategoryPerformance(
        int categoryId,
        String name,
        int answered,
        int correct
) {
    public double getAccuracyPercent() {
        if (answered <= 0) {
            return 0.0;
        }
        return (double) correct / answered * 100.0;
    }
}

