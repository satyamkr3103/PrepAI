import subprocess, tempfile, os

snippets = [
    ("Q11", "System.out.println(10 + 20 + \"PrepAI\" + 10 + 20);", "30PrepAI1020", "C"),
    ("Q15", "String s1 = new String(\"abc\"); String s2 = new String(\"abc\"); System.out.println(s1 == s2);", "false", "C"),
    ("Q21", "Integer a = 127, b = 127; Integer c = 128, d = 128; System.out.println((a == b) + \" \" + (c == d));", "true false", "A"),
    ("Q25", "class Test { static int test() { try { return 1; } finally { return 2; } } public static void main(String[] args) { System.out.println(test()); } }", "2", "A")
]

print("JAVA CODE VERIFICATION:")
for qid, code, expected, key in snippets:
    with tempfile.TemporaryDirectory() as td:
        src = os.path.join(td, "Test.java")
        with open(src, "w") as f:
            if "class Test" in code:
                f.write(code)
            else:
                f.write(f"public class Test {{ public static void main(String[] args) {{ {code} }} }}")
        
        # Compile
        cp = subprocess.run(["javac", src], capture_output=True, text=True)
        if cp.returncode != 0:
            print(f"{qid}: COMPILE ERROR {cp.stderr}")
            continue
        # Run
        rp = subprocess.run(["java", "-cp", td, "Test"], capture_output=True, text=True)
        actual = rp.stdout.strip()
        print(f"{qid}: Output = '{actual}' | Key = Option {key} ('{expected}') | Matches: {actual == expected}")

