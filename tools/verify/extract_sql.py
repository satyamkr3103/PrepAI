import os
import re

DAO_FILES = [
    ('SqliteAnalyticsDao', 'src/main/java/com/prepai/dao/sqlite/SqliteAnalyticsDao.java'),
    ('SqliteQuizAttemptDao', 'src/main/java/com/prepai/dao/sqlite/SqliteQuizAttemptDao.java'),
    ('SqliteCategoryDao', 'src/main/java/com/prepai/dao/sqlite/SqliteCategoryDao.java'),
    ('SqliteQuestionDao', 'src/main/java/com/prepai/dao/sqlite/SqliteQuestionDao.java'),
    ('SqliteUserDao', 'src/main/java/com/prepai/dao/sqlite/SqliteUserDao.java'),
    ('SqliteUserPreferenceDao', 'src/main/java/com/prepai/dao/sqlite/SqliteUserPreferenceDao.java'),
]

def extract_sql_from_file(filepath):
    with open(filepath, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    entries = []
    current_method = 'unknown'

    i = 0
    while i < len(lines):
        line = lines[i]
        
        # Detect method declaration
        m_meth = re.search(r'public\s+[\w\<\>\[\],\s]+\s+(\w+)\s*\(', line)
        if m_meth and 'class ' not in line:
            current_method = m_meth.group(1)

        # Check for start of SQL declaration or append
        is_sql_start = False
        if re.search(r'(?:String\s+\w*sql\w*\s*=\s*|sql(?:Builder)?\s*=\s*new\s+StringBuilder\s*\(|sql(?:Builder)?\.append\()', line, re.IGNORECASE):
            is_sql_start = True
        elif 'prepareStatement(' in line and '"' in line:
            is_sql_start = True

        if is_sql_start:
            stmt_lines = [line]
            while ';' not in lines[i] and i + 1 < len(lines):
                i += 1
                stmt_lines.append(lines[i])
            full_stmt = ''.join(stmt_lines)
            
            # Extract string literals
            literals = re.findall(r'"([^"\\]*(?:\\.[^"\\]*)*)"', full_stmt)
            raw_sql = ''.join(literals)
            # Normalize whitespace
            clean_sql = ' '.join(raw_sql.split())
            if clean_sql and any(k in clean_sql for k in ['SELECT', 'INSERT', 'UPDATE', 'DELETE', 'COUNT', 'FROM']):
                entries.append((current_method, clean_sql))

        i += 1

    # Special handling for methods with dynamic SQL like findPage and countFiltered in SqliteQuizAttemptDao
    # If there are sub-clauses, merge or present them cleanly
    return entries

def main():
    md_output = []
    md_output.append('# SQLite DAO SQL Reference')
    md_output.append('')
    md_output.append('This document is automatically extracted by `tools/verify/extract_sql.py` directly from the SQLite DAO source files.')
    md_output.append('')

    total_statements = 0

    for classname, relpath in DAO_FILES:
        if not os.path.exists(relpath):
            continue
        entries = extract_sql_from_file(relpath)
        md_output.append(f'## {classname}')
        md_output.append(f'*Source: `{relpath}`*')
        md_output.append('')

        if not entries:
            md_output.append('No SQL statements extracted.')
            md_output.append('')
            continue

        for method, sql in entries:
            total_statements += 1
            md_output.append(f'### `{classname}.{method}`')
            md_output.append('```sql')
            md_output.append(sql)
            md_output.append('```')
            md_output.append('')

    os.makedirs('docs', exist_ok=True)
    out_file = 'docs/sql-reference.md'
    with open(out_file, 'w', encoding='utf-8') as f:
        f.write('\n'.join(md_output) + '\n')

    print(f'Extracted {total_statements} SQL statements across {len(DAO_FILES)} DAO classes into {out_file}')

if __name__ == '__main__':
    main()

