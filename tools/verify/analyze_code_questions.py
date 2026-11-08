import sqlite3
import os
import subprocess
import tempfile

def main():
    conn = sqlite3.connect(':memory:')
    with open('src/main/resources/db/schema.sql', 'r', encoding='utf-8') as f:
        conn.executescript(f.read())

    seed_dir = 'src/main/resources/db/seed'
    seed_files = sorted([f for f in os.listdir(seed_dir) if f.endswith('.sql')])
    for sf in seed_files:
        with open(os.path.join(seed_dir, sf), 'r', encoding='utf-8') as f:
            conn.executescript(f.read())

    cur = conn.cursor()
    cur.execute('SELECT count(*) FROM questions')
    print('Total questions inserted:', cur.fetchone()[0])

    cur.execute('''
    SELECT c.name, q.category_id,
           count(*),
           sum(case when q.question_text like '%```%' then 1 else 0 end) as fenced,
           sum(case when q.question_text like '%`%' and q.question_text not like '%```%' then 1 else 0 end) as inline_backticks,
           sum(case when q.question_text not like '%`%' and (q.question_text like '%()%' or q.question_text like '%;%') then 1 else 0 end) as inline_syntax
    FROM questions q
    JOIN categories c ON c.id = q.category_id
    GROUP BY q.category_id, c.name
    ORDER BY q.category_id
    ''')
    rows = cur.fetchall()
    print(f"{'Category':<24} | {'CatID':<5} | {'Total':<5} | {'Fenced':<6} | {'Inline`':<7} | {'Syntax':<6}")
    print("-" * 65)
    for r in rows:
        print(f"{r[0]:<24} | {r[1]:<5} | {r[2]:<5} | {r[3]:<6} | {r[4]:<7} | {r[5]:<6}")

    # Inspect all fenced questions
    print("\n=== ALL FENCED QUESTIONS ===")
    cur.execute('''
    SELECT q.id, c.name, q.difficulty, q.correct_option, q.question_text, q.explanation
    FROM questions q
    JOIN categories c ON c.id = q.category_id
    WHERE q.question_text LIKE '%```%'
    ORDER BY q.id
    ''')
    fenced_rows = cur.fetchall()
    for qid, cat_name, diff, key, text, expl in fenced_rows:
        print(f"ID: {qid} | Category: {cat_name} | Diff: {diff} | Key: {key}")
        print(f"Question snippet:\n{text[:180]}...")
        print("-" * 50)

    # Compile and run Java fenced snippets
    print("\n=== TESTING FENCED JAVA SNIPPETS ON JDK 21 ===")
    cur.execute('''
    SELECT q.id, q.correct_option, q.question_text, q.option_a, q.option_b, q.option_c, q.option_d
    FROM questions q
    WHERE q.category_id = 1 AND q.question_text LIKE '%```java%'
    ORDER BY q.id
    ''')
    java_fenced = cur.fetchall()
    for qid, key, text, opt_a, opt_b, opt_c, opt_d in java_fenced:
        options = {'A': opt_a, 'B': opt_b, 'C': opt_c, 'D': opt_d}
        code_match = text[text.find('```java')+7 : text.rfind('```')].strip()
        print(f"Testing Java Q{qid} (Key: {key} -> '{options[key]}'):")
        
        # Wrap into runnable class
        if "public class" in code_match:
            java_src = code_match
        elif "try {" in code_match:
            java_src = f"""
public class QTest {{
    public static int testMethod() {{
        {code_match}
    }}
    public static void main(String[] args) {{
        System.out.println(testMethod());
    }}
}}
"""
        else:
            java_src = f"""
public class QTest {{
    public static void main(String[] args) {{
        {code_match}
    }}
}}
"""
        with tempfile.TemporaryDirectory() as td:
            src_file = os.path.join(td, "QTest.java")
            with open(src_file, 'w', encoding='utf-8') as jf:
                jf.write(java_src)
            try:
                res = subprocess.run(["java", src_file], capture_output=True, text=True, timeout=10)
                actual_out = res.stdout.strip()
                print(f"  Program output: '{actual_out}'")
                print(f"  Matches key ({key}={options[key]}): {actual_out == options[key]}")
            except Exception as e:
                print(f"  Execution failed: {e}")

if __name__ == '__main__':
    main()

