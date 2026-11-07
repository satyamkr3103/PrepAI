import os
import re

SEED_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../src/main/resources/db/seed"))

def scan_seed_letters():
    files = sorted([f for f in os.listdir(SEED_DIR) if f.startswith("0") and f.endswith(".sql") and f != "00_categories.sql"])
    
    insert_pattern = re.compile(
        r"\(\s*(\d+)\s*,\s*'([A-Z]+)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'([A-D])'\s*,\s*'((?:''|[^'])*)'\s*\)",
        re.DOTALL
    )

    pattern = re.compile(
        r'\b(?:option|options|choice|choices|statement|answer)\s+([A-D])\b|\(([A-D])\)|\b([A-D])\s+(?:is|are|and|or|correct|incorrect|wrong)\b',
        re.IGNORECASE
    )

    hits = []
    total_questions = 0

    for fname in files:
        fpath = os.path.join(SEED_DIR, fname)
        with open(fpath, "r", encoding="utf-8") as f:
            content = f.read()

        matches = insert_pattern.findall(content)
        for idx, m in enumerate(matches, 1):
            total_questions += 1
            cat_id, diff, qtext, optA, optB, optC, optD, key, expl = m
            expl_unescaped = expl.replace("''", "'")
            qtext_unescaped = qtext.replace("''", "'")

            for hit_m in pattern.finditer(expl_unescaped):
                matched_token = hit_m.group(0)
                letter = (hit_m.group(1) or hit_m.group(2) or hit_m.group(3)).upper()
                verdict = "MATCHES_KEY" if letter == key else "NON_KEY_REF"
                hits.append({
                    "file": fname,
                    "q_idx": idx,
                    "field": "explanation",
                    "key": key,
                    "matched": matched_token,
                    "letter": letter,
                    "verdict": verdict,
                    "context": expl_unescaped
                })

            for hit_m in pattern.finditer(qtext_unescaped):
                matched_token = hit_m.group(0)
                letter = (hit_m.group(1) or hit_m.group(2) or hit_m.group(3)).upper()
                verdict = "QUESTION_TEXT"
                hits.append({
                    "file": fname,
                    "q_idx": idx,
                    "field": "question_text",
                    "key": key,
                    "matched": matched_token,
                    "letter": letter,
                    "verdict": verdict,
                    "context": qtext_unescaped
                })

    print(f"Total questions checked: {total_questions}")
    print(f"Total pattern hits: {len(hits)}")
    for h in hits:
        print(f"[{h['verdict']}] {h['file']} Q{h['q_idx']} in {h['field']} | Key: {h['key']} | Matched: '{h['matched']}' (Letter {h['letter']})")
        print(f"   Context: {h['context'][:120]}...")

if __name__ == "__main__":
    scan_seed_letters()


