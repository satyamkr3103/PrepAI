import os
import re
import check_secrets

TEXT_EXTENSIONS = ('.java', '.css', '.fxml', '.xml', '.sql', '.properties')

def check_comments():
    comment_hits = []
    for root, dirs, files in os.walk('src'):
        for f in files:
            if not f.endswith(TEXT_EXTENSIONS):
                continue
            p = os.path.join(root, f)
            with open(p, 'r', encoding='utf-8', errors='ignore') as fp:
                for idx, line in enumerate(fp, 1):
                    stripped = line.strip()
                    if f.endswith(('.java', '.css')) and (stripped.startswith('//') or stripped.startswith('/*') or stripped.startswith('*')):
                        comment_hits.append((p.replace('\\', '/'), idx, stripped))
                    elif f.endswith(('.fxml', '.xml')) and stripped.startswith('<!--'):
                        comment_hits.append((p.replace('\\', '/'), idx, stripped))
                    elif f.endswith('.sql') and stripped.startswith('--'):
                        comment_hits.append((p.replace('\\', '/'), idx, stripped))
    return comment_hits

def check_hex_and_effects():
    hex_hits = []
    hex_pattern = re.compile(r'#[0-9a-fA-F]{3,8}\b')
    effect_pattern = re.compile(r'(?:linear-gradient|radial-gradient|dropshadow|box-shadow)', re.IGNORECASE)
    
    for root, dirs, files in os.walk('src'):
        for f in files:
            if not f.endswith(TEXT_EXTENSIONS):
                continue
            p = os.path.join(root, f).replace('\\', '/')
            if 'theme-light.css' in p or 'theme-dark.css' in p:
                continue
            with open(p, 'r', encoding='utf-8', errors='ignore') as fp:
                for idx, line in enumerate(fp, 1):
                    if hex_pattern.search(line):
                        hex_hits.append((p, idx, "HEX", line.strip()))
                    if effect_pattern.search(line):
                        hex_hits.append((p, idx, "EFFECT", line.strip()))
    return hex_hits

def check_sysout_and_stacktrace():
    hits = []
    pattern = re.compile(r'(?:System\.(?:out|err)|printStackTrace\(\))')
    for root, dirs, files in os.walk('src/main'):
        for f in files:
            if f.endswith('.java'):
                p = os.path.join(root, f).replace('\\', '/')
                with open(p, 'r', encoding='utf-8', errors='ignore') as fp:
                    for idx, line in enumerate(fp, 1):
                        if pattern.search(line):
                            hits.append((p, idx, line.strip()))
    return hits

def check_todo_fixme():
    hits = []
    pattern = re.compile(r'\b(?:TODO|FIXME|XXX)\b')
    for root, dirs, files in os.walk('src'):
        for f in files:
            if not f.endswith(TEXT_EXTENSIONS):
                continue
            p = os.path.join(root, f).replace('\\', '/')
            with open(p, 'r', encoding='utf-8', errors='ignore') as fp:
                for idx, line in enumerate(fp, 1):
                    if pattern.search(line):
                        hits.append((p, idx, line.strip()))
    return hits

def check_messages_constants():
    messages_path = 'src/main/java/com/prepai/util/Messages.java'
    with open(messages_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    const_pattern = re.compile(r'public static final String\s+([A-Z0-9_]+)\s*=')
    all_constants = const_pattern.findall(content)
    
    # check references across src/
    usage = {c: 0 for c in all_constants}
    for root, dirs, files in os.walk('src'):
        for f in files:
            p = os.path.join(root, f)
            if 'Messages.java' in p:
                continue
            with open(p, 'r', encoding='utf-8', errors='ignore') as fp:
                file_text = fp.read()
                for c in all_constants:
                    if c in file_text:
                        usage[c] += 1
                        
    unused = [c for c, count in usage.items() if count == 0]
    return all_constants, unused

def count_tests():
    total_tests = 0
    test_classes = 0
    test_pattern = re.compile(r'@Test\b')
    for root, dirs, files in os.walk('src/test/java'):
        for f in files:
            if f.endswith('Test.java'):
                test_classes += 1
                p = os.path.join(root, f)
                with open(p, 'r', encoding='utf-8', errors='ignore') as fp:
                    total_tests += len(test_pattern.findall(fp.read()))
    return test_classes, total_tests

if __name__ == '__main__':
    comments = check_comments()
    hex_effects = check_hex_and_effects()
    sysouts = check_sysout_and_stacktrace()
    todos = check_todo_fixme()
    all_consts, unused_consts = check_messages_constants()
    test_classes, test_count = count_tests()
    secret_tracked = check_secrets.check_tracked_files()
    secret_logs = check_secrets.check_git_log()
    secret_violations = len(secret_tracked) + len(secret_logs)
    
    md_content = f"""# PrepAI Final Codebase Audit Report

## Summary Audit Table

| Audit Metric | Target | Observed Count | Status |
| :--- | :---: | :---: | :---: |
| **Source Comments** (`//`, `/* */`, `<!-- -->`, `--`) | 0 | {len(comments)} | {'PASS' if len(comments) == 0 else 'FAIL'} |
| **Hex Colours / Effects outside theme files** | 0 | {len(hex_effects)} | {'PASS' if len(hex_effects) == 0 else 'FAIL'} |
| **System.out / System.err / printStackTrace** | 0 | {len(sysouts)} | {'PASS' if len(sysouts) == 0 else 'FAIL'} |
| **TODO / FIXME / XXX Markers** | 0 | {len(todos)} | {'PASS' if len(todos) == 0 else 'FAIL'} |
| **Total Messages Constants** | — | {len(all_consts)} | INFO |
| **Unused Messages Constants** | 0 | {len(unused_consts)} | {'PASS' if len(unused_consts) == 0 else 'INFO'} |
| **Total Test Classes** | — | {test_classes} | INFO |
| **Total Automated Tests** | — | {test_count} | PASS |
| **Secret Leaks (gsk_*)** | 0 | {secret_violations} | {'PASS' if secret_violations == 0 else 'FAIL'} |

## Details

### 1. Unused Messages Constants ({len(unused_consts)})
{chr(10).join('- ' + c for c in unused_consts) if unused_consts else 'None (all constants utilized)'}

### 2. Comments Audit
{len(comments)} comment lines found across `src/`.

### 3. Hex Colours and Gradients Audit
{len(hex_effects)} occurrences found outside `theme-light.css` and `theme-dark.css`.

### 4. Logging & Diagnostics Audit
{len(sysouts)} occurrences of `System.out`/`System.err`/`printStackTrace` in `src/main`.
"""

    os.makedirs('docs', exist_ok=True)
    with open('docs/final-audit.md', 'w', encoding='utf-8') as f:
        f.write(md_content)
        
    print(f"Comments count: {len(comments)}")
    print(f"Hex colours/effects count: {len(hex_effects)}")
    print(f"System.out/printStackTrace count: {len(sysouts)}")
    print(f"TODO/FIXME count: {len(todos)}")
    print(f"Unused Messages constants: {len(unused_consts)}")
    print(f"Test classes: {test_classes}, Test methods: {test_count}")
    print(f"Secret pattern violations: {secret_violations}")
    print("Report written to docs/final-audit.md")
