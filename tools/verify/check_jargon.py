import os

forbidden = [
    'cutoff', 'benchmark', 'drill', 'module', 'protocol',
    'cohort', 'percentile', 'telemetry', 'proctor', 'integrity',
    'terminal', 'workbench', 'kernel', 'latency', 'gateway',
    'coming soon', 'adaptive', 'preset'
]

hits = []
for root, _, files in os.walk('src/main'):
    for file in files:
        if file.endswith('.java') or file.endswith('.fxml'):
            p = os.path.join(root, file)
            with open(p, 'r', encoding='utf-8') as fh:
                for line in fh:
                    if 'MOCK_PARAGRAPH' in line:
                        continue
                    lower_line = line.lower()
                    for term in forbidden:
                        if term in lower_line:
                            hits.append((term, p))

if hits:
    print(f"Found {len(hits)} forbidden hits:")
    for term, path in hits:
        print(f"  '{term}' in {path}")
else:
    print("ZERO forbidden terms found across all files in src/main!")

