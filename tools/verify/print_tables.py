import sqlite3

conn = sqlite3.connect(':memory:')
with open('src/main/resources/db/schema.sql', 'r', encoding='utf-8') as f:
    conn.executescript(f.read())
cursor = conn.cursor()
cursor.execute("SELECT name, type FROM sqlite_master WHERE type='table' ORDER BY name;")
for row in cursor.fetchall():
    print(row)
conn.close()

