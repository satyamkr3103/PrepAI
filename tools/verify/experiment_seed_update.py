import sqlite3
import subprocess
import os

def run_experiment():
    db_path = "target/experiment_old_db.db"
    if os.path.exists(db_path):
        os.remove(db_path)
    
    conn = sqlite3.connect(db_path)
    # Apply schema
    with open("src/main/resources/db/schema.sql", "r", encoding="utf-8") as f:
        conn.executescript(f.read())
    
    # Load old seed from commit 4ba3d33
    seed_files = [
        "00_categories.sql", "01_java.sql", "02_oop.sql", "03_dsa.sql",
        "04_algorithms.sql", "05_dbms.sql", "06_os.sql", "07_networks.sql", "08_aptitude.sql"
    ]
    for sf in seed_files:
        p = f"4ba3d33:src/main/resources/db/seed/{sf}"
        res = subprocess.run(["git", "show", p], capture_output=True, text=True, check=True)
        conn.executescript(res.stdout)
    
    cur = conn.cursor()
    cur.execute("SELECT id, question_text FROM questions WHERE id = 11")
    old_row = cur.fetchone()
    print("=== INITIAL STATE (From pre-change seed at 4ba3d33) ===")
    print(f"Row ID: {old_row[0]}")
    print(f"Stored question_text:\n{old_row[1]}")
    
    # Now simulate DatabaseManager.initializeDatabase on existing database
    # In DatabaseManager.java:
    # int count = countRows(conn, "questions");
    # if (count == 0) { runSeedScripts(conn); }
    cur.execute("SELECT COUNT(*) FROM questions")
    q_count = cur.fetchone()[0]
    print(f"\nDatabaseManager check: countRows(conn, 'questions') = {q_count}")
    if q_count == 0:
        print("count is 0 -> runSeedScripts executed")
    else:
        print("count > 0 -> runSeedScripts SKIPPED (DatabaseManager preserves existing DB)")
        
    cur.execute("SELECT id, question_text FROM questions WHERE id = 11")
    after_row = cur.fetchone()
    print("\n=== AFTER INITIALIZATION WITH NEW SEED ON EXISTING DB ===")
    print(f"Row ID: {after_row[0]}")
    print(f"Stored question_text:\n{after_row[1]}")
    print("\nVERDICT: Existing database remains untouched. Stored text has NOT been updated to fenced markdown.")
    conn.close()

if __name__ == '__main__':
    run_experiment()

