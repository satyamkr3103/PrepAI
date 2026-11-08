import os
import re

FORBIDDEN_JARGON = [
    'cutoff', 'benchmark', 'drill', 'module', 'protocol',
    'cohort', 'percentile', 'telemetry', 'proctor', 'integrity',
    'terminal', 'workbench', 'kernel', 'latency', 'gateway',
    'coming soon', 'adaptive', 'preset', 'beta', 'v2'
]

def scan_text():
    print("=== 1. FORBIDDEN JARGON SCAN ===")
    jargon_hits = []
    
    # Scan FXML files
    for root, dirs, files in os.walk('src/main/resources/fxml'):
        for f in files:
            if f.endswith('.fxml'):
                path = os.path.join(root, f)
                with open(path, 'r', encoding='utf-8') as tf:
                    for i, line in enumerate(tf):
                        for term in FORBIDDEN_JARGON:
                            if re.search(r'\b' + re.escape(term) + r'\b', line, re.IGNORECASE):
                                jargon_hits.append((path, i+1, term, line.strip()))
                                
    # Scan controllers and Messages.java
    scan_paths = ['src/main/java/com/prepai/controller', 'src/main/java/com/prepai/util/Messages.java']
    for sp in scan_paths:
        if os.path.isfile(sp):
            targets = [sp]
        else:
            targets = []
            for root, dirs, files in os.walk(sp):
                for f in files:
                    if f.endswith('.java'):
                        targets.append(os.path.join(root, f))
        for p in targets:
            with open(p, 'r', encoding='utf-8') as tf:
                for i, line in enumerate(tf):
                    for term in FORBIDDEN_JARGON:
                        if re.search(r'\b' + re.escape(term) + r'\b', line, re.IGNORECASE):
                            jargon_hits.append((p, i+1, term, line.strip()))

    print(f"Total forbidden jargon hits: {len(jargon_hits)}")
    for p, lno, term, ltext in jargon_hits:
        print(f"  {p}:{lno} [{term}] -> {ltext}")

    print("\n=== 2. AI MENTIONS AUDIT ===")
    ai_hits = []
    # Check FXML and controllers and Messages
    all_files = []
    for root, dirs, files in os.walk('src/main/resources/fxml'):
        for f in files:
            all_files.append(os.path.join(root, f))
    for root, dirs, files in os.walk('src/main/java/com/prepai/controller'):
        for f in files:
            all_files.append(os.path.join(root, f))
    all_files.append('src/main/java/com/prepai/util/Messages.java')
    
    for p in all_files:
        with open(p, 'r', encoding='utf-8') as tf:
            for i, line in enumerate(tf):
                # Search for 'AI' but ignore package/import declarations like 'com.prepai'
                clean_line = re.sub(r'com\.prepai\b', '', line)
                clean_line = re.sub(r'package\s+.*', '', clean_line)
                clean_line = re.sub(r'import\s+.*', '', clean_line)
                if re.search(r'\bAI\b', clean_line):
                    ai_hits.append((p, i+1, line.strip()))

    print(f"Total AI mentions: {len(ai_hits)}")
    for p, lno, ltext in ai_hits:
        print(f"  {p}:{lno} -> {ltext}")

if __name__ == '__main__':
    scan_text()

