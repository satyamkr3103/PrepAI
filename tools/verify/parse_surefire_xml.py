import glob, os
import xml.etree.ElementTree as ET

reports = glob.glob('target/surefire-reports/TEST-*.xml')
total_tests = 0
total_failures = 0
total_errors = 0
total_skipped = 0

print(f"{'Class Name':<45} | {'Tests':<6} | {'Failures':<8} | {'Errors':<6} | {'Skipped':<7}")
print("-" * 80)

for r in sorted(reports):
    tree = ET.parse(r)
    root = tree.getroot()
    name = root.attrib.get('name', os.path.basename(r))
    tests = int(root.attrib.get('tests', 0))
    failures = int(root.attrib.get('failures', 0))
    errors = int(root.attrib.get('errors', 0))
    skipped = int(root.attrib.get('skipped', 0))
    
    total_tests += tests
    total_failures += failures
    total_errors += errors
    total_skipped += skipped
    
    print(f"{name:<45} | {tests:<6} | {failures:<8} | {errors:<6} | {skipped:<7}")

print("-" * 80)
print(f"{'TOTAL':<45} | {total_tests:<6} | {total_failures:<8} | {total_errors:<6} | {total_skipped:<7}")

