import subprocess
import time
import os
import tempfile
import sys

temp_db = os.path.join(tempfile.gettempdir(), 'smoke_test.db')
if os.path.exists(temp_db):
    try:
        os.remove(temp_db)
    except Exception:
        pass

log_file = os.path.join(tempfile.gettempdir(), 'smoke_test.log')
if os.path.exists(log_file):
    try:
        os.remove(log_file)
    except Exception:
        pass

cmd = [r'.\mvnw.cmd', 'javafx:run', f'-Djavafx.args=--db={temp_db} --seed-demo']

print(f'Starting smoke test against {temp_db}...')
with open(log_file, 'w', encoding='utf-8') as out:
    proc = subprocess.Popen(cmd, stdout=out, stderr=subprocess.STDOUT, shell=True)
    time.sleep(12)
    poll_result = proc.poll()
    is_alive = poll_result is None
    print(f'Process alive after 12s: {is_alive}')
    subprocess.run(['taskkill', '/F', '/T', '/PID', str(proc.pid)], capture_output=True)

if not is_alive:
    print('Smoke test failed: Process exited prematurely!')
    sys.exit(1)

with open(log_file, 'r', encoding='utf-8', errors='replace') as f:
    content = f.read()

if 'Database ready: 240 questions in 8 categories' in content and 'Switched to full screen: SIGN_IN' in content:
    print('Smoke test PASSED: Application initialized, seeded demo data, and rendered SIGN_IN screen.')
    sys.exit(0)
else:
    print('Smoke test failed: Expected initialization logs missing!')
    print(content[:1000])
    sys.exit(1)
