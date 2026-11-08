package com.prepai.model;

public record HistoryQuery(
        Integer categoryId,
        Difficulty difficulty,
        AttemptSort sort,
        SortDirection direction,
        int page,
        int pageSize
) {
    public HistoryQuery {
        if (pageSize <= 0) {
            pageSize = 12;
        }
        if (page <= 0) {
            page = 1;
        }
        if (sort == null) {
            sort = AttemptSort.DATE;
        }
        if (direction == null) {
            direction = SortDirection.DESC;
        }
    }
}

