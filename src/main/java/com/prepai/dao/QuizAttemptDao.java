package com.prepai.dao;

import com.prepai.exception.DatabaseException;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Difficulty;
import com.prepai.model.QuizAttempt;
import com.prepai.model.ReviewItem;
import com.prepai.model.SortDirection;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface QuizAttemptDao {

    int saveAttempt(QuizAttempt attempt, Set<Integer> categoryIds, List<AttemptAnswer> answers)
            throws DatabaseException;

    Optional<QuizAttempt> findById(int id) throws DatabaseException;

    List<AttemptSummary> findPage(int userId, Integer categoryId, Difficulty difficulty,
                                  AttemptSort sort, SortDirection direction, int page, int pageSize)
            throws DatabaseException;

    int countFiltered(int userId, Integer categoryId, Difficulty difficulty) throws DatabaseException;

    List<ReviewItem> findReviewItems(int attemptId) throws DatabaseException;

    List<String> findCategoryNamesByAttemptId(int attemptId) throws DatabaseException;

    Set<Integer> findCategoryIdsByAttemptId(int attemptId) throws DatabaseException;
}

