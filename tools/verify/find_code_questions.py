import glob
import re

def main():
    questions = []
    code_indicators = ['System.out', 'class ', 'void ', 'SELECT ', 'WHERE ', 'int ', 'String ', 'try {', 'for (', 'while (', 'public static', '==', 'def ', 'SELECT']
    code_questions = []

    for sql_file in sorted(glob.glob('src/main/resources/db/seed/0[1-8]*.sql')):
        with open(sql_file, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Match each tuple: (category_id, 'DIFFICULTY', 'question_text', ...
        pattern = re.compile(r"\(\s*(\d+),\s*'([^']+)',\s*'((?:''|[^'])*)',\s*'((?:''|[^'])*)',\s*'((?:''|[^'])*)',\s*'((?:''|[^'])*)',\s*'((?:''|[^'])*)',\s*'([A-D])',\s*'((?:''|[^'])*)'\s*\)", re.DOTALL)
        for m in pattern.finditer(content):
            cat_id, diff, qtext, a, b, c, d, correct, expl = m.groups()
            qtext_unesc = qtext.replace("''", "'")
            
            # Check for newline
            has_newline = '\n' in qtext_unesc or '\r' in qtext_unesc
            # Check for code fence
            has_fence = '```' in qtext_unesc
            # Check for code indicators
            found_indicators = [ind for ind in code_indicators if ind in qtext_unesc]
            
            if has_newline or has_fence or found_indicators:
                code_questions.append((sql_file, cat_id, diff, qtext_unesc, found_indicators, has_newline, has_fence))

    print(f"Total matching questions: {len(code_questions)}")
    for i, (f, cat, diff, qt, ind, nl, fn) in enumerate(code_questions):
        print(f"[{i+1}] {f} | diff={diff} | indicators={ind} | has_newline={nl} | has_fence={fn}")
        print(f"    Text: {qt}\n")

if __name__ == '__main__':
    main()
