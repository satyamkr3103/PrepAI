# PrepAI Demo Data Specification

## Purpose
`DemoDataSeeder` provides a reproducible, realistic simulation dataset designed specifically for viva demonstrations, assessment evaluations, and visual verification of dashboard performance metrics, score trends, and category distribution maps.

## Credentials
- **Account Type**: Demonstration Student Profile
- **Full Name**: Ananya Kumar
- **Email**: `demo@example.com`
- **Password**: `Demo1234`

## Execution Commands

### Standalone Demo Seeding
Seeds 23 chronological attempts into the local SQLite database if not already present:
```powershell
.\mvnw.cmd javafx:run "-Djavafx.args=--seed-demo"
```

### Combined with Developer Verification Controls
Enables demo seeding alongside developer shortcuts (Ctrl+Shift+D for theme switching, Ctrl+Shift+S for view toggling):
```powershell
.\mvnw.cmd javafx:run "-Djavafx.args='--dev --seed-demo'"
```

## Dataset Characteristics
- **Total Quizzes**: 23 completed attempts spanning the past 75 days in strict chronological order.
- **Questions**: Real MCQs fetched directly from `QuestionDao` across all 8 syllabus categories.
- **Deterministic Generation**: The seeder was NOT tuned to hit the Stitch mockup numbers. It uses a deterministic pseudo-random generator `new Random(42)` and category skill weights (DBMS 88%, Java/OOP 78%, DSA 75%, Algorithms 70%, Aptitude 66%, OS 58%, Computer Networks 45%) with a positive learning trajectory (+10% skill improvement over the 75-day span) rather than hardcoded mock preview values.
- **Computed Real Metrics (from SQLite)**:
  - Questions attempted (answered with non-null `selected_option`): `428` (out of 440 question slots across 23 attempts, 12 were unanswered)
  - Questions answered in last 7 days: `49` (from attempts 21, 22, and 23)
  - Quizzes completed: `23`
  - Overall average score: `74.42%` (displays formatted as `74%`; previous attempt-answer weighted average was `74.72%`)
  - Best attempt: `100.0%`, `HARD`, `DBMS`, submitted `2026-09-08T07:08:27Z`
  - Score history points (10 recent): `#14` (80.0%), `#15` (75.0%), `#16` (70.0%), `#17` (85.0%), `#18` (80.0%), `#19` (65.0%), `#20` (86.7%), `#21` (95.0%), `#22` (70.0%), `#23` (95.0%)
  - Subject map performance rows:
    1. DBMS: 96.4% (27/28) [STRONGEST]
    2. Algorithms: 86.1% (31/36)
    3. Object-Oriented Programming: 81.4% (35/43)
    4. Core Java: 80.0% (36/45)
    5. Quantitative Aptitude: 77.8% (28/36)
    6. Data Structures: 64.4% (29/45)
    7. Operating Systems: 56.3% (18/32)
    8. Computer Networks: 47.1% (16/34) [NEEDS WORK]
- **Time Limits**: Mix of 10, 20, and 30 questions (12:30, 25:00, and 37:30 time limits) at 75 seconds per question. Time taken ranges from 55% to 95% of the limit.
- **Auto-Submission**: Exactly 2 attempts (attempts #5 and #16) simulate time expiration auto-submission.
- **Recency**: The most recent attempt is stamped 3 hours prior to current execution, ensuring the dashboard "Today" date formatting is verified.
- **Idempotency**: Running `--seed-demo` multiple times detects existing records and safely logs `"Demo data already present"` without duplicates.

