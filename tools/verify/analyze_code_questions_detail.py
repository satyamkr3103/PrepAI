import sqlite3
import os

db_path = 'data/prepai.db'
if not os.path.exists(db_path):
    # build a temp in-memory or temp db from seed
    db_path = os.environ.get('TEMP') + '/demo_outside_target.db'

conn = sqlite3.connect(db_path)
cur = conn.cursor()

cur.execute("""
    SELECT c.name, q.id, q.difficulty, q.question_text, q.correct_option, q.explanation
    FROM questions q
    JOIN categories c ON q.category_id = c.id
    ORDER BY c.sort_order, q.id
""")
rows = cur.fetchall()

print(f"Total questions in database: {len(rows)}")

categories = {}
fenced_by_cat = {}
inline_by_cat = {}
candidates_by_cat = {}

for cat_name, q_id, diff, q_text, opt, exp in rows:
    if cat_name not in categories:
        categories[cat_name] = []
        fenced_by_cat[cat_name] = []
        inline_by_cat[cat_name] = []
        candidates_by_cat[cat_name] = []
    
    categories[cat_name].append((q_id, diff, q_text, opt, exp))
    
    has_fenced = "```" in q_text
    has_inline = "`" in q_text and not has_fenced
    
    # Check if text has code-like characteristics:
    code_indicators = ["{", "}", ";", "System.out", "return", "int ", "void ", "SELECT", "fork()", "O(", "==", "->", "()"]
    is_candidate = has_fenced or has_inline or any(ind in q_text for ind in code_indicators)
    
    if has_fenced:
        fenced_by_cat[cat_name].append((q_id, diff, q_text))
    elif has_inline:
        inline_by_cat[cat_name].append((q_id, diff, q_text))
        
    if is_candidate:
        candidates_by_cat[cat_name].append((q_id, diff, q_text))

print("\n=== PER CATEGORY BREAKDOWN ===")
print(f"{'Category':<30} | {'Total':<6} | {'Candidates':<10} | {'Fenced':<8} | {'Inline Only':<12}")
print("-" * 75)
tot_cand = 0
tot_fence = 0
tot_inline = 0

for cat_name in categories:
    n_tot = len(categories[cat_name])
    n_cand = len(candidates_by_cat[cat_name])
    n_fence = len(fenced_by_cat[cat_name])
    n_inl = len(inline_by_cat[cat_name])
    tot_cand += n_cand
    tot_fence += n_fence
    tot_inline += n_inl
    print(f"{cat_name:<30} | {n_tot:<6} | {n_cand:<10} | {n_fence:<8} | {n_inl:<12}")

print("-" * 75)
print(f"{'TOTAL':<30} | {len(rows):<6} | {tot_cand:<10} | {tot_fence:<8} | {tot_inline:<12}")

print("\n=== FENCED QUESTIONS LIST ===")
for cat_name in fenced_by_cat:
    for q_id, diff, q_text in fenced_by_cat[cat_name]:
        first_line = q_text.split('\n')[0][:60]
        print(f"[{cat_name}] Q{q_id} ({diff}): {first_line}")

