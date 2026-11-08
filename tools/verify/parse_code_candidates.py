import os, re

seed_dir = 'src/main/resources/db/seed'
sql_files = [
    '01_java.sql', '02_oop.sql', '03_dsa.sql', '04_algorithms.sql',
    '05_dbms.sql', '06_os.sql', '07_networks.sql', '08_aptitude.sql'
]

# We want to parse each question in each seed file
def parse_seed_file(path):
    with open(path, 'r', encoding='utf-8') as f:
        text = f.read()
    
    # Extract values
    # Each question is (cat_id, 'DIFFICULTY', 'question_text', 'opt_a', 'opt_b', 'opt_c', 'opt_d', 'correct', 'explanation')
    # Let's find tuples: match (category_id, 'DIFFICULTY', ...)
    pattern = re.compile(r"\(\s*(\d+)\s*,\s*'([A-Z]+)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'([A-D])'\s*,\s*'((?:''|[^'])*)'\s*\)", re.DOTALL)
    matches = pattern.findall(text)
    questions = []
    for m in matches:
        q_text = m[2].replace("''", "'")
        exp = m[8].replace("''", "'")
        questions.append({
            'diff': m[1],
            'text': q_text,
            'exp': exp,
            'opt_a': m[3].replace("''", "'"),
            'opt_b': m[4].replace("''", "'"),
            'opt_c': m[5].replace("''", "'"),
            'opt_d': m[6].replace("''", "'"),
            'correct': m[7]
        })
    return questions

print(f"{'Seed File':<18} | {'Total':<5} | {'Candidates':<10} | {'Fenced':<6} | {'Inline':<6} | {'Left Inline Reasons'}")
print("-" * 90)

for sf in sql_files:
    p = os.path.join(seed_dir, sf)
    qs = parse_seed_file(p)
    candidates = []
    fenced = []
    inline = []
    reasons = set()
    
    for idx, q in enumerate(qs, 1):
        txt = q['text']
        has_fence = '```' in txt
        has_backtick = '`' in txt and not has_fence
        # candidate indicators: language keywords, operators, method calls, SQL statements, math formulas
        has_code_like = any(k in txt for k in ['System.out', '()', 'SELECT', 'WHERE', 'O(', '->', '==', 'fork', 'malloc', 'List.of', 'try', 'catch', 'finally'])
        
        is_cand = has_fence or has_backtick or has_code_like
        if is_cand:
            candidates.append((idx, q))
        if has_fence:
            fenced.append((idx, q))
        elif has_backtick:
            inline.append((idx, q))
            if 'List.of' in txt or 'equals()' in txt or 'run()' in txt:
                reasons.add("Short API/method call in prose")
            elif 'sealed' in txt or 'const' in txt:
                reasons.add("Single keyword reference")
            elif 'SELECT' in txt or 'WHERE' in txt:
                reasons.add("Single-clause SQL snippet")
            elif 'O(' in txt:
                reasons.add("Complexity notation")
            else:
                reasons.add("Short identifier/expression")

    reason_str = ", ".join(sorted(reasons)) if reasons else "None"
    print(f"{sf:<18} | {len(qs):<5} | {len(candidates):<10} | {len(fenced):<6} | {len(inline):<6} | {reason_str}")

