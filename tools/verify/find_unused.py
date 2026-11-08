import os
import re
import glob

def find_unused():
    print("=" * 80)
    print("UNUSED CANDIDATES AUDIT")
    print("=" * 80)

    # 1. UNUSED IMPORTS
    unused_imports = []
    java_files = glob.glob("src/**/*.java", recursive=True)
    for jf in java_files:
        with open(jf, "r", encoding="utf-8") as f:
            lines = f.readlines()
        
        # separate package/import lines from body
        import_lines = []
        body_lines = []
        in_imports = True
        for line in lines:
            trimmed = line.strip()
            if trimmed.startswith("import "):
                import_lines.append(trimmed)
            elif in_imports and (trimmed.startswith("package ") or not trimmed or trimmed.startswith("//")):
                continue
            else:
                in_imports = False
                body_lines.append(line)
        
        body_text = "".join(body_lines)
        for imp in import_lines:
            # handle import static and regular import
            m = re.match(r"import\s+(?:static\s+)?([\w.]+)\.(\w+|\*);", imp)
            if m:
                target = m.group(2)
                if target != "*":
                    # Check if target appears in body
                    if not re.search(r"\b" + re.escape(target) + r"\b", body_text):
                        unused_imports.append((jf, imp, target))

    print(f"\n1. UNUSED IMPORTS ({len(unused_imports)} found):")
    for jf, imp, target in unused_imports:
        print(f"  {jf}: {imp} (symbol '{target}')")

    # 2. UNUSED PRIVATE MEMBERS IN src/main
    # Collect all fx:id and onAction handlers from FXML
    fxml_files = glob.glob("src/main/resources/**/*.fxml", recursive=True)
    fxml_fx_ids = set()
    fxml_handlers = set()
    for ff in fxml_files:
        with open(ff, "r", encoding="utf-8") as f:
            c = f.read()
        for fid in re.findall(r'fx:id="([^"]+)"', c):
            fxml_fx_ids.add(fid)
        for h in re.findall(r'#(?:onAction|onKeyPressed|onMouseClicked|onKeyReleased)="([^"]+)"', c):
            fxml_handlers.add(h)
        for h in re.findall(r'on\w+="\#([^"]+)"', c):
            fxml_handlers.add(h)

    unused_private_members = []
    main_java_files = glob.glob("src/main/java/**/*.java", recursive=True)
    for jf in main_java_files:
        with open(jf, "r", encoding="utf-8") as f:
            content = f.read()

        # Find private fields
        for m in re.finditer(r'private\s+(?:static\s+)?(?:final\s+)?[\w<>,.?\[\]]+\s+(\w+)\s*(?:=|;)', content):
            name = m.group(1)
            # check @FXML preceding
            decl_start = m.start()
            preceding = content[max(0, decl_start - 100):decl_start]
            if "@FXML" in preceding or name in fxml_fx_ids or name == "serialVersionUID":
                continue
            # count occurrences in content
            occurrences = len(re.findall(r'\b' + re.escape(name) + r'\b', content))
            if occurrences <= 1:
                unused_private_members.append((jf, "field", name))

        # Find private methods
        for m in re.finditer(r'private\s+(?:static\s+)?[\w<>,.?\[\]]+\s+(\w+)\s*\([^)]*\)\s*\{', content):
            name = m.group(1)
            decl_start = m.start()
            preceding = content[max(0, decl_start - 100):decl_start]
            if "@FXML" in preceding or name in fxml_handlers:
                continue
            occurrences = len(re.findall(r'\b' + re.escape(name) + r'\b', content))
            if occurrences <= 1:
                unused_private_members.append((jf, "method", name))

    print(f"\n2. UNUSED PRIVATE MEMBERS ({len(unused_private_members)} found):")
    for jf, kind, name in unused_private_members:
        print(f"  {jf}: private {kind} '{name}'")

    # 3. UNUSED MESSAGES CONSTANTS
    unused_messages = []
    messages_file = "src/main/java/com/prepai/util/Messages.java"
    with open(messages_file, "r", encoding="utf-8") as f:
        msg_content = f.read()

    msg_constants = re.findall(r'public\s+static\s+final\s+String\s+(\w+)\s*=', msg_content)
    all_source_files = glob.glob("src/**/*.java", recursive=True) + glob.glob("src/**/*.fxml", recursive=True)
    all_other_content = ""
    for sf in all_source_files:
        if os.path.abspath(sf) != os.path.abspath(messages_file):
            with open(sf, "r", encoding="utf-8") as f:
                all_other_content += f.read() + "\n"

    for c in msg_constants:
        if not re.search(r'\b' + re.escape(c) + r'\b', all_other_content):
            unused_messages.append(c)

    print(f"\n3. UNUSED MESSAGES CONSTANTS ({len(unused_messages)} found):")
    for c in unused_messages:
        print(f"  Messages.{c}")

    # 4. CLASSES AND METHODS IN src/main REFERENCED NOWHERE
    main_classes = {}
    for jf in main_java_files:
        rel = os.path.relpath(jf, "src/main/java")
        cls_name = os.path.splitext(os.path.basename(jf))[0]
        main_classes[cls_name] = jf

    all_main_text = ""
    for jf in main_java_files:
        with open(jf, "r", encoding="utf-8") as f:
            all_main_text += f.read() + "\n"

    all_test_text = ""
    for jf in glob.glob("src/test/**/*.java", recursive=True):
        with open(jf, "r", encoding="utf-8") as f:
            all_test_text += f.read() + "\n"

    all_fxml_text = ""
    for ff in fxml_files:
        with open(ff, "r", encoding="utf-8") as f:
            all_fxml_text += f.read() + "\n"

    unused_classes = []
    used_only_by_tests_classes = []
    for cls, jf in main_classes.items():
        # count references in other main files
        in_main_matches = len(re.findall(r'\b' + re.escape(cls) + r'\b', all_main_text))
        # inside its own file it will match at least once (the class declaration)
        with open(jf, "r", encoding="utf-8") as f:
            own_matches = len(re.findall(r'\b' + re.escape(cls) + r'\b', f.read()))
        external_main = in_main_matches - own_matches
        in_fxml = len(re.findall(r'\b' + re.escape(cls) + r'\b', all_fxml_text))
        in_test = len(re.findall(r'\b' + re.escape(cls) + r'\b', all_test_text))

        if external_main == 0 and in_fxml == 0:
            if in_test > 0:
                used_only_by_tests_classes.append((cls, jf, in_test))
            else:
                unused_classes.append((cls, jf))

    print(f"\n4A. CLASSES REFERENCED NOWHERE IN src/main OR FXML ({len(unused_classes)} found):")
    for cls, jf in unused_classes:
        print(f"  {cls} ({jf})")

    print(f"\n4B. CLASSES USED ONLY BY TESTS ({len(used_only_by_tests_classes)} found):")
    for cls, jf, cnt in used_only_by_tests_classes:
        print(f"  {cls} ({jf}) - {cnt} refs in tests")

    # Methods in src/main referenced nowhere
    # Check public utility methods or unused methods in classes
    unused_methods_nowhere = []
    used_only_by_test_methods = []

    # Check specific candidate classes (like LoggingConfig, Icons, WindowSizing, ErrorReporter, TimeUtil, DisplayFormat, etc.)
    for jf in main_java_files:
        with open(jf, "r", encoding="utf-8") as f:
            content = f.read()
        # Find public static or instance methods
        for m in re.finditer(r'public\s+(?:static\s+)?[\w<>,.?\[\]]+\s+(\w+)\s*\(([^)]*)\)', content):
            mname = m.group(1)
            params = m.group(2)
            if mname in {"main", "init", "start", "stop", "initialize", "onInit", "equals", "hashCode", "toString", "values", "valueOf"}:
                continue
            if "@Override" in content[max(0, m.start()-50):m.start()]:
                continue
            if "@FXML" in content[max(0, m.start()-50):m.start()] or mname in fxml_handlers:
                continue
            
            # Check occurrences outside this file
            with open(jf, "r", encoding="utf-8") as f_own:
                own_cnt = len(re.findall(r'\b' + re.escape(mname) + r'\b', f_own.read()))
            main_cnt = len(re.findall(r'\b' + re.escape(mname) + r'\b', all_main_text)) - own_cnt
            fxml_cnt = len(re.findall(r'\b' + re.escape(mname) + r'\b', all_fxml_text))
            test_cnt = len(re.findall(r'\b' + re.escape(mname) + r'\b', all_test_text))

            if main_cnt == 0 and fxml_cnt == 0:
                if test_cnt > 0:
                    used_only_by_test_methods.append((os.path.basename(jf), mname, test_cnt))
                else:
                    unused_methods_nowhere.append((os.path.basename(jf), mname))

    print(f"\n4C. METHODS REFERENCED NOWHERE ({len(unused_methods_nowhere)} found):")
    for cname, mname in unused_methods_nowhere:
        print(f"  {cname}#{mname}")

    print(f"\n4D. METHODS USED ONLY BY TESTS ({len(used_only_test_methods := used_only_by_test_methods[:25])} sampled of {len(used_only_by_test_methods)}):")
    for cname, mname, cnt in used_only_test_methods:
        print(f"  {cname}#{mname} ({cnt} refs in tests)")

    # 5. ICON DEFINITIONS IN Icons NEVER USED
    icons_file = "src/main/java/com/prepai/util/Icons.java"
    unused_icons = []
    if os.path.exists(icons_file):
        with open(icons_file, "r", encoding="utf-8") as f:
            ic = f.read()
        icon_types = re.findall(r'(\b[A-Z_]{3,}\b)', ic[ic.find("enum IconType"):ic.find("}")])
        all_code = all_main_text + all_test_text + all_fxml_text
        for it in icon_types:
            matches = len(re.findall(r'\b' + re.escape(it) + r'\b', all_code))
            # In Icons.java it appears once in enum definition and once in switch case
            if matches <= 2:
                unused_icons.append(it)

    print(f"\n5. ICON DEFINITIONS IN Icons NEVER USED ({len(unused_icons)} found):")
    for it in unused_icons:
        print(f"  Icons.IconType.{it}")

    # 6. FXML FILES NEVER LOADED
    unused_fxml = []
    all_code_for_fxml = all_main_text + all_test_text
    for ff in fxml_files:
        bname = os.path.basename(ff)
        if bname not in all_code_for_fxml:
            unused_fxml.append(ff)

    print(f"\n6. FXML FILES NEVER LOADED ({len(unused_fxml)} found):")
    for ff in unused_fxml:
        print(f"  {ff}")

    # 7. RESOURCE FILES NEVER REFERENCED
    all_res = glob.glob("src/main/resources/**/*.*", recursive=True)
    unused_res = []
    all_search_text = all_main_text + all_test_text + all_fxml_text
    # add CSS text to search text for fonts, etc.
    for cf in glob.glob("src/main/resources/**/*.css", recursive=True):
        with open(cf, "r", encoding="utf-8") as f:
            all_search_text += f.read() + "\n"

    for rf in all_res:
        bname = os.path.basename(rf)
        if bname not in all_search_text:
            unused_res.append(rf)

    print(f"\n7. RESOURCE FILES NEVER REFERENCED ({len(unused_res)} found):")
    for rf in unused_res:
        print(f"  {rf}")

    # 8. CSS SELECTORS WITH ZERO REFERENCES
    css_files = ["src/main/resources/css/components.css", "src/main/resources/css/theme-light.css", "src/main/resources/css/theme-dark.css"]
    css_classes = set()
    for cf in css_files:
        if os.path.exists(cf):
            with open(cf, "r", encoding="utf-8") as f:
                c_content = f.read()
            for cls in re.findall(r'\.([a-zA-Z0-9_-]+)', c_content):
                # ignore pseudo-classes/elements or digit-only
                if not cls.startswith("fx-") and not cls in {"root", "null"}:
                    css_classes.add(cls)

    # Search in FXML styleClass and Java getStyleClass
    unused_css = []
    for cls in sorted(css_classes):
        # check if appears in all_fxml_text or all_main_text
        if not re.search(r'\b' + re.escape(cls) + r'\b', all_fxml_text) and not re.search(r'\b' + re.escape(cls) + r'\b', all_main_text):
            unused_css.append(cls)

    print(f"\n8. CSS SELECTORS WITH ZERO REFERENCES IN FXML/JAVA ({len(unused_css)} found):")
    for cls in unused_css[:30]:
        print(f"  .{cls}")
    if len(unused_css) > 30:
        print(f"  ... and {len(unused_css) - 30} more")

    # 9. STRAY FILES
    stray_files = []
    for root, dirs, files in os.walk("."):
        if any(x in root for x in [".git", "target", ".idea", ".vscode", "dist"]):
            continue
        for f in files:
            p = os.path.join(root, f)
            if f.endswith((".pyc", ".log", ".tmp", ".bak", ".swp")):
                stray_files.append(p)
            elif "smoke" in f or "temp" in f or "test_" in f:
                if not p.startswith(".\\src"):
                    stray_files.append(p)

    print(f"\n9. STRAY CANDIDATE FILES ({len(stray_files)} found):")
    for sf in stray_files:
        print(f"  {sf}")

if __name__ == "__main__":
    find_unused()
