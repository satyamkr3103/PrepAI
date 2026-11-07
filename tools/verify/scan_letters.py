import os
import re

SEED_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../src/main/resources/db/seed"))

def scan_explanations():
    files = sorted([f for f in os.listdir(SEED_DIR) if f.startswith("0") and f.endswith(".sql") and f != "00_categories.sql"])
    pattern = re.compile(
        r"\(\s*(\d+)\s*,\s*'([A-Z]+)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'([A-D])'\s*,\s*'((?:''|[^'])*)'\s*\)",
        re.DOTALL
    )

    targets = [
        "option a", "option b", "option c", "option d",
        "choice a", "choice b", "choice c", "choice d",
        "(a)", "(b)", "(c)", "(d)"
    ]

    hits = []
    total_checked = 0
    for fname in files:
        fpath = os.path.join(SEED_DIR, fname)
        with open(fpath, "r", encoding="utf-8") as f:
            content = f.read()
        matches = pattern.findall(content)
        for idx, m in enumerate(matches, 1):
            total_checked += 1
            key = m[7]
            expl = m[8].replace("''", "'")
            expl_lower = expl.lower()
            for t in targets:
                if t in expl_lower:
                    letter = t.replace("option ", "").replace("choice ", "").replace("(", "").replace(")", "").upper()
                    match_result = "MATCHES" if letter == key else "MISMATCH"
                    hits.append({
                        "file": fname,
                        "question_index": idx,
                        "key": key,
                        "found_token": t,
                        "target_letter": letter,
                        "result": match_result,
                        "explanation": expl
                    })

    print(f"Total questions checked: {total_checked}")
    print(f"Total letter reference hits found: {len(hits)}")
    for h in hits:
        print(f"[{h['result']}] {h['file']} Q{h['question_index']} | Key: {h['key']} | Found: '{h['found_token']}' (Target: {h['target_letter']})")
        print(f"    Explanation: {h['explanation']}")

if __name__ == "__main__":
    scan_explanations()

