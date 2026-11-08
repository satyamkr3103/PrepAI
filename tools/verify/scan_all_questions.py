import sqlite3, glob, os, re

conn = sqlite3.connect(':memory:')
with open('src/main/resources/db/schema.sql', 'r', encoding='utf-8') as f:
    conn.executescript(f.read())

seed_files = sorted(glob.glob('src/main/resources/db/seed/*.sql'))
for sf in seed_files:
    with open(sf, 'r', encoding='utf-8') as f:
        conn.executescript(f.read())

cursor = conn.cursor()

# Get all categories
cursor.execute("SELECT id, name FROM categories ORDER BY id;")
categories = {row[0]: row[1] for row in cursor.fetchall()}

# Check questions per category
# Patterns for code candidates
code_patterns = [
    r'System\.out', r'SELECT\s+', r'UPDATE\s+', r'INSERT\s+INTO', r'DELETE\s+FROM',
    r'for\s*\(', r'while\s*\(', r'if\s*\(', r'class\s+[A-Za-z0-9_]+',
    r'public\s+static\s+void', r'void\s+[a-z0-9_]+\s*\(', r';\s*$', r';\s*\n',
    r'int\s+[a-z0-9_]+\s*=', r'char\s+[a-z0-9_]+', r'sizeof\(', r'->',
    r'==', r'!=', r'<<', r'>>', r'\{.*\}'
]
combined_pat = re.compile('|'.join(code_patterns), re.IGNORECASE)

print("="*80)
print(f"{'Category':<25} | {'Total Qs':<8} | {'Fenced (```)':<12} | {'Inline (`...`)':<14} | {'Candidates':<10}")
print("="*80)

for cat_id, cat_name in categories.items():
    cursor.execute("SELECT id, difficulty, question_text, explanation FROM questions WHERE category_id = ? ORDER BY id;", (cat_id,))
    rows = cursor.fetchall()
    
    fenced_count = 0
    inline_count = 0
    candidate_list = []
    
    for qid, diff, qtext, expl in rows:
        has_fence = "```" in qtext
        has_inline = ("`" in qtext) and not has_fence
        
        if has_fence:
            fenced_count += 1
        elif has_inline:
            inline_count += 1
            if combined_pat.search(qtext):
                candidate_list.append((qid, diff, qtext))
        else:
            if combined_pat.search(qtext):
                candidate_list.append((qid, diff, qtext))
                
    print(f"{cat_name:<25} | {len(rows):<8} | {fenced_count:<12} | {inline_count:<14} | {len(candidate_list):<10}")

conn.close()

