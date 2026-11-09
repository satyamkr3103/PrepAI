# PrepAI Database Specification & Schema Design

This document details the relational database schema of PrepAI (SQLite 3.x), designed for academic evaluation, performance analytics, and viva presentation.

## 1. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o{ QUIZ_ATTEMPTS : "takes"
    USERS ||--o| USER_PREFERENCES : "has"
    CATEGORIES ||--o{ QUESTIONS : "contains"
    CATEGORIES ||--o{ QUIZ_ATTEMPT_CATEGORIES : "included_in"
    QUIZ_ATTEMPTS ||--o{ QUIZ_ATTEMPT_CATEGORIES : "spans"
    QUIZ_ATTEMPTS ||--o{ ATTEMPT_ANSWERS : "records"
    QUESTIONS ||--o{ ATTEMPT_ANSWERS : "referenced_in"

    USERS {
        int id PK "INTEGER AUTOINCREMENT"
        string full_name "TEXT NOT NULL"
        string email "TEXT NOT NULL UNIQUE (NOCASE)"
        string password_hash "TEXT NOT NULL (PBKDF2-HMAC-SHA256)"
        string created_at "TEXT NOT NULL (ISO-8601 UTC)"
    }

    CATEGORIES {
        int id PK "INTEGER AUTOINCREMENT"
        string name "TEXT NOT NULL UNIQUE"
        int sort_order "INTEGER NOT NULL"
    }

    QUESTIONS {
        int id PK "INTEGER AUTOINCREMENT"
        int category_id FK "REFERENCES categories(id)"
        string difficulty "TEXT NOT NULL ('EASY','MEDIUM','HARD')"
        string question_text "TEXT NOT NULL"
        string option_a "TEXT NOT NULL"
        string option_b "TEXT NOT NULL"
        string option_c "TEXT NOT NULL"
        string option_d "TEXT NOT NULL"
        string correct_option "TEXT NOT NULL ('A','B','C','D')"
        string explanation "TEXT NOT NULL"
        string source "TEXT NOT NULL DEFAULT 'BANK' ('BANK','AI')"
    }

    QUIZ_ATTEMPTS {
        int id PK "INTEGER AUTOINCREMENT"
        int user_id FK "REFERENCES users(id)"
        string difficulty "TEXT NOT NULL ('EASY','MEDIUM','HARD')"
        int question_count "INTEGER NOT NULL"
        int time_limit_seconds "INTEGER NOT NULL"
        int time_taken_seconds "INTEGER NOT NULL"
        int correct_count "INTEGER NOT NULL"
        int wrong_count "INTEGER NOT NULL"
        int unanswered_count "INTEGER NOT NULL"
        real score_percent "REAL NOT NULL (exact percentage)"
        int auto_submitted "INTEGER NOT NULL (0 or 1)"
        string submitted_at "TEXT NOT NULL (ISO-8601 UTC)"
        string topic "TEXT NULL"
    }

    QUIZ_ATTEMPT_CATEGORIES {
        int attempt_id PK_FK "REFERENCES quiz_attempts(id)"
        int category_id PK_FK "REFERENCES categories(id)"
    }

    ATTEMPT_ANSWERS {
        int id PK "INTEGER AUTOINCREMENT"
        int attempt_id FK "REFERENCES quiz_attempts(id)"
        int question_id FK "REFERENCES questions(id)"
        int position "INTEGER NOT NULL (1-indexed order)"
        string selected_option "TEXT ('A','B','C','D' or NULL)"
        int is_correct "INTEGER NOT NULL (0 or 1)"
    }

    USER_PREFERENCES {
        int user_id PK_FK "REFERENCES users(id)"
        string theme "TEXT NOT NULL ('LIGHT' or 'DARK')"
    }
```

## 2. Table Catalog & Design Rationale

### `users`
Stores student accounts. Email uniqueness is case-insensitive via SQLite `COLLATE NOCASE`. Passwords are salted and hashed using standard PBKDF2WithHmacSHA256. Timestamps follow ISO-8601 UTC format.

### `categories`
Defines the 8 technical preparation tracks with an explicit `sort_order` constraint (1: Java, 2: OOP, 3: DSA, 4: Algorithms, 5: DBMS, 6: Operating Systems, 7: Computer Networks, 8: Aptitude).

### `questions`
Contains the static question bank. Every question is tied to a category and difficulty level (`EASY`, `MEDIUM`, `HARD`), with four non-null options (A, B, C, D) and a detailed educational explanation.

### `quiz_attempts`
Records completed assessment sessions. Maintains a database integrity check: `correct_count + wrong_count + unanswered_count = question_count`. Score percentage is stored as an unrounded `REAL` to avoid loss of precision.

### `quiz_attempt_categories`
Join table connecting attempts to one or more selected subject tracks. Replaces fragile string concatenation (`subjects_label`) with a normalized relational mapping.

### `attempt_answers`
Stores the detailed question-by-question audit trail for each attempt. If a question was skipped or unanswered when the timer expired, `selected_option` is `NULL` and `is_correct` is 0.

### `user_preferences`
Key-value preferences for each user (such as active UI theme: `LIGHT` or `DARK`).

## 3. Schema Versioning & Migrations (v2)

- **Version 1**: Initial baseline release with static question bank.
- **Version 2**: Adds AI question generation and topic metadata.
  - `questions.source`: `TEXT NOT NULL DEFAULT 'BANK' CHECK (source IN ('BANK', 'AI'))` isolates bank questions from generated AI questions.
  - `quiz_attempts.topic`: `TEXT NULL` records custom student study topics.
  - Automatic migration: Existing v1 databases are upgraded via `ALTER TABLE` in `DatabaseManager.initialize()` inside a transaction and stamped with `PRAGMA user_version = 2`.

## 3. Performance Indexes

1. `idx_questions_category_difficulty`: Speeds up quiz generation queries that filter by category set and target difficulty.
2. `idx_quiz_attempts_user_submitted`: Supports user analytics, recent history filtering, and score progression graphs.
3. `idx_attempt_answers_attempt_id`: Accelerates the quiz review screen and answer comparison lookups.
4. `idx_attempt_answers_question_id`: Supports aggregate category accuracy and difficulty calibration queries.

## 4. Key DAO Queries Added in Phase 5B

### Stable History Pagination (`SqliteQuizAttemptDao.findPage`)
```sql
SELECT qa.id, qa.user_id, qa.difficulty, qa.question_count, qa.time_limit_seconds,
       qa.time_taken_seconds, qa.score_percent, qa.correct_count, qa.wrong_count,
       qa.auto_submitted, qa.created_at, qa.submitted_at
FROM quiz_attempts qa
WHERE qa.user_id = ?
  [AND EXISTS (SELECT 1 FROM quiz_attempt_categories qac WHERE qac.attempt_id = qa.id AND qac.category_id = ?)]
  [AND qa.difficulty = ?]
ORDER BY
  [CASE qa.difficulty WHEN 'EASY' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'HARD' THEN 3 END [ASC|DESC] | qa.submitted_at | qa.score_percent | qa.correct_count | qa.time_taken_seconds],
  qa.submitted_at DESC, qa.id DESC
LIMIT ? OFFSET ?
```

### Prior Average Score Calculation (`SqliteAnalyticsDao.averageScoreExcluding`)
Strictly excludes all attempts at or after the target attempt's timestamp (and tie-breaking id):
```sql
SELECT AVG(qa.score_percent)
FROM quiz_attempts cur
JOIN quiz_attempts qa ON qa.user_id = cur.user_id
  AND (qa.submitted_at < cur.submitted_at OR (qa.submitted_at = cur.submitted_at AND qa.id < cur.id))
WHERE cur.id = ? AND cur.user_id = ?
```

### Categories per Attempt (`SqliteQuizAttemptDao.findCategoryNamesByAttemptId`)
```sql
SELECT c.name
FROM categories c
JOIN quiz_attempt_categories qac ON c.id = qac.category_id
WHERE qac.attempt_id = ?
ORDER BY c.sort_order ASC
```

## 7. Seed Changes and Existing Databases

When `DatabaseManager.initialize()` executes on application startup or test setup, it checks whether the `questions` table already contains records:
```java
int questionCount = countRows(conn, "questions");
if (questionCount == 0) {
    for (String seedFile : SEED_FILES) {
        executeScript(conn, seedFile);
    }
}
```
If `questionCount > 0`, the seed execution loop is skipped entirely to protect user data and maintain database idempotency. Consequently, an existing database file does NOT pick up modified seed questions or newly edited SQL seed files. To load modified seed questions, the existing database file must be removed or a fresh database path specified. In accordance with system architecture guidelines, no schema or data migration tooling is introduced.

### Empirical Verification Output (`tools/verify/experiment_seed_update.py`)

```
=== INITIAL STATE (From pre-change seed at 4ba3d33) ===
Row ID: 11
Stored question_text:
What is printed by the expression: System.out.println(10 + 20 + "PrepAI" + 10 + 20);?

DatabaseManager check: countRows(conn, 'questions') = 240
count > 0 -> runSeedScripts SKIPPED (DatabaseManager preserves existing DB)

=== AFTER INITIALIZATION WITH NEW SEED ON EXISTING DB ===
Row ID: 11
Stored question_text:
What is printed by the expression: System.out.println(10 + 20 + "PrepAI" + 10 + 20);?

VERDICT: Existing database remains untouched. Stored text has NOT been updated to fenced markdown.
```


