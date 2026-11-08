import subprocess
import time
import os
import sys

log_file = "target/snapshot_run.log"
os.makedirs("target", exist_ok=True)

cmd = [
    r".\mvnw.cmd",
    "javafx:run",
    '-Djavafx.args=--snapshot'
]

print("Launching snapshot run...")
start_time = time.time()
with open(log_file, "w", encoding="utf-8") as out:
    proc = subprocess.Popen(cmd, stdout=out, stderr=subprocess.STDOUT, shell=True)
    try:
        proc.wait(timeout=180)
    except subprocess.TimeoutExpired:
        print("Snapshot run timed out after 180s. Killing process tree...")
        subprocess.run(["taskkill", "/F", "/T", "/PID", str(proc.pid)], capture_output=True)

elapsed = time.time() - start_time
print(f"Snapshot run completed in {elapsed:.2f}s with return code {proc.returncode}")

if os.path.exists(log_file):
    with open(log_file, "r", encoding="utf-8", errors="replace") as f:
        lines = f.readlines()
        parity_lines = [l.strip() for l in lines if "PARITY_CHECK" in l]
        print("\n=== PARITY CHECK RESULTS ===")
        for pl in parity_lines:
            print(pl)
        snapshot_lines = [l.strip() for l in lines if "Captured snapshot:" in l]
        print(f"\nTotal snapshots captured: {len(snapshot_lines)}")
        print("\nLast 20 log lines:")
        for l in lines[-20:]:
            print(l.rstrip())

