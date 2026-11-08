# SQLite DAO SQL Reference

This document is automatically extracted by `tools/verify/extract_sql.py` directly from the SQLite DAO source files.

## SqliteAnalyticsDao
*Source: `src/main/java/com/prepai/dao/sqlite/SqliteAnalyticsDao.java`*

### `SqliteAnalyticsDao.overallStats`
```sql
SELECT COUNT(*) AS total_attempts, (SELECT COUNT(*) FROM attempt_answers aa JOIN quiz_attempts qa ON qa.id = aa.attempt_id WHERE qa.user_id = ? AND aa.selected_option IS NOT NULL) AS total_answered, COALESCE(AVG(score_percent), 0.0) AS avg_score, COALESCE(MAX(score_percent), 0.0) AS max_score FROM quiz_attempts WHERE user_id = ?
```

### `SqliteAnalyticsDao.averageScoreExcluding`
```sql
SELECT COUNT(qa.id), AVG(qa.score_percent) FROM quiz_attempts cur JOIN quiz_attempts qa ON qa.user_id = cur.user_id AND (qa.submitted_at < cur.submitted_at OR (qa.submitted_at = cur.submitted_at AND qa.id < cur.id)) WHERE cur.id = ? AND cur.user_id = ?
```

### `SqliteAnalyticsDao.recentScores`
```sql
SELECT id, submitted_at, score_percent FROM (SELECT id, submitted_at, score_percent FROM quiz_attempts WHERE user_id = ? ORDER BY submitted_at DESC, id DESC LIMIT ?) ORDER BY submitted_at ASC, id ASC
```

### `SqliteAnalyticsDao.allScores`
```sql
SELECT id, submitted_at, score_percent FROM quiz_attempts WHERE user_id = ? ORDER BY submitted_at ASC, id ASC
```

### `SqliteAnalyticsDao.categoryPerformance`
```sql
SELECT c.id, c.name, COUNT(CASE WHEN aa.selected_option IS NOT NULL THEN 1 END) AS answered, COUNT(CASE WHEN aa.is_correct = 1 THEN 1 END) AS correct FROM categories c LEFT JOIN questions q ON q.category_id = c.id LEFT JOIN attempt_answers aa ON aa.question_id = q.id AND aa.attempt_id IN (SELECT id FROM quiz_attempts WHERE user_id = ?) GROUP BY c.id, c.name, c.sort_order ORDER BY c.sort_order ASC
```

### `SqliteAnalyticsDao.questionsAnsweredSince`
```sql
SELECT COUNT(*) FROM attempt_answers aa JOIN quiz_attempts qa ON qa.id = aa.attempt_id WHERE qa.user_id = ? AND qa.submitted_at >= ? AND aa.selected_option IS NOT NULL
```

## SqliteQuizAttemptDao
*Source: `src/main/java/com/prepai/dao/sqlite/SqliteQuizAttemptDao.java`*

### `SqliteQuizAttemptDao.saveAttempt`
```sql
INSERT INTO quiz_attempts (user_id, difficulty, question_count, time_limit_seconds, time_taken_seconds, correct_count, wrong_count, unanswered_count, score_percent, auto_submitted, submitted_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
```

### `SqliteQuizAttemptDao.saveAttempt`
```sql
INSERT INTO quiz_attempt_categories (attempt_id, category_id) VALUES (?, ?)
```

### `SqliteQuizAttemptDao.saveAttempt`
```sql
INSERT INTO attempt_answers (attempt_id, question_id, position, selected_option, is_correct) VALUES (?, ?, ?, ?, ?)
```

### `SqliteQuizAttemptDao.findById`
```sql
SELECT id, user_id, difficulty, question_count, time_limit_seconds, time_taken_seconds, correct_count, wrong_count, unanswered_count, score_percent, auto_submitted, submitted_at FROM quiz_attempts WHERE id = ?
```

### `SqliteQuizAttemptDao.findPage`
```sql
SELECT qa.id, qa.submitted_at, qa.difficulty, qa.correct_count, qa.question_count, qa.score_percent, qa.time_taken_seconds, qa.auto_submitted FROM quiz_attempts qa WHERE qa.user_id = ?
```

### `SqliteQuizAttemptDao.findPage`
```sql
AND EXISTS (SELECT 1 FROM quiz_attempt_categories qac WHERE qac.attempt_id = qa.id AND qac.category_id = ?)
```

### `SqliteQuizAttemptDao.countFiltered`
```sql
SELECT COUNT(*) FROM quiz_attempts qa WHERE qa.user_id = ?
```

### `SqliteQuizAttemptDao.countFiltered`
```sql
AND EXISTS (SELECT 1 FROM quiz_attempt_categories qac WHERE qac.attempt_id = qa.id AND qac.category_id = ?)
```

### `SqliteQuizAttemptDao.findReviewItems`
```sql
SELECT aa.position, aa.selected_option, aa.is_correct, q.id AS q_id, q.category_id, q.difficulty, q.question_text, q.option_a, q.option_b, q.option_c, q.option_d, q.correct_option, q.explanation FROM attempt_answers aa JOIN questions q ON aa.question_id = q.id WHERE aa.attempt_id = ? ORDER BY aa.position ASC
```

### `SqliteQuizAttemptDao.findCategoryIdsByAttemptId`
```sql
SELECT category_id FROM quiz_attempt_categories WHERE attempt_id = ?
```

### `SqliteQuizAttemptDao.findCategoryIdsByAttemptId`
```sql
SELECT c.name FROM quiz_attempt_categories qac JOIN categories c ON qac.category_id = c.id WHERE qac.attempt_id = ? ORDER BY c.sort_order ASC
```

## SqliteCategoryDao
*Source: `src/main/java/com/prepai/dao/sqlite/SqliteCategoryDao.java`*

### `SqliteCategoryDao.findAll`
```sql
SELECT id, name, sort_order FROM categories ORDER BY sort_order ASC
```

### `SqliteCategoryDao.questionCountsByCategoryAndDifficulty`
```sql
SELECT category_id, difficulty, COUNT(*) AS cnt FROM questions GROUP BY category_id, difficulty
```

## SqliteQuestionDao
*Source: `src/main/java/com/prepai/dao/sqlite/SqliteQuestionDao.java`*

### `SqliteQuestionDao.findByCategoriesAndDifficulty`
```sql
SELECT id, category_id, difficulty, question_text, option_a, option_b, option_c, option_d, correct_option, explanation FROM questions WHERE category_id IN () AND difficulty = ?
```

### `SqliteQuestionDao.countAvailable`
```sql
SELECT COUNT(*) FROM questions WHERE category_id IN () AND difficulty = ?
```

## SqliteUserDao
*Source: `src/main/java/com/prepai/dao/sqlite/SqliteUserDao.java`*

### `SqliteUserDao.insert`
```sql
INSERT INTO users (full_name, email, password_hash, created_at) VALUES (?, ?, ?, ?)
```

### `SqliteUserDao.findByEmail`
```sql
SELECT id, full_name, email, password_hash, created_at FROM users WHERE email = ? COLLATE NOCASE
```

### `SqliteUserDao.findById`
```sql
SELECT id, full_name, email, password_hash, created_at FROM users WHERE id = ?
```

### `SqliteUserDao.emailExists`
```sql
SELECT 1 FROM users WHERE email = ? COLLATE NOCASE LIMIT 1
```

## SqliteUserPreferenceDao
*Source: `src/main/java/com/prepai/dao/sqlite/SqliteUserPreferenceDao.java`*

### `SqliteUserPreferenceDao.getTheme`
```sql
SELECT theme FROM user_preferences WHERE user_id = ?
```

### `SqliteUserPreferenceDao.saveTheme`
```sql
INSERT INTO user_preferences (user_id, theme) VALUES (?, ?) ON CONFLICT(user_id) DO UPDATE SET theme = excluded.theme
```

