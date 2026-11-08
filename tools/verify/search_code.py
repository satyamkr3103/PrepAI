import glob, os, re

files = sorted(glob.glob('src/main/resources/db/seed/*.sql'))

for f in files:
    if '00_categories' in f: continue
    with open(f, 'r', encoding='utf-8') as fp:
        lines = fp.readlines()
    print(f"\nFile: {os.path.basename(f)}")
    for line_num, l in enumerate(lines, 1):
        if '```' in l or 'SELECT ' in l or 'CREATE ' in l or 'UPDATE ' in l or 'class ' in l or 'int ' in l or 'void ' in l:
            # Let's print line
            print(f"  Line {line_num}: {l.strip()[:100]}")

