package com.prepai.util;

import com.prepai.model.Category;
import com.prepai.model.CategoryPerformance;
import com.prepai.model.SubjectRank;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class SubjectRanking {

    public static final int MIN_ANSWERED_FOR_TAG = 5;
    public static final int MIN_ELIGIBLE_SUBJECTS = 2;
    public static final String TAG_STRONGEST = "STRONGEST";
    public static final String TAG_NEEDS_WORK = "NEEDS WORK";

    private SubjectRanking() {
    }

    private static final class MutableSubject {
        private final int categoryId;
        private final String name;
        private final int sortOrder;
        private final int answered;
        private final int correct;
        private final double accuracyPercent;

        private MutableSubject(int categoryId, String name, int sortOrder, int answered, int correct) {
            this.categoryId = categoryId;
            this.name = name;
            this.sortOrder = sortOrder;
            this.answered = answered;
            this.correct = correct;
            this.accuracyPercent = answered > 0 ? (100.0 * correct / answered) : 0.0;
        }
    }

    public static List<SubjectRank> rank(List<Category> allCategories, List<CategoryPerformance> performances) {
        Objects.requireNonNull(allCategories, "allCategories cannot be null");
        Map<Integer, CategoryPerformance> perfMap = new HashMap<>();
        if (performances != null) {
            for (CategoryPerformance cp : performances) {
                if (cp != null) {
                    perfMap.put(cp.categoryId(), cp);
                }
            }
        }

        List<MutableSubject> attempted = new ArrayList<>();
        List<MutableSubject> unattempted = new ArrayList<>();

        for (Category cat : allCategories) {
            CategoryPerformance cp = perfMap.get(cat.getId());
            int answered = cp != null ? cp.answered() : 0;
            int correct = cp != null ? cp.correct() : 0;
            MutableSubject item = new MutableSubject(cat.getId(), cat.getName(), cat.getSortOrder(), answered, correct);
            if (answered > 0) {
                attempted.add(item);
            } else {
                unattempted.add(item);
            }
        }

        attempted.sort((a, b) -> {
            int cmpAcc = Double.compare(b.accuracyPercent, a.accuracyPercent);
            if (cmpAcc != 0) {
                return cmpAcc;
            }
            int cmpAns = Integer.compare(b.answered, a.answered);
            if (cmpAns != 0) {
                return cmpAns;
            }
            return Integer.compare(a.sortOrder, b.sortOrder);
        });

        unattempted.sort((a, b) -> Integer.compare(a.sortOrder, b.sortOrder));

        List<MutableSubject> combined = new ArrayList<>(attempted.size() + unattempted.size());
        combined.addAll(attempted);
        combined.addAll(unattempted);

        List<MutableSubject> eligible = new ArrayList<>();
        for (MutableSubject item : combined) {
            if (item.answered >= MIN_ANSWERED_FOR_TAG) {
                eligible.add(item);
            }
        }

        MutableSubject strongest = null;
        MutableSubject weakest = null;
        if (eligible.size() >= MIN_ELIGIBLE_SUBJECTS) {
            strongest = eligible.get(0);
            weakest = eligible.get(eligible.size() - 1);
        }

        List<SubjectRank> result = new ArrayList<>(combined.size());
        for (MutableSubject item : combined) {
            String tag = null;
            if (item == strongest) {
                tag = TAG_STRONGEST;
            } else if (item == weakest) {
                tag = TAG_NEEDS_WORK;
            }
            result.add(new SubjectRank(
                    item.categoryId,
                    item.name,
                    item.sortOrder,
                    item.answered,
                    item.correct,
                    item.accuracyPercent,
                    tag
            ));
        }

        return result;
    }

    public static Optional<SubjectRank> findStrongest(List<SubjectRank> ranks) {
        if (ranks == null) {
            return Optional.empty();
        }
        for (SubjectRank r : ranks) {
            if (TAG_STRONGEST.equals(r.tag())) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    public static Optional<SubjectRank> findWeakest(List<SubjectRank> ranks) {
        if (ranks == null) {
            return Optional.empty();
        }
        for (SubjectRank r : ranks) {
            if (TAG_NEEDS_WORK.equals(r.tag())) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }
}

