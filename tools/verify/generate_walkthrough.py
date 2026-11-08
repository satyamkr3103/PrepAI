import os
import inspect

walkthrough_content = """# PrepAI: Classroom Code Walkthrough Guide

This guide is designed for explaining the PrepAI architecture, design decisions, and code flow in class. It highlights the 30 most essential files across all application layers, provides an optimal explanation order, traces an end-to-end user quiz journey, and summarizes auxiliary components in single lines.

---

## 1. Thirty Essential Files (Grouped by Layer)

### Layer 1: Application Entry & Dependency Injection
1. **`PrepAIApp.java`**
   - *Role:* JavaFX application lifecycle coordinator, window configuration, and CLI launch option router.
   - *Key Methods:* `init()`, `start(Stage primaryStage)`, `stop()`
2. **`AppContext.java`**
   - *Role:* Central dependency injection container providing singletons for DAOs, services, and executors.
   - *Key Methods:* `getInstance()`, `init(DatabaseManager)`, `shutdown()`

### Layer 2: Configuration & Launch Flags
3. **`AppConfig.java`**
   - *Role:* Global immutable constants, database paths, and runtime flags.
   - *Key Methods:* `init(LaunchOptions)`, `getDbPath()`, `isDemoMode()`
4. **`LaunchOptions.java`**
   - *Role:* Immutable record and CLI argument parser for `--db`, `--seed-demo`, and `--seconds-per-question`.
   - *Key Methods:* `parse(String[] args)`, `isSeedDemo()`, `secondsPerQuestion()`

### Layer 3: Database & Seeding Infrastructure
5. **`DatabaseManager.java`**
   - *Role:* SQLite connection management, PRAGMA setup (WAL mode, foreign keys), and schema initialization.
   - *Key Methods:* `getConnection()`, `initialize()`, `getQuestionCount()`
6. **`QuestionBankSeeder.java`**
   - *Role:* Parses and executes the 8 domain category seed scripts on initial database startup.
   - *Key Methods:* `seedQuestionsIfEmpty(Connection)`
7. **`DemoDataSeeder.java`**
   - *Role:* Populates demo candidate profile (`demo@example.com` / `Demo1234`) with 23 realistic historical attempts.
   - *Key Methods:* `seed(AppContext)`, `seedDemoData(Connection)`

### Layer 4: Core Domain Models
8. **`User.java`**
   - *Role:* Immutable candidate account entity representing registration and session state.
   - *Key Methods:* `getFullName()`, `getEmail()`, `getInitials()`
9. **`McqQuestion.java`**
   - *Role:* Multiple-choice question model with options, correct answer key, and explanation.
   - *Key Methods:* `getId()`, `getQuestionText()`, `getCorrectOption()`
10. **`QuizSession.java`**
    - *Role:* In-memory state tracking active test progression, selected options, and question navigation.
    - *Key Methods:* `recordAnswer(int, AnswerOption)`, `getCurrentQuestion()`, `getAnswer(int)`
11. **`QuizAttempt.java`**
    - *Role:* Finished quiz attempt summary with calculated score percentages, timing metrics, and question counts.
    - *Key Methods:* `scorePercent()`, `correctCount()`, `timeTakenSeconds()`

### Layer 5: Data Access Objects (SQLite DAOs)
12. **`SqliteUserDao.java`**
    - *Role:* SQLite persistence for user accounts and PBKDF2 hash verification.
    - *Key Methods:* `findByEmail(String)`, `insert(String, String, String, String)`
13. **`SqliteQuestionDao.java`**
    - *Role:* Queries categorized questions with difficulty filtering and pseudo-random sampling.
    - *Key Methods:* `fetchQuestions(List<Integer>, Difficulty, int)`
14. **`SqliteQuizAttemptDao.java`**
    - *Role:* Transactional storage of quiz attempts and individual student answers, plus history queries.
    - *Key Methods:* `insertAttemptWithAnswers(QuizAttempt, List<AttemptAnswer>)`, `findPage(HistoryQuery)`
15. **`SqliteAnalyticsDao.java`**
    - *Role:* Complex analytical aggregations for dashboard KPIs, category accuracies, and score trends.
    - *Key Methods:* `overallStats(int)`, `categoryPerformance(int)`, `scoreTrend(int, int)`

### Layer 6: Business Services
16. **`AuthService.java`**
    - *Role:* Handles user registration, password rules validation, login authentication, and active session creation.
    - *Key Methods:* `register(String, String, String, String)`, `authenticate(String, String)`
17. **`QuizService.java`**
    - *Role:* Assembles active quiz sessions, coordinates score calculation, and persists completed quizzes.
    - *Key Methods:* `prepareQuiz(int, QuizSetup)`, `submitQuiz(QuizSession, int)`
18. **`DashboardService.java`**
    - *Role:* Aggregates key metrics, recent attempts, subject performance chips, and practice defaults.
    - *Key Methods:* `loadDashboard(int)`
19. **`AnalyticsService.java`**
    - *Role:* Calculates overall average vs recent average, identifies weak/strong subjects, and computes trends.
    - *Key Methods:* `loadAnalytics(int)`

### Layer 7: Navigation & UI Shell
20. **`ScreenNavigator.java`**
    - *Role:* Top-level stage navigator managing screen transitions, full-screen vs app shell views, and auth guards.
    - *Key Methods:* `showFullScreen(Screen)`, `showAppShell()`, `startActiveQuiz(QuizSession)`
21. **`AppShellController.java`**
    - *Role:* Main layout controller with persistent sidebar navigation, user badge, and dynamic content pane.
    - *Key Methods:* `showDashboard()`, `showPractice()`, `showResults(int)`, `showPastAttempts()`

### Layer 8: Screen Controllers
22. **`SignInController.java`**
    - *Role:* Coordinates sign-in form validation, error banners, password visibility toggle, and login submission.
    - *Key Methods:* `onSignInClick()`, `onCreateAccountClick()`, `onTogglePassword()`
23. **`DashboardController.java`**
    - *Role:* Renders student welcome banner, metrics KPI cards, category chip selector, and quick practice launch.
    - *Key Methods:* `onInit()`, `onBeginQuizClick()`, `loadDashboardData()`
24. **`PracticeSetupController.java`**
    - *Role:* Interactive practice configurator for selecting subjects, difficulty level, and question count.
    - *Key Methods:* `onCategoryToggle()`, `onStartQuizClick()`
25. **`ActiveQuizController.java`**
    - *Role:* Fullscreen test engine with real-time countdown timer, question palette, option radio cards, and submit dialog.
    - *Key Methods:* `onOptionSelect()`, `onNextClick()`, `onSubmitClick()`, `submitQuiz()`
26. **`QuizResultsController.java`**
    - *Role:* Post-test score screen displaying percentage grade, category score comparisons, and navigation CTAs.
    - *Key Methods:* `onInit(int)`, `onReviewAnswersClick()`, `onStartAnotherQuizClick()`
27. **`AnswerReviewController.java`**
    - *Role:* Question-by-question review screen with segmented status filters, correct explanation cards, and monospace code snippets.
    - *Key Methods:* `onInit(int, int, ReviewFilter)`, `onNextClick()`, `onFilterAllClick()`

### Layer 9: Cross-Cutting Utilities & Async Infrastructure
28. **`AsyncLoader.java`**
    - *Role:* Safely executes database calls on background daemon threads and delivers results to the JavaFX Application Thread.
    - *Key Methods:* `load(Callable<T>, Consumer<T>)`
29. **`PasswordHasher.java`**
    - *Role:* Secure PBKDF2 with HMAC-SHA256 password hashing with 600,000 iterations and cryptographic salts.
    - *Key Methods:* `hashPassword(String)`, `verifyPassword(String, String)`
30. **`TimeUtil.java`**
    - *Role:* Standardized UTC ISO-8601 timestamp generator and parser ensuring consistent temporal calculations.
    - *Key Methods:* `nowUtcIso()`, `parseUtcInstant(String)`

---

## 2. Recommended Order for Explaining in Class

1. **Start with the Entry Point & Container:** `PrepAIApp.java` $\\rightarrow$ `AppContext.java` (Explain how JavaFX boots and how dependencies are wired without bloated reflection frameworks).
2. **Explain Data Storage & SQLite Architecture:** `DatabaseManager.java` $\\rightarrow$ `schema.sql` $\\rightarrow$ `SqliteUserDao.java` (Show how local embedded SQLite with WAL mode gives privacy and robustness).
3. **Walk Through Security & Authentication:** `PasswordHasher.java` $\\rightarrow$ `AuthService.java` $\\rightarrow$ `SignInController.java` (Explain PBKDF2 salting/stretching and session handling).
4. **Demonstrate Asynchronous UI Threading:** `AppExecutor.java` $\\rightarrow$ `AsyncLoader.java` $\\rightarrow$ `DashboardController.java` (Explain why long-running database queries must never freeze the JavaFX Application Thread).
5. **Trace the Active Quiz Engine:** `QuizService.java` $\\rightarrow$ `QuizSession.java` $\\rightarrow$ `QuizTimer.java` $\\rightarrow$ `ActiveQuizController.java` (Walk through the test countdown and state management).
6. **Show Analytics & Data Review:** `SqliteAnalyticsDao.java` $\\rightarrow$ `ScoreCalculator.java` $\\rightarrow$ `QuizResultsController.java` $\\rightarrow$ `AnswerReviewController.java`.

---

## 3. Traced Journey: "Begin quiz to saved attempt to results to review"

This end-to-end execution path traces exactly what happens in code when a student starts and completes a quiz:

```mermaid
sequenceDiagram
    autonumber
    actor Student
    participant Dashboard as DashboardController
    participant Navigator as ScreenNavigator
    participant Setup as PracticeSetupController
    participant QuizSvc as QuizService
    participant ActiveQuiz as ActiveQuizController
    participant Calc as ScoreCalculator
    participant AttemptDao as SqliteQuizAttemptDao
    participant Results as QuizResultsController
    participant Review as AnswerReviewController

    Student->>Dashboard: Clicks "Begin quiz →"
    Dashboard->>Navigator: showFullScreen(Screen.ACTIVE_QUIZ) with defaults
    Note over Navigator,Setup: Alternatively via PracticeSetupController
    Setup->>QuizSvc: prepareQuiz(userId, setup)
    QuizSvc-->>Navigator: Returns prepared QuizSession
    Navigator->>ActiveQuiz: onInit() & start countdown timer
    loop Each Question
        Student->>ActiveQuiz: Selects option (A, B, C, or D)
        ActiveQuiz->>ActiveQuiz: recordAnswer() in QuizSession
    end
    Student->>ActiveQuiz: Clicks "Submit quiz"
    ActiveQuiz->>ActiveQuiz: SubmitGuard.trySubmit()
    ActiveQuiz->>QuizSvc: submitQuiz(session, timeTakenSeconds)
    QuizSvc->>Calc: calculate(session.getQuestions(), answers)
    Calc-->>QuizSvc: Result (scorePercent, correctCount, wrongCount)
    QuizSvc->>AttemptDao: insertAttemptWithAnswers(attempt, answers)
    AttemptDao-->>QuizSvc: Returns generated attemptId
    ActiveQuiz->>Navigator: showAppShellWithResults(attemptId)
    Navigator->>Results: onInit(attemptId)
    Results->>Results: AsyncLoader calls AttemptService.loadResult()
    Student->>Results: Clicks "Review answers →"
    Results->>Navigator: AppShellController.showReview(attemptId, 1, ALL)
    Navigator->>Review: onInit(attemptId, 1, ALL)
    Review->>Review: ReviewNavigator binds questions and explanations
```

---

## 4. Single-Line Summaries for Auxiliary Files

- **`SessionManager.java`:** Thread-safe memory container holding the actively logged-in user profile.
- **`NavigationState.java`:** Transient coordinator storing targeted attempt IDs across screen navigations.
- **`BaseController.java`:** Common superclass for screen controllers supplying `ScreenNavigator` and `AppContext`.
- **`ErrorReporter.java`:** Safe error handler logging uncaught exceptions with a 10-second throttle to prevent alert storms.
- **`ErrorMessages.java`:** Translates low-level database and runtime exceptions into clean, student-friendly descriptions.
- **`Messages.java`:** Centralized catalog of user-facing UI labels, button strings, and dialog prompts.
- **`ThemeManager.java`:** Manages CSS stylesheet switching between light (`theme-light.css`) and dark (`theme-dark.css`).
- **`ThemeSaveCoordinator.java`:** Debounces rapid user theme switches and persists preferences asynchronously to SQLite.
- **`ScoreCalculator.java`:** Pure algorithmic function computing correct, incorrect, unanswered counts, and percentages.
- **`QuizTimer.java`:** Thread-safe countdown timer driving the active quiz timer display and auto-submit trigger.
- **`SubmitGuard.java`:** Atomic flag barrier preventing duplicate or race-condition quiz submissions.
- **`ReviewNavigator.java`:** Stateful pagination helper filtering and cycling through questions during answer review.
- **`HistorySortHelper.java`:** Sorts past quiz attempts by date, score, difficulty, and question count.
- **`WindowSizing.java`:** Pure calculations for window dimensions, centering coordinates, and display bounds.
- **`Validator.java`:** Validates candidate names, email formats, and registration inputs.
- **`PasswordRules.java`:** Enforces password complexity (minimum 8 characters, number, and uppercase letter).
- **`ModalOverlay.java`:** Reusable semi-transparent modal dialog host for confirmation and time's-up alerts.
- **`MockInterviewController.java`:** Clean placeholder controller for the planned future mock interview module.
- **`LoggingConfig.java`:** Configures rolling file logging in `~/.prepai/logs/prepai.%g.log` with console fallback.
- **`FontLoader.java`:** Dynamically registers Newsreader, Geist, and JetBrains Mono TrueType fonts on application launch.
"""

with open("docs/code-walkthrough.md", "w", encoding="utf-8") as f:
    f.write(walkthrough_content.strip() + "\\n")

print("docs/code-walkthrough.md written successfully.")
