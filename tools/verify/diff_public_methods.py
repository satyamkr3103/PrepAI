import subprocess, re, glob, os

def get_public_methods(lines):
    methods = []
    for line in lines:
        s = line.strip()
        m = re.match(r'public\s+(?:static\s+)?(?:final\s+)?(?:synchronized\s+)?([<\w\s\[\],>?]+)\s+(\w+)\s*\(([^)]*)\)', s)
        if m:
            ret = m.group(1).strip()
            name = m.group(2).strip()
            args = m.group(3).strip()
            if any(k in ret for k in ['class ', 'interface ', 'enum ']):
                continue
            methods.append(f'{name}({args}): {ret}')
    return sorted(methods)

java_files = [p.replace('\\', '/') for p in glob.glob('src/main/java/**/*.java', recursive=True)]
print(f'Total java files in src/main: {len(java_files)}')

diffs = {}
for p in sorted(java_files):
    try:
        old_content = subprocess.check_output(['git', 'show', f'before-simplify:{p}'], text=True, encoding='utf-8')
    except Exception as e:
        print(f'Skipping {p}: {e}')
        continue
    with open(p, 'r', encoding='utf-8') as f:
        new_content = f.read()
    old_m = set(get_public_methods(old_content.splitlines()))
    new_m = set(get_public_methods(new_content.splitlines()))
    removed = sorted(list(old_m - new_m))
    added = sorted(list(new_m - old_m))
    if removed or added:
        diffs[p] = {'removed': removed, 'added': added}

for p, d in diffs.items():
    print('='*60)
    print(p)
    if d['removed']:
        print(f"  REMOVED ({len(d['removed'])}):")
        for r in d['removed']:
            print('    -', r)
    if d['added']:
        print(f"  ADDED ({len(d['added'])}):")
        for a in d['added']:
            print('    +', a)
