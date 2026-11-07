import glob
import re

def main():
    code_indicators = ['System.out', '==', ';', '{', '->', 'new ', 'return']
    code_questions = []

    for sql_file in sorted(glob.glob('src/main/resources/db/seed/0[1-8]*.sql')):
        with open(sql_file, 'r', encoding='utf-8') as f:
            content = f.read()
        
        pattern = re.compile(r"\(\s*(\d+),\s*'([^']+)',\s*'((?:''|[^'])*)',\s*'((?:''|[^'])*)',\s*'((?:''|[^'])*)',\s*'((?:''|[^'])*)',\s*'((?:''|[^'])*)',\s*'([A-D])',\s*'((?:''|[^'])*)'\s*\)", re.DOTALL)
        for idx, m in enumerate(pattern.finditer(content), 1):
            cat_id, diff, qtext, a, b, c, d, correct, expl = m.groups()
            qtext_unesc = qtext.replace("''", "'")
            
            found_indicators = [ind for ind in code_indicators if ind in qtext_unesc]
            if found_indicators:
                code_questions.append((sql_file, idx, diff, qtext_unesc, found_indicators))

    print(f"Total matching questions: {len(code_questions)}")
    for i, (f, qidx, diff, qt, ind) in enumerate(code_questions):
        print(f"[{i+1}] {f} Q{qidx} [{diff}] | indicators={ind}")
        print(f"    Text: {qt}\n")

if __name__ == '__main__':
    main()
