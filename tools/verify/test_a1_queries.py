import sqlite3

conn = sqlite3.connect(':memory:')
with open('src/main/resources/db/schema.sql', 'r', encoding='utf-8') as f:
    conn.executescript(f.read())

cursor = conn.cursor()
# Insert user
cursor.execute("INSERT INTO users (id, full_name, email, password_hash, created_at) VALUES (1, 'Test', 't@e.com', 'h', '2026-11-08T00:00:00Z')")
# Insert dummy question
cursor.execute("INSERT INTO questions (id, category_id, difficulty, question_text, option_a, option_b, option_c, option_d, correct_option, explanation) VALUES (1, 1, 'EASY', 'q', 'a', 'b', 'c', 'd', 'A', 'e')")

# Attempt A: 10 questions all answered, 100%
cursor.execute("INSERT INTO quiz_attempts (id, user_id, difficulty, question_count, time_limit_seconds, time_taken_seconds, correct_count, wrong_count, unanswered_count, score_percent, auto_submitted, submitted_at) VALUES (1, 1, 'EASY', 10, 600, 300, 10, 0, 0, 100.0, 0, '2026-11-08T01:00:00Z')")
for i in range(1, 11):
    cursor.execute("INSERT INTO attempt_answers (attempt_id, question_id, position, selected_option, is_correct) VALUES (1, 1, ?, 'A', 1)", (i,))

# Attempt B: 30 questions all answered, 0%
cursor.execute("INSERT INTO quiz_attempts (id, user_id, difficulty, question_count, time_limit_seconds, time_taken_seconds, correct_count, wrong_count, unanswered_count, score_percent, auto_submitted, submitted_at) VALUES (2, 1, 'MEDIUM', 30, 1800, 900, 0, 30, 0, 0.0, 0, '2026-11-08T02:00:00Z')")
for i in range(1, 31):
    cursor.execute("INSERT INTO attempt_answers (attempt_id, question_id, position, selected_option, is_correct) VALUES (2, 1, ?, 'B', 0)", (i,))

# Attempt C: 20 questions, all unanswered, 0%
cursor.execute("INSERT INTO quiz_attempts (id, user_id, difficulty, question_count, time_limit_seconds, time_taken_seconds, correct_count, wrong_count, unanswered_count, score_percent, auto_submitted, submitted_at) VALUES (3, 1, 'HARD', 20, 1200, 1200, 0, 0, 20, 0.0, 1, '2026-11-08T03:00:00Z')")
for i in range(1, 21):
    cursor.execute("INSERT INTO attempt_answers (attempt_id, question_id, position, selected_option, is_correct) VALUES (3, 1, ?, NULL, 0)", (i,))

# Buggy query from memory:
buggy_sql = """
SELECT COUNT(DISTINCT qaa.attempt_id) AS quizzes_taken,
       COUNT(qaa.id) AS questions_attempted,
       COALESCE(AVG(qa.score_percent), 0.0) AS average_score,
       COALESCE(MAX(qa.score_percent), 0.0) AS best_score
FROM quiz_attempts qa
LEFT JOIN attempt_answers qaa ON qa.id = qaa.attempt_id AND qaa.selected_option IS NOT NULL
WHERE qa.user_id = 1
"""
cursor.execute(buggy_sql)
print("BUGGY:", cursor.fetchone())

# Correct query:
correct_sql = """
SELECT COUNT(*) AS total_attempts,
       (SELECT COUNT(*) FROM attempt_answers aa JOIN quiz_attempts qa ON qa.id = aa.attempt_id WHERE qa.user_id = 1 AND aa.selected_option IS NOT NULL) AS total_answered,
       COALESCE(AVG(score_percent), 0.0) AS avg_score,
       COALESCE(MAX(score_percent), 0.0) AS max_score
FROM quiz_attempts WHERE user_id = 1
"""
cursor.execute(correct_sql)
print("CORRECT:", cursor.fetchone())
conn.close()

