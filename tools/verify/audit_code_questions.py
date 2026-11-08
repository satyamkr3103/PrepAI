import os, glob, re

seed_files = sorted(glob.glob('src/main/resources/db/seed/*.sql'))

patterns = [
    r'System\.out', r'class\s+[A-Z]', r'public\s+void', r'void\s+main',
    r'for\s*\(', r'while\s*\(', r'if\s*\(', r'int\s+[a-z]', r'SELECT\s+',
    r'UPDATE\s+', r'INSERT\s+INTO', r'DELETE\s+FROM', r'CREATE\s+TABLE',
    r';', r'\{', r'\}', r'->', r'==', r'!=', r'<<', r'>>', r'sizeof'
]

combined_re = re.compile('|'.join(patterns), re.IGNORECASE)

for sf in seed_files:
    if '00_categories' in sf:
        continue
    with open(sf, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Each row is an INSERT INTO questions
    # Format: INSERT INTO questions (id, category_id, difficulty, question_text, option_a, option_b, option_c, option_d, correct_option, explanation) VALUES (...)
    # Let's extract values
    rows = re.findall(r"VALUES\s*\((.*?)\);", content, re.DOTALL)
    print(f"\n--- {os.path.basename(sf)} (Total questions: {len(rows)}) ---")
    candidates = []
    already_fenced = []
    
    for r in rows:
        # Match question_text which is the 4th value
        parts = [p.strip() for p in r.split("', '")]
        # Let's extract id and question_text
        m = re.match(r"\s*(\d+)\s*,\s*(\d+)\s*,\s*'([A-Z]+)'\s*,\s*'(.*)", r, re.DOTALL)
        if m:
            qid = m.group(1)
            rest = m.group(4)
            # Find the closing quote of question_text
            # Note: question_text may have '' for escaped single quote
            # A rough search:
            if "```" in rest:
                already_fenced.append(qid)
            elif combined_re.search(rest):
                candidates.append((qid, rest[:120]))
    
    print(f"Already fenced: {len(already_fenced)}")
    print(f"Candidates with code markers not fenced: {len(candidates)}")
    for qid, preview in candidates[:5]:
        print(f"  Q{qid}: {preview}")

