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
Stores student accounts. Email uniqueness is case-insensitive via SQLite `COLLATE NOCASE`. Passwords will be salted and hashed using standard PBKDF2WithHmacSHA256. Timestamps follow ISO-8601 UTC format.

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

## 3. Performance Indexes

1. `idx_questions_category_difficulty`: Speeds up quiz generation queries that filter by category set and target difficulty.
2. `idx_quiz_attempts_user_submitted`: Supports user analytics, recent history filtering, and score progression graphs.
3. `idx_attempt_answers_attempt_id`: Accelerates the quiz review screen and answer comparison lookups.
4. `idx_attempt_answers_question_id`: Supports aggregate category accuracy and difficulty calibration queries.

