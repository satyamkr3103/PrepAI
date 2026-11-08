import sqlite3, glob, os

# Create temp db
db_file = "temp_demo_a1.db"
if os.path.exists(db_file):
    os.remove(db_file)

# We can run DemoDataSeeder through Java or execute seed and attempts

