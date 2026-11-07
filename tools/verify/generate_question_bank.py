import os
import re

SEED_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../src/main/resources/db/seed"))
OUTPUT_PATH = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../docs/question-bank.md"))

CATEGORY_NAMES = {
    "01_java.sql": "Java Core",
    "02_oop.sql": "Object-Oriented Programming",
    "03_dsa.sql": "Data Structures",
    "04_algorithms.sql": "Algorithms",
    "05_dbms.sql": "DBMS & SQL",
    "06_os.sql": "Operating Systems",
    "07_networks.sql": "Computer Networks",
    "08_aptitude.sql": "Quantitative & Logical Aptitude"
}

def generate_markdown():
    pattern = re.compile(
        r"\(\s*(\d+)\s*,\s*'([A-Z]+)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'([A-D])'\s*,\s*'((?:''|[^'])*)'\s*\)",
        re.DOTALL
    )

    lines = []
    lines.append("# PrepAI Question Bank (240 Verified Questions)")
    lines.append("")
    lines.append("Complete index of all seed questions across 8 categories, 3 difficulty tiers (10 Easy, 10 Medium, 10 Hard per subject).")
    lines.append("")

    total_q = 0
    files = sorted([f for f in os.listdir(SEED_DIR) if f.startswith("0") and f.endswith(".sql") and f != "00_categories.sql"])

    for fname in files:
        cat_title = CATEGORY_NAMES.get(fname, fname)
        lines.append(f"## {cat_title}")
        lines.append("")

        fpath = os.path.join(SEED_DIR, fname)
        with open(fpath, "r", encoding="utf-8") as f:
            content = f.read()

        matches = pattern.findall(content)
        for idx, m in enumerate(matches, 1):
            total_q += 1
            cat_id = m[0]
            diff = m[1]
            q_text = m[2].replace("''", "'")
            opt_a = m[3].replace("''", "'")
            opt_b = m[4].replace("''", "'")
            opt_c = m[5].replace("''", "'")
            opt_d = m[6].replace("''", "'")
            correct = m[7]
            expl = m[8].replace("''", "'")

            lines.append(f"### {cat_title} — Q{idx} [{diff}]")
            lines.append(f"**Question:** {q_text}")
            lines.append("")
            lines.append(f"- **A)** {opt_a}")
            lines.append(f"- **B)** {opt_b}")
            lines.append(f"- **C)** {opt_c}")
            lines.append(f"- **D)** {opt_d}")
            lines.append("")
            lines.append(f"**Correct Option:** `{correct}`")
            lines.append("")
            lines.append(f"**Explanation:** {expl}")
            lines.append("")
            lines.append("---")
            lines.append("")

    with open(OUTPUT_PATH, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))

    print(f"Generated question bank with {total_q} questions at {OUTPUT_PATH}")

if __name__ == "__main__":
    generate_markdown()

