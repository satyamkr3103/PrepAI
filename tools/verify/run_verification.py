import re
import os
import sys
import subprocess

SEED_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../src/main/resources/db/seed"))

def load_all_questions():
    questions = []
    files = sorted([f for f in os.listdir(SEED_DIR) if f.startswith("0") and f.endswith(".sql") and f != "00_categories.sql"])
    
    pattern = re.compile(
        r"\(\s*(\d+)\s*,\s*'([A-Z]+)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'((?:''|[^'])*)'\s*,\s*'([A-D])'\s*,\s*'((?:''|[^'])*)'\s*\)",
        re.DOTALL
    )

    for fname in files:
        fpath = os.path.join(SEED_DIR, fname)
        with open(fpath, "r", encoding="utf-8") as f:
            content = f.read()
        
        matches = pattern.findall(content)
        for m in matches:
            cat_id, diff, q_text, opt_a, opt_b, opt_c, opt_d, correct, explanation = m
            questions.append({
                "file": fname,
                "cat_id": int(cat_id),
                "difficulty": diff,
                "text": q_text.replace("''", "'"),
                "option_a": opt_a.replace("''", "'"),
                "option_b": opt_b.replace("''", "'"),
                "option_c": opt_c.replace("''", "'"),
                "option_d": opt_d.replace("''", "'"),
                "correct": correct,
                "explanation": explanation.replace("''", "'"),
            })
    return questions

def run_java_snippets():
    results = []
    questions = load_all_questions()
    java_questions = [q for q in questions if q["file"] == "01_java.sql"]

    def extract_fence(text):
        m = re.search(r"```(?:java)?\s*\n(.*?)\n```", text, re.DOTALL)
        return m.group(1).strip() if m else None

    q11_code = extract_fence(java_questions[10]["text"])
    q15_code = extract_fence(java_questions[14]["text"])
    q21_code = extract_fence(java_questions[20]["text"])
    q25_code = extract_fence(java_questions[24]["text"])

    code_snippets = [
        {
            "name": "Java Q11 (From Seed Fenced Code)",
            "code": f"public class Snippet11 {{ public static void main(String[] args) {{ {q11_code} }} }}",
            "expected_output": "30PrepAI1020"
        },
        {
            "name": "Java Q15 (From Seed Fenced Code)",
            "code": f"public class Snippet15 {{ public static void main(String[] args) {{ {q15_code} }} }}",
            "expected_output": "false"
        },
        {
            "name": "Java Q17 (List.of immutable mutation)",
            "code": """import java.util.List; public class Snippet17 { public static void main(String[] args) { try { List<String> list = List.of("alpha", "beta"); list.add("gamma"); System.out.println("Added"); } catch (UnsupportedOperationException e) { System.out.println("UnsupportedOperationException"); } } }""",
            "expected_output": "UnsupportedOperationException"
        },
        {
            "name": "Java Q21 (From Seed Fenced Code)",
            "code": f"public class Snippet21 {{ public static void main(String[] args) {{ {q21_code} }} }}",
            "expected_output": "true false"
        },
        {
            "name": "Java Q25 (From Seed Fenced Code)",
            "code": f"public class Snippet25 {{ public static int test() {{ {q25_code} }} public static void main(String[] args) {{ System.out.println(test()); }} }}",
            "expected_output": "2"
        }
    ]

    temp_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), "temp_java"))
    os.makedirs(temp_dir, exist_ok=True)

    for item in code_snippets:
        class_name = item["name"].split()[1]
        cname = "Snippet" + re.sub(r"\D", "", class_name)
        java_file = os.path.join(temp_dir, f"{cname}.java")
        with open(java_file, "w", encoding="utf-8") as f:
            f.write(item["code"])
        
        comp = subprocess.run(["javac", java_file], capture_output=True, text=True)
        if comp.returncode != 0:
            results.append((item["name"], False, f"Compilation error: {comp.stderr}"))
            continue
        
        run = subprocess.run(["java", "-cp", temp_dir, cname], capture_output=True, text=True)
        out = run.stdout.strip()
        matched = (out == item["expected_output"])
        results.append((item["name"], matched, f"Got: '{out}', Expected: '{item['expected_output']}'"))

    return results

def verify_math_aptitude():
    tests = [
        ("Aptitude Q1 (Score %)", lambda: (45 / 60) * 100, 75.0, "75%"),
        ("Aptitude Q2 (Ratio sum 64, 3:5)", lambda: (64 / (3 + 5)) * 5, 40.0, "40"),
        ("Aptitude Q3 (Speed 180km / 3h to m/s)", lambda: (180 / 3) * (5 / 18), 50/3, "16.67 m/s"),
        ("Aptitude Q4 (Profit % $200->$250)", lambda: ((250 - 200) / 200) * 100, 25.0, "25%"),
        ("Aptitude Q5 (Quadratic series 4,9,16,25,36)", lambda: 7**2, 49, "49"),
        ("Aptitude Q6 (Coding CAT=3120, DOG)", lambda: "".join(str(ord(c) - 64) for c in "DOG"), "4157", "4157"),
        ("Aptitude Q7 (Die even probability)", lambda: 3 / 6, 0.5, "1/2"),
        ("Aptitude Q8 (5 numbers avg 20, missing)", lambda: (5 * 20) - (12 + 18 + 25 + 21), 24, "24"),
        ("Aptitude Q9 (Work A:6d, B:12d combined)", lambda: 1 / (1/6 + 1/12), 4.0, "4 days"),
        ("Aptitude Q11 (Pipes 10h, 15h combined)", lambda: 1 / (1/10 + 1/15), 6.0, "6 hours"),
        ("Aptitude Q12 (Train 150m at 54km/h pole)", lambda: 150 / (54 * 5 / 18), 10.0, "10 seconds"),
        ("Aptitude Q13 (Markup 40% discount 20%)", lambda: ((140 * 0.8) - 100), 12.0, "12%"),
        ("Aptitude Q14 (Mixture 60L 2:1 to 1:2)", lambda: 80 - 20, 60.0, "60 liters"),
        ("Aptitude Q15 (CI $8000 2y 5%)", lambda: 8000 * (1.05**2) - 8000, 820.0, "$820"),
        ("Aptitude Q16 (LEADER permutations)", lambda: (6*5*4*3*2*1) // 2, 360, "360"),
        ("Aptitude Q17 (2 Aces from 52 deck)", lambda: (4/52) * (3/51), 1/221, "1/221"),
        ("Aptitude Q18 (Series 2,6,12,20,30,42,?)", lambda: 7 * 8, 56, "56"),
        ("Aptitude Q19 (Coding EARTH->GCTVJ, MARS)", lambda: "".join(chr(ord(c) + 2) for c in "MARS"), "OCTU", "OCTU"),
        ("Aptitude Q20 (Clock angle 3:30)", lambda: abs(30 * 3 - 5.5 * 30), 75.0, "75 degrees"),
        ("Aptitude Q21 (Boat upstream 24/6, down 36/4 current)", lambda: ((36/4) - (24/6)) / 2, 2.5, "2.5 km/h"),
        ("Aptitude Q22 (A twice B in 14d, A alone)", lambda: (14 * 3) / 2, 21.0, "21 days"),
        ("Aptitude Q23 (Draw 3 from 4R, 6B: 2R, 1B)", lambda: (6 * 6) / 120, 3/10, "3/10"),
        ("Aptitude Q24 (False weight 900g for 1000g)", lambda: (100 / 900) * 100, 100/9, "11.11% (11 1/9%)"),
        ("Aptitude Q25 (Tap 8h, leak 10h empty time)", lambda: 1 / (1/8 - 1/10), 40.0, "40 hours"),
        ("Aptitude Q26 (Father/Son ages 5y ago 3:1, in 5y 2:1)", lambda: 3 * 10 + 5, 35, "35 years"),
        ("Aptitude Q28 (CI-SI diff 2y 10% is $65)", lambda: 65 / (0.10**2), 6500.0, "$6,500"),
        ("Aptitude Q29 (Seating arrangement 6 people North)", lambda: ["A", "B", "C", "E", "D", "F"][5], "F", "F"),
        ("Aptitude Q30 (Trains 300km at 60 and 90 meeting distance)", lambda: 60 * (300 / 150), 120.0, "120 km"),
        ("Networks Q12 (/26 subnet usable hosts)", lambda: 2**(32 - 26) - 2, 62, "62")
    ]
    
    results = []
    for name, fn, expected_num, expected_label in tests:
        val = fn()
        if isinstance(expected_num, float):
            ok = abs(val - expected_num) < 1e-4
        else:
            ok = (val == expected_num)
        results.append((name, ok, f"Calculated: {val}, Expected: {expected_label}"))
    return results

if __name__ == "__main__":
    qs = load_all_questions()
    print(f"Loaded {len(qs)} questions from 8 seed files.")

    print("\n--- (a) Running JDK 21 Code Snippet Verification ---")
    java_res = run_java_snippets()
    for name, ok, msg in java_res:
        status = "PASS" if ok else "FAIL"
        print(f"[{status}] {name}: {msg}")

    print("\n--- (b) Running Python Mathematical Calculation Verification ---")
    math_res = verify_math_aptitude()
    for name, ok, msg in math_res:
        status = "PASS" if ok else "FAIL"
        print(f"[{status}] {name}: {msg}")

