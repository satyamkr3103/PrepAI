import sqlite3
import os

SEQ = [9, 0, 7, 0, 9, 8, 3, 6, 4, 8, 9, 9, 1, 0, 4, 4, 0, 2, 3, 7, 1, 6, 8, 3]

def main():
    conn = sqlite3.connect(':memory:')
    with open('src/main/resources/db/schema.sql', 'r', encoding='utf-8') as f:
        conn.executescript(f.read())

    seed_dir = 'src/main/resources/db/seed'
    seed_files = [
        "00_categories.sql", "01_java.sql", "02_oop.sql", "03_dsa.sql",
        "04_algorithms.sql", "05_dbms.sql", "06_os.sql", "07_networks.sql", "08_aptitude.sql"
    ]
    for sf in seed_files:
        with open(os.path.join(seed_dir, sf), 'r', encoding='utf-8') as f:
            conn.executescript(f.read())

    cur = conn.cursor()
    cur.execute("SELECT COUNT(*) FROM questions")
    total_q = cur.fetchone()[0]
    print(f"Loaded {total_q} questions into SQLite.")

    diffs = ["EASY", "MEDIUM", "HARD"]
    sampled = []
    seq_idx = 0

    for cat_id in range(1, 9):
        for diff in diffs:
            cur.execute("""
            SELECT q.id, q.category_id, c.name, q.difficulty, q.question_text,
                   q.option_a, q.option_b, q.option_c, q.option_d, q.correct_option, q.explanation
            FROM questions q
            JOIN categories c ON c.id = q.category_id
            WHERE q.category_id = ? AND q.difficulty = ?
            ORDER BY q.id
            """, (cat_id, diff))
            rows = cur.fetchall()
            chosen_index = SEQ[seq_idx]
            seq_idx += 1
            sampled.append(rows[chosen_index])

    print(f"Sampled {len(sampled)} questions across 8 categories.")

    os.makedirs("docs", exist_ok=True)
    out_path = "docs/proofreading-sample.md"
    with open(out_path, "w", encoding="utf-8") as out:
        out.write("# PrepAI Question Proofreading Sample\n\n")
        out.write("This sample contains 24 randomly selected questions (3 per category, exactly 1 per difficulty: EASY, MEDIUM, HARD), chosen deterministically using `new java.util.Random(2026)` across the 240 verified questions in PrepAI.\n\n")
        out.write("In accordance with review guidelines:\n")
        out.write("- **Section 1** presents the questions with options only (no answer keys and no explanations) for blind, unbiased review.\n")
        out.write("- **Section 2** (at the bottom) presents the corresponding verified answer keys and detailed explanations.\n\n")
        out.write("## Section 1: Questions and Options (Blind Review)\n\n")

        for idx, q in enumerate(sampled):
            qid, cid, cname, diff, qtext, opt_a, opt_b, opt_c, opt_d, key, expl = q
            out.write(f"### Question {idx + 1} (Database ID: {qid})\n")
            out.write(f"**Category:** {cname} | **Difficulty:** {diff}\n\n")
            out.write(f"{qtext}\n\n")
            out.write(f"- **A.** {opt_a}\n")
            out.write(f"- **B.** {opt_b}\n")
            out.write(f"- **C.** {opt_c}\n")
            out.write(f"- **D.** {opt_d}\n\n")

        out.write("---\n\n")
        out.write("## Section 2: Answer Keys and Explanations (Independent Verification)\n\n")

        for idx, q in enumerate(sampled):
            qid, cid, cname, diff, qtext, opt_a, opt_b, opt_c, opt_d, key, expl = q
            out.write(f"### Answer for Question {idx + 1} (Database ID: {qid})\n")
            out.write(f"- **Category:** {cname}\n")
            out.write(f"- **Difficulty:** {diff}\n")
            out.write(f"- **Correct Option:** **{key}**\n")
            out.write(f"- **Explanation:** {expl}\n\n")

    print(f"Successfully generated {out_path}.")

if __name__ == '__main__':
    main()

