import os
import re

def find_fxml_literals():
    fxml_dir = 'src/main/resources/fxml'
    literals = []
    text_attr_pattern = re.compile(r'(?:text|promptText)\s*=\s*"([^"]+)"')
    
    for root, dirs, files in os.walk(fxml_dir):
        for f in files:
            if f.endswith('.fxml'):
                path = os.path.join(root, f)
                with open(path, 'r', encoding='utf-8') as fp:
                    for idx, line in enumerate(fp, 1):
                        matches = text_attr_pattern.findall(line)
                        for m in matches:
                            if not m.startswith('%') and not m.startswith('@') and not m.startswith('#') and len(m.strip()) > 1:
                                literals.append((path.replace('\\', '/'), idx, m.strip()))
    return literals

def find_java_literals():
    java_dir = 'src/main/java/com/prepai/controller'
    literals = []
    string_pattern = re.compile(r'setText\(\s*"([^"]+)"\s*\)')
    
    for root, dirs, files in os.walk(java_dir):
        for f in files:
            if f.endswith('.java'):
                path = os.path.join(root, f)
                with open(path, 'r', encoding='utf-8') as fp:
                    for idx, line in enumerate(fp, 1):
                        matches = string_pattern.findall(line)
                        for m in matches:
                            literals.append((path.replace('\\', '/'), idx, m.strip()))
    return literals

if __name__ == '__main__':
    fxml_lits = find_fxml_literals()
    java_lits = find_java_literals()
    print(f"Total FXML string literals found: {len(fxml_lits)}")
    print(f"Total Java controller setText literals found: {len(java_lits)}")
    print("\nSample FXML Literals:")
    for p, idx, text in fxml_lits[:15]:
        print(f"  {p}:{idx} -> \"{text}\"")
    print("\nSample Java Literals:")
    for p, idx, text in java_lits[:15]:
        print(f"  {p}:{idx} -> \"{text}\"")

