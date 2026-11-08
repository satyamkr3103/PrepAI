import sqlite3, glob

conn = sqlite3.connect(':memory:')
with open('src/main/resources/db/schema.sql', 'r', encoding='utf-8') as f:
    conn.executescript(f.read())
for sf in sorted(glob.glob('src/main/resources/db/seed/*.sql')):
    with open(sf, 'r', encoding='utf-8') as f:
        conn.executescript(f.read())

cursor = conn.cursor()

# Get candidate questions
cursor.execute("""
SELECT q.id, c.name, q.difficulty, q.question_text, q.correct_option, q.explanation
FROM questions q
JOIN categories c ON c.id = q.category_id
WHERE q.question_text LIKE '%System.out%'
   OR q.question_text LIKE '%class %'
   OR q.question_text LIKE '%public %'
   OR q.question_text LIKE '%void %'
   OR q.question_text LIKE '%for(%'
   OR q.question_text LIKE '%while(%'
   OR q.question_text LIKE '%int %'
   OR q.question_text LIKE '%SELECT %'
   OR q.question_text LIKE '%;%'
   OR q.question_text LIKE '%->%'
   OR q.question_text LIKE '%==%'
   OR q.question_text LIKE '%!=%'
ORDER BY q.id;
""")

for row in cursor.fetchall():
    qid, cat, diff, text, opt, exp = row
    is_fenced = "```" in text
    print(f"\n[Q{qid}] ({cat} - {diff}) Fenced: {is_fenced}")
    print(text)
conn.close()

