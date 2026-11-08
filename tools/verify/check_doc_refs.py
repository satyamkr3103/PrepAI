import os
import re

DOC_FILES = ['README.md'] + [os.path.join('docs', f) for f in os.listdir('docs') if f.endswith('.md')]

def check_doc_references():
    path_pattern = re.compile(r'`([a-zA-Z0-9_\-\.\/]+\.[a-zA-Z0-9_\-]+)`')
    method_pattern = re.compile(r'`([A-Z][a-zA-Z0-9]+)#([a-zA-Z0-9_]+)`')
    
    missing_paths = []
    missing_methods = []
    checked_paths = 0
    checked_methods = 0

    known_virtual_paths = {
        'data/prepai.db', 'prepai.0.log', 'prepai.1.log', 'prepai-1.log', 'prepai-2.log',
        '00_categories.sql', '01_java.sql', '02_oop.sql', '03_dsa.sql', '04_algorithms.sql',
        '05_dbms.sql', '06_os.sql', '07_networks.sql', '08_aptitude.sql', 'schema.sql'
    }

    # Map class names to their file paths
    class_map = {}
    for root, dirs, files in os.walk('src'):
        for f in files:
            if f.endswith('.java'):
                cname = f[:-5]
                class_map[cname] = os.path.join(root, f)

    for doc in DOC_FILES:
        with open(doc, 'r', encoding='utf-8') as fp:
            content = fp.read()

        # Check paths
        for match in path_pattern.findall(content):
            # Ignore generic file patterns, extensions, version numbers
            if match.startswith('prepai.') or match.endswith('.log') or match.endswith('.db') or match in known_virtual_paths:
                continue
            if '/' in match or '\\' in match:
                checked_paths += 1
                norm = match.replace('\\', '/')
                if not os.path.exists(norm) and norm not in known_virtual_paths:
                    # check relative to doc
                    doc_rel = os.path.join(os.path.dirname(doc), norm)
                    if not os.path.exists(doc_rel):
                        missing_paths.append((doc, norm))

        # Check Class#method
        for cname, mname in method_pattern.findall(content):
            checked_methods += 1
            if cname in class_map:
                cpath = class_map[cname]
                with open(cpath, 'r', encoding='utf-8') as cp:
                    ctext = cp.read()
                if mname not in ctext:
                    missing_methods.append((doc, f"{cname}#{mname}"))
            else:
                missing_methods.append((doc, f"Class not found: {cname}"))

    return checked_paths, checked_methods, missing_paths, missing_methods

if __name__ == '__main__':
    n_paths, n_methods, bad_paths, bad_methods = check_doc_references()
    print(f"Checked {n_paths} file path references and {n_methods} Class#method references.")
    if bad_paths:
        print(f"\nMissing file paths ({len(bad_paths)}):")
        for doc, p in bad_paths:
            print(f"  {doc} -> {p}")
    else:
        print("All file path references exist!")

    if bad_methods:
        print(f"\nMissing methods ({len(bad_methods)}):")
        for doc, m in bad_methods:
            print(f"  {doc} -> {m}")
    else:
        print("All Class#method references exist!")

