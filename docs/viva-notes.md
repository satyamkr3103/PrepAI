# PrepAI - Comprehensive Viva & Oral Examination Notes

This document provides a technical reference for viva voce, technical interviews, and project presentations. Every conceptual topic and question is directly mapped to specific classes, interfaces, and methods in the PrepAI codebase with exact source file and line locations.

---

## Part 1: Core Computer Science & Java Concepts

### 1. Object-Oriented Programming (OOP) Principles

#### Encapsulation
- **Concept:** Information hiding; internal state is kept private and accessible only through controlled accessor methods, with defensive copying to maintain immutability.
- **Code Locations:**
  - `User.java:5` ([User.java](../src/main/java/com/prepai/model/User.java#L5)): The `User` model defines private final fields (`id`, `fullName`, `email`, `passwordHash`, `createdAt`) with public getters and no mutable setters, guaranteeing immutability.
  - `QuizSession.java:10` ([QuizSession.java](../src/main/java/com/prepai/model/QuizSession.java#L10)): Encapsulates the live state of an active quiz (questions, current index, recorded answers, start timestamp). Returns unmodifiable views of collections via `Collections.unmodifiableList()` to prevent external caller tampering.

#### Abstraction & Interface-Based Design
- **Concept:** Separation of behavior specification from implementation details, allowing interchangeable persistence mechanisms without altering business logic.
- **Code Locations:**
  - `UserDao.java:8` ([UserDao.java](../src/main/java/com/prepai/dao/UserDao.java#L8)): Interface specifying CRUD operations (`findById`, `findByEmail`, `create`, `emailExists`) without any JDBC or SQLite references.
  - `SqliteUserDao.java:17` ([SqliteUserDao.java](../src/main/java/com/prepai/dao/sqlite/SqliteUserDao.java#L17)): Concrete SQLite implementation of `UserDao`. `AuthService` interacts exclusively with `UserDao`, achieving inversion of control.
  - Similarly: `QuizAttemptDao.java` and `SqliteQuizAttemptDao.java`, `QuestionDao.java` and `SqliteQuestionDao.java`.

#### Inheritance & Polymorphism
- **Concept:** Hierarchical code reuse and runtime dynamic dispatch.
- **Code Locations:**
  - `BaseController.java:6` ([BaseController.java](../src/main/java/com/prepai/controller/BaseController.java#L6)): Abstract base class providing common navigation, theme resolution, and dependency injection wiring across all 11 JavaFX screen controllers.
  - `Question.java:5` ([Question.java](../src/main/java/com/prepai/model/Question.java#L5)): Abstract domain entity defining base question attributes (`id`, `categoryId`, `difficulty`, `questionText`).
  - `McqQuestion.java:5` ([McqQuestion.java](../src/main/java/com/prepai/model/McqQuestion.java#L5)): Subclass extending `Question` with specific multiple-choice structures (`optionA`, `optionB`, `optionC`, `optionD`, `correctOption`, `explanation`).
  - Dynamic Polymorphism: DAOs instantiated via interfaces in `AppContext.java:30-45` allow substituting mock or alternative database implementations without modifying service logic.

---

### 2. Software Architecture & Design Patterns

#### Layered Architecture (Multi-Tier)
PrepAI is partitioned into 4 distinct layers:
1. **Presentation Layer (`com.prepai.controller`, `component`, `fxml`, `css`):** Handles UI rendering, user input, JavaFX events, and animations. Never performs database queries.
2. **Service / Business Logic Layer (`com.prepai.service`):** Enforces business rules (quiz session management, score calculation, timer deadlines, validation).
3. **Data Access Layer (`com.prepai.dao`, `dao.sqlite`):** Handles object-relational mapping and database communication.
4. **Database Layer (`com.prepai.database`, SQLite):** Connection lifecycle, migration execution, and transaction integrity.

#### Design Patterns Applied
- **Dependency Injection / Service Locator:**
  - `AppContext.java:10`: Acts as a centralized dependency registry that instantiates singletons for DAOs, services, and the connection manager, injecting them into controllers during navigation.
- **Model-View-Controller (MVC):**
  - View: FXML documents (e.g. `src/main/resources/fxml/quiz/active-quiz.fxml`).
  - Controller: `ActiveQuizController.java:23`.
  - Model: `QuizSession.java`, `AttemptAnswer.java`.
- **Observer / Listener Pattern:**
  - `QuizTimer.java:14`: Defines a callback listener interface invoked every second by the timer daemon, decoupling the timer thread from UI controls.
- **State Guard Pattern:**
  - `SubmitGuard.java:5` ([SubmitGuard.java](../src/main/java/com/prepai/controller/quiz/SubmitGuard.java#L5)): Uses an `AtomicBoolean` to guard against race conditions between manual user submission and timer expiration auto-submission.
- **Coordinator Pattern:**
  - `ThemeSaveCoordinator.java:9` ([ThemeSaveCoordinator.java](../src/main/java/com/prepai/util/ThemeSaveCoordinator.java#L9)): Debounces rapid UI theme toggles and synchronizes persistence to SQLite in the background.

---

### 3. Exception Handling & Robustness

#### Custom Exception Hierarchy
- Base checked exception: `PrepAIException.java:3` ([PrepAIException.java](../src/main/java/com/prepai/exception/PrepAIException.java#L3)).
- Subclasses:
  - `DatabaseException.java:3`: Wraps low-level `SQLException` occurrences, shielding calling layers from vendor-specific SQL exceptions.
  - `QuizException.java:3`: Signals quiz state violations (e.g., submitting an expired or invalid quiz).
  - `AuthenticationException.java:3`: Thrown on invalid credentials or unregistered email.
  - `ValidationException.java:3`: Thrown on malformed user input.

#### Global Uncaught Exception Handling
- `PrepAIApp.java:34`: Configures `Thread.setDefaultUncaughtExceptionHandler()` on startup.
- `ErrorMessages.java:4`: Formats error diagnostics into user-friendly dialogs, preventing uncaught runtime exceptions from crashing the desktop process.

---

### 4. Multithreading & Concurrency

#### JavaFX Threading Model
- The JavaFX Application Thread is strictly dedicated to UI layout, rendering, and handling user gestures. Any blocking I/O on this thread causes UI freezes (dropping below 60 FPS).
- `AppExecutor.java:13` ([AppExecutor.java](../src/main/java/com/prepai/util/AppExecutor.java#L13)): Manages dedicated background executor pools with daemon threads for database operations.
- `AsyncLoader.java:13` ([AsyncLoader.java](../src/main/java/com/prepai/util/AsyncLoader.java#L13)): Executes slow database queries asynchronously and invokes `Platform.runLater()` to safely marshal results back onto the JavaFX Application Thread.
- `AppShutdownTest.java:15`: Verifies that `AppExecutor.shutdown()` safely awaits active task termination (3-second timeout) and shuts down cleanly without thread leaks.

#### Monotonic Drift-Free Quiz Timer
- `QuizTimer.java:17` ([QuizTimer.java](../src/main/java/com/prepai/service/QuizTimer.java#L17)): Calculates a fixed deadline using `System.nanoTime()`:
  ```java
  this.deadlineNanos = System.nanoTime() + (totalSeconds * 1_000_000_000L);
  ```
- Rather than decrementing a counter every second (which accumulates OS scheduling jitter and drifts), remaining time is recomputed on every tick as:
  ```java
  long remainingSeconds = Math.max(0, (deadlineNanos - System.nanoTime()) / 1_000_000_000L);
  ```

---

### 5. Database Management & JDBC Best Practices

#### Transactions & Atomicity (ACID Compliance)
- `SqliteQuizAttemptDao.java:51` ([SqliteQuizAttemptDao.java](../src/main/java/com/prepai/dao/sqlite/SqliteQuizAttemptDao.java#L51)):
  Saving a quiz attempt requires inserting into 3 tables: `quiz_attempts`, `quiz_attempt_categories`, and `attempt_answers`.
  The method disables auto-commit (`conn.setAutoCommit(false)`), executes all inserts within a single atomic batch, and performs `conn.commit()`. If any insert fails, `conn.rollback()` restores database consistency.

#### SQLite Pragmas
- `DatabaseManager.java:94` ([DatabaseManager.java](../src/main/java/com/prepai/database/DatabaseManager.java#L94)):
  Executes `PRAGMA foreign_keys = ON;` upon acquiring every JDBC connection, enforcing referential integrity and `ON DELETE CASCADE`.
- `DatabaseManager.java:95`:
  Executes `PRAGMA busy_timeout = 5000;`, allowing concurrent threads up to 5 seconds to acquire table locks rather than failing immediately with `SQLITE_BUSY`.

#### SQL Injection Prevention
- 100% of SQL statements across all DAOs use parameterized `PreparedStatement` queries with `?` placeholders. No SQL string concatenation is used.

---

### 6. Security & Cryptography

#### Password Hashing (PBKDF2)
- `PasswordHasher.java:15` ([PasswordHasher.java](../src/main/java/com/prepai/util/PasswordHasher.java#L15)):
  Uses `PBKDF2WithHmacSHA256` with 600,000 iterations (OWASP recommendation) and a 16-byte cryptographically secure random salt generated via `java.security.SecureRandom`.
- Format: `iterations:saltBase64:hashBase64`.

#### Timing-Attack Prevention
- `PasswordHasher.java:73` ([PasswordHasher.java](../src/main/java/com/prepai/util/PasswordHasher.java#L73)):
  Uses `MessageDigest.isEqual(computedHash, expectedHash)` for constant-time comparison instead of standard `String.equals()` or `Arrays.equals()`, eliminating side-channel timing leaks.

---

### 7. Business Logic & Calculation Rules

#### Score Calculation Formula
- `ScoreCalculator.java:21` ([ScoreCalculator.java](../src/main/java/com/prepai/service/ScoreCalculator.java#L21)):
  ```java
  double percent = Math.round((correctCount * 100.0) / totalQuestions * 10.0) / 10.0;
  ```
  Guarantees consistent rounding across Dashboard, Active Quiz, Quiz Results, Answer Review, and Progress Analytics.

---

## Part 2: 20 Essential Viva Questions & Grounded Answers

### Q1: What is the core purpose and architecture of PrepAI?
**Answer:** PrepAI is an offline JavaFX 21 desktop application for technical interview preparation, focusing on multiple-choice questions across 8 computer science subjects. It employs a 4-tier layered architecture: Presentation (JavaFX FXML and Controllers in `com.prepai.controller`), Business Logic (`com.prepai.service`), Data Access (`com.prepai.dao`), and Storage (`com.prepai.database` using SQLite). This keeps UI and database logic completely decoupled.

### Q2: Why did you choose SQLite over an external database like MySQL or PostgreSQL?
**Answer:** PrepAI is designed as a self-contained, offline desktop application for students. SQLite requires zero server installation, runs in-process via JDBC (`org.xerial:sqlite-jdbc:3.54.1.0`), stores all tables in a single local file (`data/prepai.db`), and provides full ACID compliance with foreign key enforcement.

### Q3: How do you enforce foreign key constraints in SQLite?
**Answer:** In SQLite, foreign key enforcement is disabled by default for backwards compatibility. In `DatabaseManager.java:94`, we execute `PRAGMA foreign_keys = ON;` every time a connection is opened. This ensures cascading deletes (e.g. deleting a user removes their attempts and preferences) are strictly enforced by the SQLite engine.

### Q4: How is user password security handled?
**Answer:** Passwords are never stored in plaintext. In `PasswordHasher.java:15`, we use `PBKDF2WithHmacSHA256` with 600,000 hashing rounds and a 16-byte salt from `SecureRandom`. To verify passwords, `PasswordHasher.java:73` uses `MessageDigest.isEqual` to compare byte arrays in constant time, preventing side-channel timing attacks.

### Q5: How do you prevent UI freezing when executing heavy database queries?
**Answer:** The JavaFX Application Thread must remain responsive for rendering. In `AppExecutor.java:13`, we maintain background thread pools. `AsyncLoader.java:13` offloads database calls to these worker threads and uses `Platform.runLater()` to safely post the results back to the JavaFX Application Thread.

### Q6: How does the quiz countdown timer avoid drifting over time?
**Answer:** In `QuizTimer.java:17`, the timer calculates an absolute nanosecond deadline (`System.nanoTime() + totalSeconds * 1_000_000_000L`). On each tick, the remaining time is calculated directly from `deadlineNanos - System.nanoTime()`. This avoids timer drift caused by thread scheduling delays.

### Q7: What prevents a race condition if a user clicks Submit at the exact millisecond the timer expires?
**Answer:** In `SubmitGuard.java:5`, an `AtomicBoolean submitting` flag guards the submission method with `compareAndSet(false, true)`. Whichever event reaches the guard first proceeds; the second call is immediately rejected, guaranteeing that an attempt is saved exactly once.

### Q8: How is atomicity guaranteed when saving a quiz attempt?
**Answer:** Saving an attempt touches three tables: `quiz_attempts`, `quiz_attempt_categories`, and `attempt_answers`. In `SqliteQuizAttemptDao.java:51`, we call `conn.setAutoCommit(false)`, perform all inserts using prepared statements, and commit the transaction. If any exception occurs, `conn.rollback()` is invoked in the catch block to leave the database in a clean state.

### Q9: Why are DAO classes designed with interfaces?
**Answer:** Interfaces like `UserDao.java:8` and `QuizAttemptDao.java:10` abstract the persistence contract away from the SQLite implementation. Services depend on the interface, making it straightforward to test services using mock implementations and swap out the database backend without changing any business logic.

### Q10: How does the application maintain zero comments across all source files?
**Answer:** Code readability is achieved through self-documenting code: descriptive class and method names, strong typing, single-responsibility methods, and clear control flow. An automated Python verification tool (`tools/verify/check_comments.py`) scans all files under `src/` during the build process to guarantee zero comment lines (`//`, `/* */`, `<!-- -->`, `#`, `--`).

### Q11: How is the light/dark theme preference implemented and persisted?
**Answer:** Themes are defined using CSS variables in `src/main/resources/css/theme-light.css` and `theme-dark.css`. `ThemeManager.java` swaps stylesheets dynamically on the active scene. In `ThemeSaveCoordinator.java:9`, theme selections are debounced and persisted to the `user_preferences` table in SQLite so the preference is remembered across sessions.

### Q12: How do you prevent SQL injection in PrepAI?
**Answer:** All database operations in `com.prepai.dao.sqlite` exclusively use `PreparedStatement` with parameterized placeholders (`?`). Values are bound using typed setters (`setInt`, `setString`, `setDouble`), ensuring user inputs are treated strictly as data literals and cannot alter the SQL parse tree.

### Q13: How does the Past Attempts screen handle pagination and filtering?
**Answer:** `SqliteQuizAttemptDao.findHistory()` accepts a `HistoryQuery` object containing page number, page size (10 items), category filter, difficulty filter, and sort order. The DAO converts these into parameterized SQL queries with `ORDER BY`, `LIMIT 10`, and `OFFSET (page - 1) * 10`, ensuring fast retrieval even with large attempt histories.

### Q14: How does PrepAI ensure database isolation between different users?
**Answer:** Every data retrieval query for quiz attempts, answers, and analytics filters by `user_id = ?`, tied to the authenticated user ID in `SessionManager.java`. A test in `EndToEndFlowTest.java` verifies that attempts and analytics recorded for User A are completely inaccessible to User B.

### Q15: What design pattern is used in `AppContext.java`?
**Answer:** `AppContext.java:10` implements the Dependency Injection / Service Registry pattern. It centrally instantiates and wires together singletons for `DatabaseManager`, DAOs, and services, and provides them to controllers via `BaseController.setContext()`, avoiding circular dependencies.

### Q16: How do you verify keyboard accessibility and focus traversal?
**Answer:** All interactive custom nodes (difficulty cards, theme cards, subject tiles, question options, navigator squares) have `setFocusTraversable(true)` and handle Enter and Space key events. Focus styling is applied via `:focused` selectors in `components.css` using high-contrast focus rings (`-color-focus-ring: #E4572E;` in light mode, `#F26B43;` in dark mode).

### Q17: How did you verify the accuracy of the 240 questions in the question bank?
**Answer:** We conducted verification using three methods:
1. Java code snippet questions: Extracted and compiled/executed on JDK 21 to verify exact output.
2. Numeric calculations (Aptitude, Algorithms, Networks, OS): Recomputed using standalone scripts.
3. Conceptual questions: Blindly re-solved and cross-referenced with technical documentation.
All verification details and corrections are documented in `docs/seed-verification.md`.

### Q18: What is the minimum window size and how is it enforced?
**Answer:** The minimum window size is set to 1100 x 680 pixels. It is defined centrally in `AppConfig.MIN_WINDOW_WIDTH` (1100) and `MIN_WINDOW_HEIGHT` (680), and enforced in `WindowSizing.java:14`, FXML root tags (`minWidth="1100" minHeight="680"`), and `PrepAIApp.java:42` using `stage.setMinWidth()` and `stage.setMinHeight()`.

### Q19: What is the status of the "Mock Interview" feature?
**Answer:** The Mock Interview feature is an architectural placeholder and technical roadmap screen. It displays an educational mockup illustrating the planned conversational interview flow and audio synthesis pipeline. It does not claim to execute an onboard LLM or external AI API in the current release.

### Q20: What are the main limitations and future improvements of the platform?
**Answer:** Current limitations include:
1. Single-user local desktop application (one active user per instance).
2. Local database storage without cloud synchronization.
3. Sign In and Create Account always open in light mode (theme preference is loaded upon login).
4. One subject allows at most 10 questions per difficulty.
5. Single machine, no password reset, no profile editing.
Future improvements include integrating local or cloud LLM APIs for automated conversational mock interviews, dynamic adaptive difficulty adjustment, and PDF/CSV performance report generation.

### Q21: How does PrepAI throttle error alerts to prevent dialog flooding?
**Answer:** In `ErrorReporter.java:23` ([ErrorReporter.java](../src/main/java/com/prepai/util/ErrorReporter.java#L23)), the application enforces a 10-second minimum interval between user-facing dialogs using an `AtomicLong` timestamp and a `Clock`. Rapid consecutive exceptions or looped failures are throttled and logged without opening multiple alert windows.

### Q22: How does `AsyncLoader` prevent stale background task results from overwriting fresh UI state?
**Answer:** In `AsyncLoader.java:22` ([AsyncLoader.java](../src/main/java/com/prepai/util/AsyncLoader.java#L22)), an `AtomicLong requestCounter` tracks the active request ID. When an asynchronous task finishes, it checks `if (requestId != requestCounter.get() || !isActive()) return;`. If a newer request was dispatched while the previous task was running, the stale result is safely ignored.

### Q23: How does the application handle graceful shutdown when the window is closed?
**Answer:** In `PrepAIApp.java:163` ([PrepAIApp.java](../src/main/java/com/prepai/PrepAIApp.java#L163)), `primaryStage.setOnCloseRequest(e -> Platform.exit())` invokes the JavaFX lifecycle method `stop()`. In `stop()`, `AppContext.getInstance().shutdown()` calls `AppExecutor.shutdown()` to await background thread termination within 3 seconds, releasing SQLite connection locks before closing log handlers.

### Q24: How does the application log diagnostics without leaking student passwords or sensitive data?
**Answer:** In `SignInController.java:190` ([SignInController.java](../src/main/java/com/prepai/controller/auth/SignInController.java#L190)), exceptions during authentication are logged with generic error descriptions (`"Unexpected error during login"`). Passwords and email addresses are never concatenated into log formatters, and user alerts show standard messages from `Messages.java`.

### Q25: How does the application package into a standalone desktop distribution without requiring a pre-installed JDK?
**Answer:** Using `jpackage` via `tools/package.ps1` ([package.ps1](../tools/package.ps1)), PrepAI is packaged into an `app-image` under `dist/PrepAI` containing `PrepAI.exe` and a bundled Java 21 runtime (`runtime/`), allowing the app to launch on workstations that do not have JDK on `PATH`.
