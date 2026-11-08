import sqlite3
import glob
import os

conn = sqlite3.connect(':memory:')
with open('src/main/resources/db/schema.sql', encoding='utf-8') as f:
    conn.executescript(f.read())

for sf in sorted(glob.glob('src/main/resources/db/seed/*.sql')):
    with open(sf, encoding='utf-8') as f:
        conn.executescript(f.read())

print("=== FENCED CODE QUESTIONS ===")
c = conn.cursor()
for row in c.execute("SELECT id, category_id, difficulty, question_text FROM questions WHERE question_text LIKE '%```%'"):
    print(f"ID: {row[0]}, Category: {row[1]}, Diff: {row[2]}")
    print(row[3][:100].replace('\n', ' '))
    print("-" * 50)

print("\n=== TOTAL QUESTIONS ===")
print("Total rows in questions:", c.execute("SELECT count(*) FROM questions").fetchone()[0])

