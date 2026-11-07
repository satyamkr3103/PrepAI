import glob
import os
import re

extensions = ('.java', '.fxml', '.css', '.sql', '.xml')
files = []
for root, dirs, fnames in os.walk('src'):
    for fname in fnames:
        if fname.endswith(extensions):
            files.append(os.path.join(root, fname))

java_comment_pattern = re.compile(r'(//.*?$|/\*.*?\*/)', re.DOTALL | re.MULTILINE)
xml_comment_pattern = re.compile(r'(<!--.*?-->)', re.DOTALL)
sql_comment_pattern = re.compile(r'(--.*?$|/\*.*?\*/)', re.MULTILINE)
css_comment_pattern = re.compile(r'(/\*.*?\*/)', re.DOTALL)

found_any = False
for f in sorted(files):
    content = open(f, encoding='utf-8').read()
    matches = []
    if f.endswith('.java'):
        content_no_strings = re.sub(r'"(?:\\.|[^"\\])*"', '""', content)
        matches = java_comment_pattern.findall(content_no_strings)
    elif f.endswith(('.fxml', '.xml')):
        matches = xml_comment_pattern.findall(content)
    elif f.endswith('.sql'):
        matches = sql_comment_pattern.findall(content)
    elif f.endswith('.css'):
        matches = css_comment_pattern.findall(content)

    if matches:
        print(f"COMMENT FOUND IN {f}: {matches[:3]}")
        found_any = True

if not found_any:
    print(f"ZERO comments found across ALL {len(files)} source files in src/!")
