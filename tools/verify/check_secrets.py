import re
import subprocess
import sys

PATTERN = re.compile(r"gsk_[A-Za-z0-9]{20,}")

def check_tracked_files():
    tracked = subprocess.check_output(["git", "ls-files"], text=True, encoding="utf-8").splitlines()
    violations = []
    for file_path in tracked:
        try:
            with open(file_path, "r", encoding="utf-8", errors="ignore") as f:
                content = f.read()
                matches = PATTERN.findall(content)
                if matches:
                    violations.append((file_path, matches))
        except Exception:
            continue
    return violations

def check_git_log():
    try:
        log_diff = subprocess.check_output(["git", "log", "-p", "--all"], text=True, encoding="utf-8", errors="ignore")
    except Exception as e:
        print(f"Error checking git log: {e}")
        return []
    matches = PATTERN.findall(log_diff)
    return matches

def main():
    tracked_violations = check_tracked_files()
    log_violations = check_git_log()
    
    failed = False
    if tracked_violations:
        failed = True
        print("SECRET CHECK FAILED: Pattern found in tracked files:")
        for path, matches in tracked_violations:
            print(f"  {path}: {len(matches)} secret match(es)")
    else:
        print("SECRET CHECK PASSED: No secrets found in tracked files.")
        
    if log_violations:
        failed = True
        print(f"SECRET CHECK FAILED: {len(log_violations)} secret match(es) found in git log history.")
    else:
        print("SECRET CHECK PASSED: No secrets found in git log history.")
        
    if failed:
        sys.exit(1)

if __name__ == "__main__":
    main()

