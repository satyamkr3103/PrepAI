import sqlite3, glob

conn = sqlite3.connect(':memory:')
with open('src/main/resources/db/schema.sql', 'r', encoding='utf-8') as f:
    conn.executescript(f.read())
for sf in sorted(glob.glob('src/main/resources/db/seed/*.sql')):
    with open(sf, 'r', encoding='utf-8') as f:
        conn.executescript(f.read())

cursor = conn.cursor()

# Check every question in categories 2 through 8
cursor.execute("""
SELECT q.id, c.name, q.difficulty, q.question_text
FROM questions q
JOIN categories c ON c.id = q.category_id
WHERE q.category_id > 1
ORDER BY q.id;
""")

for qid, cat, diff, text in cursor.fetchall():
    # If text contains code symbols
    has_code_syntax = any(s in text for s in ['()', '{}', ';', '==', '!=', '->', '[]', '<', '>'])
    if has_code_syntax:
        print(f"[Q{qid}] ({cat} {diff}): {text}")
conn.close()

