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
- **Performance Modeling**: Category-weighted skill probabilities (DBMS 88%, Java/OOP 78%, DSA 75%, Algorithms 70%, Aptitude 66%, OS 58%, Computer Networks 45%) with a positive learning trajectory (+10% skill improvement over the 75-day span).
- **Time Limits**: Mix of 10, 20, and 30 questions (12:30, 25:00, and 37:30 time limits) at 75 seconds per question. Time taken ranges from 55% to 95% of the limit.
- **Auto-Submission**: Exactly 2 attempts (attempts #5 and #16) simulate time expiration auto-submission.
- **Recency**: The most recent attempt is stamped 3 hours prior to current execution, ensuring the dashboard "Today" date formatting is verified.
- **Idempotency**: Running `--seed-demo` multiple times detects existing records and safely logs `"Demo data already present"` without duplicates.

