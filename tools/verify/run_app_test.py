import subprocess
import time
import os

log_file = "target/app_stdout.log"
os.makedirs("target", exist_ok=True)

cmd = [
    r".\mvnw.cmd",
    "javafx:run",
    '-Djavafx.args=--dev --db=target/manual_test.db --seed-demo'
]

print("Launching app...")
with open(log_file, "w", encoding="utf-8") as out:
    proc = subprocess.Popen(cmd, stdout=out, stderr=subprocess.STDOUT, shell=True)
    time.sleep(12)
    # Terminate process tree
    subprocess.run(["taskkill", "/F", "/T", "/PID", str(proc.pid)], capture_output=True)

print("App finished. Reading first 25 lines of log:")
if os.path.exists(log_file):
    with open(log_file, "r", encoding="utf-8", errors="replace") as f:
        lines = f.readlines()
        for i, line in enumerate(lines[:25]):
            print(f"{i+1:2d}: {line.rstrip()}")

