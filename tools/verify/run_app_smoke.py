import subprocess
import time
import os

db_path = "target/manual_test.db"
log_path = "target/app_smoke.log"

if os.path.exists(db_path):
    try: os.remove(db_path)
    except: pass

if os.path.exists(log_path):
    try: os.remove(log_path)
    except: pass

cmd = [
    r".\mvnw.cmd",
    "javafx:run",
    f"-Djavafx.args=--dev --db={db_path}"
]

print("Launching PrepAI with Start-Process equivalent...")
with open(log_path, "w", encoding="utf-8") as out:
    proc = subprocess.Popen(cmd, stdout=out, stderr=subprocess.STDOUT, shell=True)
    time.sleep(14)
    # kill process tree
    subprocess.run(["taskkill", "/F", "/T", "/PID", str(proc.pid)], capture_output=True)

print("First 25 lines of console output:")
with open(log_path, "r", encoding="utf-8", errors="replace") as f:
    lines = [f.readline() for _ in range(25)]
    for idx, l in enumerate(lines):
        print(f"{idx+1:>2}: {l.rstrip()}")

