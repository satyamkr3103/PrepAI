import sqlite3

conn = sqlite3.connect(':memory:')
with open('src/main/resources/db/schema.sql', 'r', encoding='utf-8') as f:
    conn.executescript(f.read())
with open('src/main/resources/db/seed/01_java.sql', 'r', encoding='utf-8') as f:
    conn.executescript(f.read())

cursor = conn.cursor()
cursor.execute("SELECT id, difficulty, question_text, correct_option FROM questions WHERE category_id = 1 ORDER BY id;")
for row in cursor.fetchall():
    qid, diff, text, opt = row
    print(f"Q{qid} ({diff}): {text}\n---")
conn.close()

