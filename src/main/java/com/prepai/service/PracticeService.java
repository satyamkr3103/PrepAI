package com.prepai.service;

import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.CategoryDao;
import com.prepai.exception.DatabaseException;
import com.prepai.model.Category;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.Difficulty;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PracticeService {

    public record PracticeCategoryItem(
            int id,
            String name,
            int sortOrder,
            Map<Difficulty, Integer> questionCounts,
            int answered,
            int correct
    ) {
        public int getCountFor(Difficulty difficulty) {
            return questionCounts != null ? questionCounts.getOrDefault(difficulty, 0) : 0;
        }

        public boolean isAttempted() {
            return answered > 0;
        }

        public double getAccuracyPercent() {
            if (answered <= 0) {
                return 0.0;
            }
            return ((double) correct / (double) answered) * 100.0;
        }
    }

    private final CategoryDao categoryDao;
    private final AnalyticsDao analyticsDao;

    public PracticeService(CategoryDao categoryDao, AnalyticsDao analyticsDao) {
        this.categoryDao = Objects.requireNonNull(categoryDao, "CategoryDao cannot be null");
        this.analyticsDao = Objects.requireNonNull(analyticsDao, "AnalyticsDao cannot be null");
    }

    public List<PracticeCategoryItem> loadPractice(int userId) throws DatabaseException {
        List<Category> categories = categoryDao.findAll();
        Map<Integer, Map<Difficulty, Integer>> countsByCat = categoryDao.questionCountsByCategoryAndDifficulty();
        List<CategoryPerformance> perfs = analyticsDao.categoryPerformance(userId);

        Map<Integer, CategoryPerformance> perfMap = new HashMap<>();
        for (CategoryPerformance cp : perfs) {
            perfMap.put(cp.categoryId(), cp);
        }

        List<PracticeCategoryItem> items = new ArrayList<>(categories.size());
        for (Category cat : categories) {
            Map<Difficulty, Integer> diffCounts = countsByCat.getOrDefault(cat.getId(), new EnumMap<>(Difficulty.class));
            CategoryPerformance cp = perfMap.get(cat.getId());
            int ans = (cp != null) ? cp.answered() : 0;
            int cor = (cp != null) ? cp.correct() : 0;

            items.add(new PracticeCategoryItem(
                    cat.getId(),
                    cat.getName(),
                    cat.getSortOrder(),
                    diffCounts,
                    ans,
                    cor
            ));
        }

        return items;
    }
}

