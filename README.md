# PrepAI - Technical Interview Preparation Platform

PrepAI is an offline JavaFX 21 desktop application designed for students and engineering graduates preparing for technical placement exams and software engineering interviews. It provides a focused, distraction-free environment for practicing multiple-choice questions across eight core computer science and aptitude subjects, tracking detailed performance analytics, and reviewing question explanations.

All user data, quiz history, and question banks are stored locally in an embedded SQLite database (`data/prepai.db`), requiring no external server connection or cloud subscription.

> [!NOTE]
> **Honest Architecture Note:** PrepAI is a standalone local desktop application built with JavaFX and SQLite. It does **not** run artificial intelligence, machine learning or large language models. The "Mock Interview" module in the sidebar is an architectural roadmap placeholder that outlines how conversational interview simulations will be integrated in future phases.

---

## Features & Module Status

### Implemented Modules

| Module | Status | Description |
|---|---|---|
| **Authentication** | Completed | User registration and login with cryptographically secure PBKDF2 password hashing (600,000 iterations), salt generation, and input validation. |
| **Application Shell** | Completed | Persistent navigation header, active session management, user profile chip, instant Light/Dark theme switching, and secure sign-out. |
| **Dashboard** | Completed | At-a-glance performance metrics (Questions Attempted, 7-Day Activity, Total Quizzes, Average Score, Best Score), Quick Practice launch, Recent Activity feed, and Subject Mastery progress cards. |
| **Practice Setup** | Completed | Customizable quiz configuration: select from 8 subjects, choose difficulty (`EASY`, `MEDIUM`, `HARD`), and choose question count (10, 20, or 30 questions). |
| **Active Quiz Engine** | Completed | Timed quiz engine with monotonic nanosecond deadline countdown (`System.nanoTime()`), question navigation grid, answer preservation, double-submission protection (`SubmitGuard`), manual submission confirmation dialog, and automatic submission upon timer expiration. |
| **Quiz Results** | Completed | Immediate post-quiz score breakdown (score percentage, correct, wrong, unanswered), comparison against historical average score, and direct navigation to detailed answer review. |
| **Answer Review** | Completed | Complete question audit showing the student's chosen answer, the correct answer, question status (Correct, Incorrect, Unanswered), and detailed explanations. |
| **Past Attempts** | Completed | Paginated attempt history (10 per page) with multi-column sorting (Date, Score, Question Count, Time Taken), category and difficulty filters, and historical review drill-down. |
| **Progress Analytics** | Completed | Deep-dive metrics including overall statistics, score distribution histogram (0–49%, 50–69%, 70–84%, 85–100%), per-category accuracy cards with mastery tiers, and a 10-attempt score trend chart. |
| **Settings** | Completed | User profile details, theme preference selection (Light/Dark) persisted to SQLite, database storage path, schema version information, and software details. |

### Planned Modules (Roadmap)

| Feature | Status | Description |
|---|---|---|
| **Mock Interview** | Planned (Placeholder) | Conversational mock technical interview module with automated follow-up questioning based on candidate responses. Currently presented as an informative architecture placeholder. |
| **AI Explanation Generator** | Planned | Integration with local or cloud-based LLM APIs to generate dynamic, contextual hints for challenging questions. |
| **Adaptive Difficulty** | Planned | Algorithmic question difficulty calibration based on live student response accuracy. |
| **Performance Export** | Planned | Export attempt history and analytics summaries to PDF and CSV formats. |

---

## Screen Overview

| Screen | Description |
|---|---|
| `SIGN_IN` | Welcome screen with email/password authentication, validation errors, and link to account creation. |
| `CREATE_ACCOUNT` | Registration screen validating full name, valid email format, and password criteria (minimum 8 characters with letters and numbers). |
| `DASHBOARD` | Main overview showing 5 key performance metrics, quick practice CTA, recent quiz attempts, and subject mastery breakdown. |
| `PRACTICE_SETUP` | Configuration screen with 8 subject cards, 3 difficulty levels, and 3 question count options (10, 20, 30). |
| `ACTIVE_QUIZ` | Focus view with running countdown timer, question card, option selectors, question navigator bar, and submit action. |
| `QUIZ_RESULTS` | Summary view with radial score presentation, performance comparison banner, score breakdown, and review link. |
| `ANSWER_REVIEW` | Audit view enabling navigation through all quiz questions with correct/chosen badges and technical explanations. |
| `PAST_ATTEMPTS` | History table with sorting by date, score, questions, and time, difficulty filter, and category filter. |
| `ANALYTICS` | Comprehensive charts: KPI summary, score distribution histogram, subject accuracy tiles, and recent score trendline. |
| `SETTINGS` | User profile details, persisted light/dark theme switcher, database file path, and about information. |
| `MOCK_INTERVIEW` | Architectural placeholder screen detailing future interactive conversational interview features. |

---

## Technology Stack

The project relies strictly on the standard Java 21 platform, official JavaFX desktop UI libraries, and the Xerial SQLite JDBC driver. No heavy third-party framework or dependency injection container is used.

| Component | Technology | Version | Purpose |
|---|---|---|---|
| **Runtime Environment** | OpenJDK | 21 (LTS) | Core Java execution environment |
| **Desktop UI Toolkit** | OpenJFX Controls | 21.0.13 | UI controls and layout containers |
| **UI Markup** | OpenJFX FXML | 21.0.13 | Declarative view layouts |
| **Graphics Engine** | OpenJFX Graphics | 21.0.13 | Windowing, scene graph, and CSS rendering |
| **Database Engine** | SQLite JDBC (Xerial) | 3.54.1.0 | Embedded relational database engine |
| **Testing Framework** | JUnit Jupiter | 5.14.4 | Unit and integration test execution |
| **Build System** | Apache Maven | 3.9+ | Dependency management and build lifecycle |
| **Compiler Plugin** | maven-compiler-plugin | 3.16.0 | Java 21 compilation |
| **Test Runner** | maven-surefire-plugin | 3.6.1 | Test discovery and execution |
| **JavaFX Plugin** | javafx-maven-plugin | 0.0.8 | Application execution plugin |

---

## System Requirements

- **Operating System:** Windows 10/11 (64-bit), macOS 12+ (Intel / Apple Silicon), or Linux (x86_64).
- **Java Development Kit:** JDK 21 or later installed and configured on your system `PATH` (`java -version`).
- **Build Tool:** Apache Maven 3.9+ (or use the provided `./mvnw` / `.\mvnw.cmd` Maven wrapper).
- **Minimum Display Resolution:** 1100 x 680 pixels.

---

## How to Run

### 1. Compile the Application

Using the included Maven wrapper:

```bash
# Windows
.\mvnw.cmd clean compile

# Linux / macOS
./mvnw clean compile
```

### 2. Launch the Application

#### Standard Launch
Launches the application using the local database `data/prepai.db`. If the database does not exist, schema initialization and question seeds (240 questions across 8 categories) execute automatically.

```bash
# Windows
.\mvnw.cmd javafx:run

# Linux / macOS
./mvnw javafx:run
```

#### Demo Launch (Pre-seeded with Sample Student Data)
Launches the application and automatically seeds a comprehensive student profile (`Ananya Kumar`) with 23 past quiz attempts spanning 75 days, complete category coverage, and realistic score distributions.

```bash
# Windows
.\mvnw.cmd javafx:run -Djavafx.args="--seed-demo"

# Linux / macOS
./mvnw javafx:run -Djavafx.args="--seed-demo"
```

---

## Command-Line Launch Options

| Flag | Argument | Description |
|---|---|---|
| `--seed-demo` | *(none)* | Automatically populates the database with demo user `Ananya Kumar` and 23 past attempts. |
| `--seconds-per-question=N` | Integer (e.g. `2`) | Sets custom countdown duration per question (useful for verifying timer expiration and auto-submit behavior). |
| `--db=<path>` | File Path | Overrides the default SQLite database path (`data/prepai.db`) with a custom file location. |

### Demo Credentials

When launched with `--seed-demo`, you can sign in using:
- **Email:** `demo@example.com`
- **Password:** `Demo1234`
- **User Name:** Ananya Kumar

---

## Running the Automated Test Suite

PrepAI includes an automated test suite comprising unit tests, DAO integrity tests, service logic tests, concurrency tests, and full end-to-end user journey tests.

```bash
# Windows
.\mvnw.cmd clean test

# Linux / macOS
./mvnw clean test
```

### Test Suite Summary
- **Total Test Classes:** 42
- **Total Test Cases:** 185
- **Failures / Errors:** 0

The test suite covers:
- Complete database schema creation and foreign key cascade enforcement.
- Question bank seed integrity (240 questions verified across all 8 subjects).
- Cryptographic password hashing and constant-time verification.
- Monotonic quiz timer countdown and auto-submission synchronization.
- Atomic attempt transaction persistence across relational tables.
- Window sizing constraints, navigation access policy, and error dialog messaging.
- Full end-to-end flow: registration -> login -> practice setup -> quiz execution -> answer review -> analytics verification -> theme toggle.

---

## Project Structure

```
PrepAI/
  .gitattributes
  .gitignore
  mvnw
  mvnw.cmd
  pom.xml
  README.md
  .mvn/
    wrapper/
      maven-wrapper.properties
  data/
    prepai.db (created on first run)
    logs/
      prepai-1.log
      prepai-2.log
  docs/
    code-walkthrough.md
    database.md
    demo-data.md
    project-facts.md
    proofreading-sample.md
    question-bank.md
    seed-verification.md
    simplify-report.md
    sql-reference.md
    ui-spec.md
    viva-notes.md
  src/
    main/
      java/
        com/
          prepai/
            PrepAIApp.java
            component/
              ModalOverlay.java
              QuestionTextView.java
            config/
              AppConfig.java
              AppContext.java
              LaunchOptions.java
            controller/
              BaseController.java
              analytics/
                ProgressAnalyticsController.java
              attempts/
                PastAttemptsController.java
              auth/
                CreateAccountController.java
                SignInController.java
              dashboard/
                DashboardController.java
              mock/
                MockInterviewController.java
              practice/
                PracticeSetupController.java
              quiz/
                ActiveQuizController.java
                QuizResultsController.java
                SubmitGuard.java
              review/
                AnswerReviewController.java
              settings/
                SettingsController.java
              shell/
                AppShellController.java
            dao/
              AnalyticsDao.java
              CategoryDao.java
              QuestionDao.java
              QuizAttemptDao.java
              UserDao.java
              UserPreferenceDao.java
              sqlite/
                SqliteAnalyticsDao.java
                SqliteCategoryDao.java
                SqliteQuestionDao.java
                SqliteQuizAttemptDao.java
                SqliteUserDao.java
                SqliteUserPreferenceDao.java
            database/
              DatabaseManager.java
              DemoDataSeeder.java
            exception/
              AuthenticationException.java
              DatabaseException.java
              PrepAIException.java
              QuizException.java
              ValidationException.java
            model/
              AnalyticsData.java
              AnswerOption.java
              AttemptAnswer.java
              AttemptSort.java
              AttemptSummary.java
              Category.java
              CategoryPerformance.java
              Difficulty.java
              HistoryPage.java
              HistoryQuery.java
              McqQuestion.java
              OverallStats.java
              Question.java
              QuizAttempt.java
              QuizConfiguration.java
              QuizSession.java
              ScoreDistribution.java
              ScoreResult.java
              Screen.java
              SubjectAccuracy.java
              Theme.java
              TimelinePoint.java
              User.java
              UserPreference.java
            service/
              AnalyticsService.java
              AttemptService.java
              AuthService.java
              DashboardService.java
              PracticeService.java
              QuizService.java
              QuizTimer.java
              ScoreCalculator.java
              SessionManager.java
              SettingsService.java
            util/
              AccessPolicy.java
              AppExecutor.java
              AsyncLoader.java
              DisplayFormat.java
              ErrorMessages.java
              ErrorReporter.java
              FontLoader.java
              HistorySortHelper.java
              Icons.java
              LoggingConfig.java
              Messages.java
              PasswordHasher.java
              PasswordRules.java
              ReviewNavigator.java
              ScoreComparison.java
              ScoreRange.java
              ScreenNavigator.java
              SubjectRanking.java
              ThemeManager.java
              ThemeSaveCoordinator.java
              TimeUtil.java
              Validator.java
              WindowSizing.java
      resources/
        css/
          components.css
          theme-dark.css
          theme-light.css
        db/
          schema.sql
          seed/
            00_categories.sql
            01_java.sql
            02_oop.sql
            03_dsa.sql
            04_algorithms.sql
            05_dbms.sql
            06_os.sql
            07_networks.sql
            08_aptitude.sql
        fonts/
          Geist-Medium.ttf
          Geist-Regular.ttf
          Geist-SemiBold.ttf
          JetBrainsMono-Medium.ttf
          JetBrainsMono-Regular.ttf
          Newsreader-Italic.ttf
          Newsreader-Medium.ttf
          Newsreader-Regular.ttf
          Newsreader-SemiBold.ttf
          OFL.txt
        fxml/
          analytics/
            analytics.fxml
          attempts/
            past-attempts.fxml
          auth/
            create-account.fxml
            sign-in.fxml
          dashboard/
            dashboard.fxml
          mock/
            mock-interview.fxml
          practice/
            practice-setup.fxml
          quiz/
            active-quiz.fxml
            answer-review.fxml
            quiz-results.fxml
          settings/
            settings.fxml
          shell/
            app-shell.fxml
    test/
      java/
        com/
          prepai/
            EndToEndFlowTest.java
            config/
              LaunchOptionsTest.java
            controller/
              mock/
                MockInterviewContentTest.java
              quiz/
                SaveFailureRetryTest.java
                SubmitGuardTest.java
            dao/
              AnalyticsDaoTest.java
              DaoIntegrityTest.java
              QuizAttemptDaoPagingTest.java
            database/
              DemoDataSeederTest.java
              SchemaInitTest.java
              SeedValidationTest.java
              SqlScriptRunnerTest.java
              StartupFailureTest.java
            model/
              NavigationStateResetTest.java
              QuizSessionTest.java
            service/
              AnalyticsServiceTest.java
              AttemptServiceTest.java
              AuthServiceTest.java
              DashboardServiceTest.java
              FastTimerProofTest.java
              PracticeServiceTest.java
              QuizServiceTest.java
              QuizTimerTest.java
              ScoreCalculatorTest.java
              SessionManagerTest.java
              SettingsServiceTest.java
            util/
              AccessPolicyTest.java
              AppShutdownTest.java
              DisplayFormatTest.java
              ErrorMessagesTest.java
              FontLoaderTest.java
              HistorySortHelperTest.java
              PasswordHasherTest.java
              PasswordRulesTest.java
              ReviewNavigatorTest.java
              ScoreComparisonTest.java
              ScoreRangeTest.java
              SubjectRankingTest.java
              ThemeSaveCoordinatorTest.java
              TimeUtilTest.java
              ValidatorTest.java
              WindowSizingTest.java
  tools/
    verify/
      check_comments.py
      check_jargon.py
      generate_proofreading_sample.py
      project_facts.py
      run_verification.py
```

---

## Architecture Overview

PrepAI adheres to a clean layered architecture, enforcing clear separation of concerns across presentation, service, persistence, and data storage layers.

```mermaid
graph TD
    subgraph UI ["Presentation Layer (JavaFX)"]
        FXML["FXML Layouts & CSS"]
        Controllers["Controllers (BaseController, Dashboard, Quiz, etc.)"]
        Components["Custom Controls (QuestionTextView, ModalOverlay)"]
    end

    subgraph Service ["Service / Business Logic Layer"]
        AuthSvc["AuthService"]
        QuizSvc["QuizService & QuizTimer"]
        DashSvc["DashboardService"]
        AnalyticsSvc["AnalyticsService"]
        AttemptSvc["AttemptService"]
        SettingsSvc["SettingsService"]
        SessionMgr["SessionManager"]
    end

    subgraph Persistence ["Data Access Layer (DAO)"]
        UserDao["UserDao / SqliteUserDao"]
        QuizAttemptDao["QuizAttemptDao / SqliteQuizAttemptDao"]
        QuestionDao["QuestionDao / SqliteQuestionDao"]
        CategoryDao["CategoryDao / SqliteCategoryDao"]
        AnalyticsDao["AnalyticsDao / SqliteAnalyticsDao"]
        UserPreferenceDao["UserPreferenceDao / SqliteUserPreferenceDao"]
    end

    subgraph Storage ["Database Layer"]
        DBMgr["DatabaseManager (Connection Pool & Pragmas)"]
        SQLite[("SQLite Database (data/prepai.db)")]
    end

    subgraph CrossCutting ["Cross-Cutting Infrastructure"]
        AppExecutor["AppExecutor (Background Worker Threads)"]
        ThemeMgr["ThemeManager & ThemeSaveCoordinator"]
        Navigator["ScreenNavigator & AccessPolicy"]
        Security["PasswordHasher (PBKDF2) & Validator"]
    end

    FXML --> Controllers
    Controllers --> Service
    Controllers --> Components
    Service --> Persistence
    Persistence --> DBMgr
    DBMgr --> SQLite
    Controllers -.-> CrossCutting
    Service -.-> CrossCutting
    Persistence -.-> CrossCutting
```

### Architectural Principles
1. **Separation of Concerns:** UI controllers do not execute SQL queries; they delegate business operations to services, which in turn coordinate with DAO interfaces.
2. **Interface-Based Persistence:** Services depend exclusively on DAO interfaces (`UserDao`, `QuizAttemptDao`), decoupling business rules from the SQLite-specific driver.
3. **Responsive UI Threading:** Heavy database queries and background computations are dispatched to `AppExecutor` threads, keeping the JavaFX Application Thread responsive at 60 FPS.
4. **Defensive Immutability:** Data transfer objects in `com.prepai.model` expose unmodifiable collection wrappers (`Collections.unmodifiableList`) to prevent unexpected external mutations.

---

## Database Entity-Relationship Diagram

The schema consists of 7 relational tables defined in `src/main/resources/db/schema.sql`. Foreign key constraints (`PRAGMA foreign_keys = ON;`) are strictly enforced with cascading deletions.

```mermaid
erDiagram
    users {
        INTEGER id PK "AUTOINCREMENT"
        TEXT full_name "NOT NULL"
        TEXT email "NOT NULL, UNIQUE, NOCASE"
        TEXT password_hash "NOT NULL"
        TEXT created_at "NOT NULL"
    }

    categories {
        INTEGER id PK "AUTOINCREMENT"
        TEXT name "NOT NULL, UNIQUE"
        INTEGER sort_order "NOT NULL"
    }

    questions {
        INTEGER id PK "AUTOINCREMENT"
        INTEGER category_id FK "NOT NULL"
        TEXT difficulty "NOT NULL, CHECK (EASY, MEDIUM, HARD)"
        TEXT question_text "NOT NULL"
        TEXT option_a "NOT NULL"
        TEXT option_b "NOT NULL"
        TEXT option_c "NOT NULL"
        TEXT option_d "NOT NULL"
        TEXT correct_option "NOT NULL, CHECK (A, B, C, D)"
        TEXT explanation "NOT NULL"
    }

    quiz_attempts {
        INTEGER id PK "AUTOINCREMENT"
        INTEGER user_id FK "NOT NULL"
        TEXT difficulty "NOT NULL, CHECK (EASY, MEDIUM, HARD)"
        INTEGER question_count "NOT NULL"
        INTEGER time_limit_seconds "NOT NULL"
        INTEGER time_taken_seconds "NOT NULL"
        INTEGER correct_count "NOT NULL"
        INTEGER wrong_count "NOT NULL"
        INTEGER unanswered_count "NOT NULL"
        REAL score_percent "NOT NULL"
        INTEGER auto_submitted "NOT NULL, CHECK (0, 1)"
        TEXT submitted_at "NOT NULL"
    }

    quiz_attempt_categories {
        INTEGER attempt_id PK, FK "REFERENCES quiz_attempts(id)"
        INTEGER category_id PK, FK "REFERENCES categories(id)"
    }

    attempt_answers {
        INTEGER id PK "AUTOINCREMENT"
        INTEGER attempt_id FK "NOT NULL"
        INTEGER question_id FK "NOT NULL"
        INTEGER position "NOT NULL"
        TEXT selected_option "CHECK (A, B, C, D)"
        INTEGER is_correct "NOT NULL, CHECK (0, 1)"
    }

    user_preferences {
        INTEGER user_id PK, FK "REFERENCES users(id)"
        TEXT theme "NOT NULL, CHECK (LIGHT, DARK)"
    }

    users ||--o{ quiz_attempts : "has"
    users ||--o| user_preferences : "configures"
    categories ||--o{ questions : "contains"
    categories ||--o{ quiz_attempt_categories : "categorizes"
    quiz_attempts ||--|{ quiz_attempt_categories : "includes"
    quiz_attempts ||--|{ attempt_answers : "records"
    questions ||--o{ attempt_answers : "answered_in"
```

---

## File Storage & Logging Paths

- **Database File:** `data/prepai.db`
  - Created automatically on first execution in the `data/` working directory.
  - Automatically executes `src/main/resources/db/schema.sql` and `/db/seed/*.sql` scripts on initialization.
- **Log Files:** `~/.prepai/logs/prepai.0.log` and `~/.prepai/logs/prepai.1.log`
  - Configured via `LoggingConfig` using standard `java.util.logging.FileHandler`.
  - Rotates across two 1 MB files using a concise one-line log format.
  - Falls back to `ConsoleHandler` (stdout/stderr) if directory creation or file logging fails.
  - Specifying a custom `--db` path does not alter the log directory location.

---

## Known Limitations

1. **Sign In and Create Account Always Open in Light Mode:** Initial authentication screens always render in the default Light theme; user theme preferences are loaded and applied immediately upon sign-in.
2. **Edited Seed Rows Do Not Reach Existing Databases:** Database schema initialization and question seeding execute strictly when creating a new database file. Subsequent changes to seed files do not alter an existing SQLite database file.
3. **Question Pool Limits Per Subject:** The question bank provides 10 EASY, 10 MEDIUM, and 10 HARD questions per subject (30 per subject, 240 total). A practice quiz targeting a single subject permits at most 10 questions for a given difficulty level.
4. **Single-Machine Desktop App:** User accounts and progress are stored entirely on the local computer. There is no password reset mechanism, remote cloud synchronization, or profile editing capability.
5. **No AI Feature Implemented:** PrepAI is an offline practice and analytics platform. It does not run onboard neural networks, LLMs, or generative AI APIs; the Mock Interview view is an architectural roadmap placeholder.

---

## Third-Party Libraries & Licenses

PrepAI uses open-source software libraries and fonts. All third-party dependencies are licensed under permissive or standard open-source licenses:

| Component | Artifact Coordinates | License | Description / Source |
|---|---|---|---|
| **JavaFX Controls** | `org.openjfx:javafx-controls:21.0.13` | GPL v2 with Classpath Exception | OpenJFX UI Controls |
| **JavaFX FXML** | `org.openjfx:javafx-fxml:21.0.13` | GPL v2 with Classpath Exception | FXML Layout Engine |
| **JavaFX Graphics** | `org.openjfx:javafx-graphics:21.0.13` | GPL v2 with Classpath Exception | Scene Graph & CSS Engine |
| **SQLite JDBC** | `org.xerial:sqlite-jdbc:3.54.1.0` | Apache License 2.0 | Embedded SQLite Database Driver |
| **Google Gson** | `com.google.code.gson:gson:2.12.1` | Apache License 2.0 | JSON Parsing (Tree API) |
| **JUnit Jupiter** | `org.junit.jupiter:junit-jupiter:5.14.4` | Eclipse Public License 2.0 | Automated Testing Framework |
| **Newsreader Font** | `Newsreader-*.ttf` | SIL Open Font License 1.1 | Display Serif Typography (Production Type) |
| **Geist Font** | `Geist-*.ttf` | SIL Open Font License 1.1 | Modern Sans-Serif Typography (Vercel) |
| **JetBrains Mono Font** | `JetBrainsMono-*.ttf` | Apache 2.0 / SIL OFL 1.1 | Monospace Code Typography (JetBrains) |

