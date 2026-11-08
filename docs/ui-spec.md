# PrepAI — UI & Architecture Specification (`ui-spec.md`)

This specification defines the native JavaFX desktop implementation of **PrepAI**, translated directly from the Stitch designs (Project ID `7831207757141565106`) into JavaFX FXML, controllers, CSS themes, and SQLite-backed data layers.

---

## 1. Design System & Typography Tokens

### Typography (SIL Open Font License)
* **Serif (Headings & Large Numerals):** `Newsreader` (Regular 400, Medium 500, SemiBold 600, Italic 400)
  * Loaded from `src/main/resources/fonts/Newsreader-*.ttf`
  * Fallback: `Georgia, serif`
* **Sans-Serif (Body & Inputs):** `Geist` (Regular 400, Medium 500, SemiBold 600)
  * Loaded from `src/main/resources/fonts/Geist-*.ttf`
  * Fallback: `System, -apple-system, "Segoe UI", sans-serif`
* **Monospace (Labels, Badges, Timers, Codes):** `JetBrains Mono` (Regular 400, Medium 500, SemiBold 600)
  * Loaded from `src/main/resources/fonts/JetBrainsMono-*.ttf`
  * Fallback: `"Courier New", monospace`

### Typography Hierarchy Scale
| Role | Font Family | Size | Weight / Style | Line Height / Style |
|---|---|---|---|---|
| **Display Hero** | Newsreader | 56px | Regular (400) | 60px / -0.02em |
| **Headline Large** | Newsreader | 36px | Medium (500) | 42px / -0.01em |
| **Headline Medium** | Newsreader | 26px | Medium (500) | 32px / -0.01em |
| **Headline Small** | Newsreader | 20px–22px | SemiBold (600) | 26px–28px |
| **Body Large** | Geist | 16px | Regular (400) | 24px |
| **Body Medium (Default)** | Geist | 14px | Regular (400) | 20px |
| **Body Small** | Geist | 12px–13px | Regular (400) | 18px–19px |
| **Mono Large** | JetBrains Mono | 14px | Medium (500) | 18px (Uppercase) |
| **Mono Medium (Badges/Pills)**| JetBrains Mono | 12px | SemiBold (600) | 16px (Uppercase) |
| **Mono Small (Timers/Meta)** | JetBrains Mono | 11px | SemiBold (600) | 14px (Uppercase) |

---

## 2. Looked-Up Color Token Map

The app uses flat colors and depth through surface steps (no shadows, blurs, or glow effects). Defined on `.root` in `theme-light.css` and overridden under `.root.dark`.

| Token Name | Light Theme (`theme-light.css`) | Dark Theme (`.root.dark`) | Purpose / Component Usage |
|---|---|---|---|
| `-color-window-bg` | `#F3EFE6` (Paper) | `#0F1A15` (Dark Studio) | Window background |
| `-color-sidebar-bg` | `#122018` (Deep Ink Green) | `#0A120E` (Near-Black Ink) | AppShell Left Sidebar |
| `-color-sidebar-border` | `#24332D` | `#1F2D26` | 1px right sidebar border |
| `-color-sidebar-text` | `#F3EFE6` | `#F3EFE6` | Sidebar primary labels |
| `-color-sidebar-muted` | `#8A968F` | `#7D8C83` | Sidebar inactive navigation items |
| `-color-card-bg` | `#FAF7F0` (Lighter Paper) | `#15231C` (Dark Card) | Standard cards & container panels |
| `-color-card-raised` | `#FFFFFF` (Pure Paper) | `#1B2B23` (Raised Surface) | Active/hovered cards, input backgrounds |
| `-color-hairline` | `#D9D3C5` (Subtle divider) | `#2B3C33` (Subtle dark divider) | 1px container borders & separators |
| `-color-text-primary` | `#1C1C16` (Deep Charcoal Ink) | `#F3EFE6` (Paper White) | Primary headings & body text |
| `-color-text-secondary` | `#59413B` / `#8A857A` (Muted) | `#9AA39B` (Muted Green-Grey) | Secondary subtitles & meta labels |
| `-color-vermilion` | `#E4572E` | `#F26B43` | Primary buttons, active tabs, countdown < 2m |
| `-color-vermilion-text` | `#FFFFFF` | `#122018` (Dark Ink Text) | Text on vermilion buttons |
| `-color-vermilion-hover` | `#D04A23` | `#FA7B55` | Hovered vermilion buttons |
| `-color-lime` | `#CFE86A` | `#CFE86A` | Progress bars, best score, correct answer |
| `-color-lime-text` | `#181E00` | `#181E00` | Dark text over lime tags |
| `-color-error` | `#BA1A1A` | `#FFB4AB` | Inline validation errors & wrong answers |
| `-color-overlay-bg` | `rgba(18, 32, 24, 0.45)` | `rgba(10, 18, 14, 0.65)` | Modal dialog backdrops (no blur) |

*Note on Stitch Palette Variations:* Stitch HTML generated some auxiliary colors (e.g. `#ae3108`, `#ab2f05`, `#546500`, `#d5ee6f`). These have been unified directly into the editorial design tokens above (`-color-vermilion` `#E4572E` / `#F26B43` and `-color-lime` `#CFE86A`).

---

## 3. Removal Audit (Light and Dark Variants)

An exhaustive audit of all 26 Stitch HTML screens (13 Light and 13 Dark) was conducted. The table below details every out-of-scope element, fake metric, and jargon item checked across both variants, along with the strict action taken:

| Item / Feature Checked | Screen(s) Where Checked | Found in Light? | Found in Dark? | Action & Resolution Rule |
|---|---|---|---|---|
| **GitHub / SSO / SAML Buttons** | Sign In, Create Account | No | No | **CONFIRMED ABSENT**. Clean email/password authentication only. |
| **"Forgot password / Forgot key" Link** | Sign In | No | No | **CONFIRMED ABSENT**. No password reset flow in scope. |
| **"Keep me signed in / session active" Checkbox** | Sign In | No | No | **CONFIRMED ABSENT**. Session is purely in-memory via `SessionManager`. |
| **"Academic Integrity Mandate" Checkbox** | Create Account | No | No | **CONFIRMED ABSENT**. Removed from registration. |
| **"Security key" / "Verify parity" / "Legal identifier"** | Sign In, Create Account | No | No | **CONFIRMED ABSENT**. Plain student labels used ("Password", "Full name"). |
| **Cohort / Capacity Box** | Dashboard, Progress Analytics, Quiz Results, Mock Interview | Yes (`person 412`, `COHORT: CS-2025`, `Campus CS Benchmark`) | Yes (`person 412`, `COHORT: CS-2025`, `Campus CS Benchmark`) | **REMOVE**. No fake cohort or capacity boxes. |
| **Version Tags & Footers (`v1.2`, `v2.4`, `v4.0`)** | Settings, Mock Interview, Past Attempts, Analytics | Yes (`v1.2`, `Scoring Grid v2.4`, `REVISION PROTOCOL V4`) | Yes (`v1.2`, `Scoring Grid v2.4`, `REVISION PROTOCOL V4`) | **REMOVE**. Only display standard "1.0.0" in Settings -> About. |
| **Latency Text (`LATENCY: 42ms`)** | Quiz Results, Footers | Yes | Yes | **REMOVE**. No fake latency or telemetry footers. |
| **"Or authenticate/register via" Dividers** | Sign In, Create Account | No | No | **CONFIRMED ABSENT**. |
| **"75% cutoff" & "readiness boundary"** | Dashboard, Practice Setup, Quiz Results | Yes (`Score cutoff 75%`, `readiness boundary`) | Yes (`Score cutoff 75%`, `readiness boundary`) | **REMOVE**. No invented pass/fail boundaries. |
| **"Streak: N consecutive exceeding..."** | Dashboard | Yes (`Streak: 4 consecutive exceeding 75% cutoff`) | Yes (`Streak: 4 consecutive exceeding 75% cutoff`) | **REMOVE**. No fabricated streak calculations. |
| **"Status: running at target pace" / "Practice on track"** | Dashboard | Yes (`Practice on track`) | Yes (`Practice on track`) | **REMOVE**. No subjective pace judgements. |
| **"Recommendation: queue ... packets" / "Drill CN →"** | Dashboard, Answer Review | Yes (`Recommendation: Practice CN questions`, `Drill Normalization`) | Yes (`Recommendation: Practice CN questions`, `Drill Normalization`) | **REMOVE**. No AI or automated drill queuing. |
| **Percentiles & "Top X%"** | Quiz Results | Yes (`TARGET PERCENTILE TOP 10.0%`, `91st Percentile`) | Yes (`TARGET PERCENTILE TOP 10.0%`, `91st Percentile`) | **REMOVE**. Only real score percentages (`score_percent`) are shown. |
| **"Avg 18m per session"** | Dashboard | Yes | Yes | **REMOVE**. Replaced with real average session time only if computed from SQLite `AVG(time_taken_seconds)`; otherwise omitted. |
| **"Across 8 technical tracks"** | Dashboard | Yes | Yes | **REMOVE**. Replaced with actual count of attempted categories. |
| **Footers: "Archival study workbench", "Telemetry synchronised"** | All Screens | Yes (Telemetry footers on 14 screens) | Yes (Telemetry footers on 14 screens) | **REMOVE**. All desktop status bar footers and fake telemetry links stripped. |
| **Proctor Heartbeat (`240 BPM`) & Telemetry Link** | Active Quiz, Quiz Dialogs | Yes (`PROCTOR HEARTBEAT 240 BPM • SYNC ATTEMPT INTEGRITY 99.8%`) | Yes (`PROCTOR HEARTBEAT 240 BPM • SYNC ATTEMPT INTEGRITY 99.8%`) | **REMOVE**. No proctoring simulation. |
| **Session IDs (`Session #048`, `SESSION #DBMS-8402`)** | Active Quiz, Answer Review, Dialogs | Yes | Yes | **REMOVE**. No session IDs exposed to student. |
| **Record IDs & Report Refs (`RECORD ID: #4489-AK`, `REPORT_REF // DB-8924-A`)**| Progress Analytics, Quiz Results | Yes | Yes | **REMOVE**. |
| **Benchmark Labels (`Tier-1 Benchmark: Ready verified`)** | Practice Setup, Dashboard, Quiz Results | Yes | Yes | **REMOVE**. |
| **Fingerprint & Gateway Terminal (`IIT Bombay gateway`)** | Settings | Yes | Yes | **REMOVE**. Plain local SQLite preference storage only. |
| **"Coming Soon" tag on Dark Theme** | Settings | Yes (Only in Light Settings) | No (Dark variant already showed dark) | **FIX / RENAME**. Dark Mode is fully functional and switchable at runtime. |
| **Chart Axis Labels** | Analytics, Dashboard | Yes (Static placeholder dates like `05 OCT`, `10 OCT`) | Yes (Static placeholder dates) | **REPLACE WITH REAL DATA**. X-axis strictly maps to actual attempt sequence numbers (`Attempt #1, #2...`) or formatted attempt completion timestamps. |

---

## 4. Master Screen Specification Table

| # | Screen Name | FXML File | Controller Class | Services / DAOs Used | Stitch Items Removed / Renamed / Added |
|---|---|---|---|---|---|
| **1** | **Sign In** | `src/main/resources/fxml/auth/sign-in.fxml` | `SignInController` | `AuthService`, `SessionManager`, `UserDao` | **Removed:** GitHub/SSO/SAML buttons, "Forgot password" link, "Keep me signed in" checkbox, fake latency/version footer.<br>**Renamed:** Simplified to university email and password.<br>**Added:** None. |
| **2** | **Create Account** | `src/main/resources/fxml/auth/create-account.fxml` | `CreateAccountController` | `AuthService`, `SessionManager`, `UserDao`, `Validator` | **Removed:** "Academic Integrity Mandate" checkbox, "Legal identifier" tag, fake capacity box.<br>**Renamed:** Plain labels ("Full name", "Email", "Password", "Confirm password").<br>**Added:** Live password validation checklist (8+ chars, 1 uppercase, 1 digit). |
| **3** | **App Shell** | `src/main/resources/fxml/shell/app-shell.fxml` | `AppShellController` | `SessionManager`, `ThemeManager`, `UserPreferenceDao` | **Removed:** Fake window title bar / dots, "B.Tech CSE · Final Year" badge.<br>**Renamed:** Sidebar brand to "PrepAI", user block to real full name + Logout.<br>**Added:** "SOON" badge on Mock Interview navigation item. |
| **4** | **Dashboard** | `src/main/resources/fxml/dashboard/dashboard.fxml` | `DashboardController` | `DashboardService`, `QuizAttemptDao`, `QuestionDao`, `CategoryDao` | **Removed:** `person 412` cohort, fake weekly pace text, fake "Streak" & recommendations, fake benchmark badge.<br>**Renamed:** Jargon headers to plain English.<br>**Added:** Real 7-day question delta rule; empty state for users with 0 attempts. |
| **5** | **Practice Setup** | `src/main/resources/fxml/practice/practice-setup.fxml` | `PracticeSetupController` | `QuizService`, `CategoryDao`, `QuestionDao` | **Removed:** "DRILL CONFIGURATION V4", "ADAPTIVE WEIGHTING", fake cutoff text, "Save preset" button, fake benchmark footer.<br>**Renamed:** "Quiz Setup", real question counts per category.<br>**Added:** "Select all" and "Clear" text links under subject grid. |
| **6** | **Active Quiz** | `src/main/resources/fxml/quiz/active-quiz.fxml` | `ActiveQuizController` | `QuizService`, `QuizTimer` | **Removed:** `Session #048`, `WEIGHT: 2.0 PTS`, in-quiz theoretical reference notes, proctor heartbeat / telemetry footer, "TURNS VERMILION" design note.<br>**Renamed:** Plain question index and timer display.<br>**Added:** Overlay stack pane for dialogs; clear answer action; vermilion timer < 2:00. |
| **7** | **Submit Dialog** | `src/main/java/com/prepai/controller/quiz/ActiveQuizController.java` | Embedded in `ActiveQuizController` / Overlay | `QuizService`, `QuizAttemptDao` | **Removed:** `INTEGRITY HASH: SHA-256`, `GATE-CS-2025` test code, telemetry footer.<br>**Renamed:** "Submit Quiz?" with clear unanswered count.<br>**Added:** Background Task execution during submit. |
| **8** | **Time's Up Dialog**| `src/main/java/com/prepai/controller/quiz/ActiveQuizController.java` | Embedded in `ActiveQuizController` / Overlay | `QuizService`, `QuizAttemptDao` | **Removed:** Proctor audio/keystroke telemetry, SHA-256 capture signatures, jargon about "sealed buffer".<br>**Renamed:** "Time's up" with auto-save notification.<br>**Added:** "Calculating your score..." progress state enabling "View results →". |
| **9** | **Quiz Results** | `src/main/resources/fxml/quiz/quiz-results.fxml` | `QuizResultsController` | `AttemptService`, `QuizAttemptDao`, `AnalyticsDao`, `CategoryDao` | **Removed:** `REPORT_REF`, `BENCHMARK`, percentiles, `RELIABILITY INDEX`, `CREDIT YIELD`, fake mastery levels.<br>**Renamed:** "Quiz Results", "Score breakdown", "Your answer", "Correct answer".<br>**Added:** Real delta comparison against user's past average score (omitted if first attempt). |
| **10**| **Answer Review** | `src/main/resources/fxml/quiz/answer-review.fxml` | `AnswerReviewController` | `AttemptService`, `QuizAttemptDao`, `QuestionDao`, `CategoryDao` | **Removed:** `SESSION #DBMS-8402`, weightings, concept ID tags, "Drill Normalization (5 Qs)" button.<br>**Renamed:** Filter chips to `All (N)`, `Incorrect (N)`, `Correct (N)`.<br>**Added:** Question index navigator syncing to filtered items. |
| **11**| **Past Attempts** | `src/main/resources/fxml/attempts/past-attempts.fxml` | `PastAttemptsController` | `AttemptService`, `QuizAttemptDao`, `AnalyticsDao`, `CategoryDao` | **Removed:** "Archive Dossier" jargon, `LEDGER` header, fake cumulative duration placeholders.<br>**Renamed:** Table header to "Action" / "Review →".<br>**Added:** Real 12-items-per-page pagination, Subject & Difficulty filters. |
| **12**| **Progress Analytics**| `src/main/resources/fxml/analytics/analytics.fxml` | `AnalyticsController` | `AnalyticsService`, `QuizAttemptDao`, `CategoryDao` | **Removed:** `COHORT: CS-2025`, `RECORD ID`, unit jargon, `SIGMA ±12.4%` deviation, fake cohort baseline comparisons.<br>**Renamed:** "Progress Analytics", "Score History", "Category Performance".<br>**Added:** Real LineChart (Last 10 / Last 30 / All) and real sorted BarChart. |
| **13**| **Mock Interview** | `src/main/resources/fxml/mock/mock-interview.fxml` | `MockInterviewController` | None (Static presentation) | **Removed:** Fake interview setup, microphone test, audio waveform, fake syllabus alignment checklists.<br>**Renamed:** "Mock Interview (Planned)", "Next Phase Expansion".<br>**Added:** Disabled "Start interview (Planned)" button; clear list of planned AI features. |
| **14**| **Settings** | `src/main/resources/fxml/settings/settings.fxml` | `SettingsController` | `SessionManager`, `ThemeManager`, `UserPreferenceDao` | **Removed:** Fake institutional gateway, username/handle read-only input, version control ledgers.<br>**Renamed:** Dark theme labeled as fully working "Dark Theme" (not "Coming Soon").<br>**Added:** Working instant theme radio toggle (Light / Dark) saved to SQLite. |

---

## 4. Deep-Dive Specification & Data Sources Per Screen

### Screen 1: Sign In (`sign-in.fxml`)
* **Controller:** `com.prepai.controller.auth.SignInController`
* **Layout & Sizing:**
  * Centered card (width: 480px, padding: 32px), full window backdrop (`#F3EFE6` light / `#0F1A15` dark).
  * Segmented pill header: `Sign in` (active vermilion underline or fill) / `Create account` (inactive link).
  * Form inputs: Email (14px font, 12px vertical padding, 1px border), Password + Toggle visibility button (`Show` / `Hide`).
  * Action button: `Sign in →` (vermilion `#E4572E`, full width, height: 44px).
* **Data Sources & Logic:**
  * Method: `AuthService.authenticate(email, rawPassword)`
  * SQL: `SELECT id, full_name, email, password_hash, created_at FROM users WHERE email = ?`
  * PBKDF2 hash verification in background Task; on match, sets `SessionManager.setCurrentUser(user)` and navigates to Dashboard.
* **Stitch Items Removed:**
  * Removed SSO buttons (Google/GitHub), "Forgot password" link, "Keep me signed in" checkbox, fake latency text.

---

### Screen 2: Create Account (`create-account.fxml`)
* **Controller:** `com.prepai.controller.auth.CreateAccountController`
* **Layout & Sizing:**
  * Centered card (width: 480px, padding: 32px).
  * Inputs: Full name, Email, Password + Show toggle, Confirm Password.
  * Live validation checklist widget under Password:
    * Passed state: Lime green check (`#CFE86A` / `#546500`)
    * Pending state: Muted grey circle (`#8A857A`)
    * Items: "At least 8 characters", "One number", "One uppercase letter"
* **Data Sources & Logic:**
  * Method: `AuthService.register(fullName, email, rawPassword)`
  * Validation: Name not blank; Email matches standard regex; Password passes checklist; Confirm matches.
  * SQL: Check uniqueness `SELECT count(*) FROM users WHERE email = ?`, then `INSERT INTO users (full_name, email, password_hash, created_at) VALUES (?, ?, ?, ?)`.
* **Stitch Items Removed:**
  * Removed "Academic Integrity Mandate" checkbox, "Legal identifier", fake capacity indicators.

---

### Screen 3: App Shell (`app-shell.fxml`)
* **Controller:** `com.prepai.controller.shell.AppShellController`
* **Layout & Sizing:**
  * Left Fixed Sidebar: Width `240px`, background `#122018` (light) / `#0A120E` (dark), right border 1px `#24332D` (light) / `#1F2D26` (dark).
  * Brand Block: "PrepAI" (Newsreader Serif 22px, `#F3EFE6`), subtitle "INTERVIEW LAB" (Mono 10px uppercase `#8A968F`).
  * Nav Items: `Dashboard`, `Practice`, `Past Attempts`, `Analytics`, `Mock Interview` (with "SOON" pill), `Settings`.
  * User Footer: Real full name from `SessionManager`, Logout icon button.
  * Content Area: Center of `BorderPane`, dynamic view injected by `ScreenNavigator`.
* **Measurements:** Sidebar `240px`, Content area min `860px` (total min window `1100×680`, default `1440×900`). Screens narrower than 1100px are unsupported.

---

### Screen 4: Dashboard (`dashboard.fxml`)
* **Controller:** `com.prepai.controller.dashboard.DashboardController`
* **Layout & Sizing:**
  * Content padding: `32px` horizontal, `28px` vertical. Gap between sections: `24px`.
  * Header: "Good [morning/afternoon/evening], {firstName}." (Newsreader 32px italic).
    * Subtitle: "You've answered N questions across M quizzes. Keep the momentum going." (Or for a new user: "Take your first quiz to start tracking your progress.")
    * Date: Today's date displayed on the right in monospace.
  * Section 01: Start a new quiz (Width: ~60%):
    * 8 Subject chips (CategoryDao, multi-select, none selected initially).
    * Under subject chips: small "Select all" and "Clear" text links for convenience.
    * Difficulty segmented control: Easy | Medium | Hard (Medium by default).
    * Question count segmented control: 10 | 20 | 30 (20 by default).
    * Clock icon + time limit preview (`count × 75s`, formatted `mm:ss`, e.g. "25:00") + "Auto-submits when time runs out."
    * "Begin quiz →" button: disabled with hint "Pick at least one subject" until ≥ 1 subject chosen. Stores `QuizSetup` in `NavigationState`.
  * Section 02: Your numbers (Width: ~40%):
    * Four rows with hairline separators & large italic serif numerals:
      1. Questions attempted (with "+N in the last 7 days" only when N > 0)
      2. Quizzes completed
      3. Average score (mean of score_percent over submitted attempts, or "—" if 0 attempts)
      4. Best score in vermilion (subtext "<category label> · <Difficulty> · <date>", or "—" if 0 attempts)
  * Section 03: Score history (Width: ~60%):
    * JavaFX LineChart of the last 10 attempts.
    * X labels are attempt sequence numbers (#14, #15...), Y runs 0-100 with ticks at 0/25/50/75/100.
    * Thin ink line, small dot markers, dotted gridlines, no legend, no animation.
    * Dashed horizontal line for user's own average: "Your average {avg}%".
    * Best point highlighted in vermilion. Tooltips show date and score.
    * Empty state for < 2 attempts: "Your score history appears here after your second quiz."
  * Section 04: Subject map (Width: ~40%):
    * 8 category rows: name, thin progress bar, "{percent}% ({correct}/{answered})" in mono.
    * Strongest bar in lime, weakest marked with vermilion marker, rest in ink; unattempted rows show "NOT ATTEMPTED" in grey with empty track.
    * **Subject-map rule**: Rows are sorted by accuracy (correct / answered) descending; unattempted categories go last. A category is eligible for a tag only if it has at least 5 answered questions and at least 2 categories are eligible; the top eligible row gets "STRONGEST" and the bottom one "NEEDS WORK". Nothing else is labelled.
  * Section 05: Recent attempts (Width: ~70%):
    * Columns: Date (relative, e.g. "Today, 15:10"), Subject (first two category names, then "+N"), Difficulty, Score, Time taken, "Review →".
    * Hairline row dividers, no zebra stripes. Footer: "N quizzes in total" and "View all attempts →" link.
    * Empty state for 0 attempts: "No quizzes yet."
  * Mock Interview Tile (Width: ~30%):
    * Dashed border, disabled look, tag "PLANNED", text: "AI-powered mock interviews — planned for the next phase."
* **Data Sources & Logic:**
  * Loaded via `DashboardService.loadDashboard(userId)` on a background Task via `AppExecutor`.
  * Real-time reloading whenever Dashboard is shown.
  * Loading state: "Loading your dashboard…".
  * Failure state: Student-friendly error message with "Try again" button.

---

### Screen 5: Practice Setup (`practice-setup.fxml`)
* **Controller:** `com.prepai.controller.practice.PracticeSetupController`
* **Layout & Sizing:**
  * Page padding: `32px 40px`, max content width: `1100px`.
  * Section 1: Subject Selection (Grid of 8 category cards in 4x2 layout, strictly preserving canonical `sort_order`: Java, OOP, DSA, Algorithms, DBMS, Operating Systems, Computer Networks, Aptitude).
    * Card size: `w-auto`, padding: `16px 20px`. Shows Category name, real question count for currently selected difficulty (10 questions per subject), and user's historical accuracy (e.g. `80%` with horizontal progress bar, or `UNATTEMPTED`).
    * Multi-select with terracotta active border and checkbox check indicator.
    * Convenience links directly underneath: `Select all` · `Clear`.
  * Section 2: Target Difficulty (3 segmented cards: Easy "Definitions and recall.", Medium "Applying concepts.", Hard "Multi-step reasoning and tricky cases."). Single selection.
  * Section 3: Question Volume & Pacing:
    * Quick pick buttons: `10 Qs`, `20 Qs`, `30 Qs`.
    * Stepper control: `[-]` `[N]` `[+]` (5 to 30 questions in increments of 5).
  * Section 4: Receipt Panel ("Your quiz", max width `360px`):
    * Summary fields: Enabled subjects list ("None", single/pair, or `Subj1, Subj2 +N`), target difficulty (`EASY`, `MEDIUM`, `HARD`), effective question count, calculated time limit (`effectiveCount × 75 seconds`, formatted `MM:SS`), and auto-submit notice.
    * Shortfall Notice Banner: Dynamic warning card displayed when available questions < requested count (`"Only {N} questions are available for this selection. Your quiz will have {N} questions."`), clamping effective count to `totalAvailable`.
    * "Begin quiz →" Button: Primary CTA. Disabled when 0 subjects are selected. On click, prepares questions via `QuizService` on an asynchronous background Task and transitions to full-window Active Quiz.
* **Data Sources & Logic:**
  * Categories and counts: `PracticeService.loadPractice(userId)` calling `CategoryDao.findAll()` and `QuestionDao.countByCategoryAndDifficulty()`.
  * Historical accuracy per category: `AnalyticsDao.findCategoryAccuracy(userId)`.

---

### Screen 6: Active Quiz (`active-quiz.fxml`)
* **Controller:** `com.prepai.controller.quiz.ActiveQuizController`
* **Layout & Sizing:**
  * Full window layout (AppShell navigation hidden for uninterrupted focus).
  * Top Bar (`active-quiz-top-bar`):
    * Left: "← Exit quiz" button (triggers exit confirmation dialog).
    * Center: Subject and difficulty breadcrumb (mono text, e.g. `DSA · DBMS · MEDIUM`).
    * Right: Countdown timer card (`timer-box`), mono font (`JetBrains Mono` 18px), shifts to vermilion border and text (`timer-box-warning`) when remaining time <= 120 seconds (`02:00`).
  * Progress Bar: 4px hairline bar (`quiz-progress-bar`) directly beneath top bar with progress label (`X of Y answered`).
  * Two-Column Main Area:
    * Left Question Panel (HBox.hgrow ALWAYS):
      * Question index label: `QUESTION XX / YY` (mono uppercase, muted).
      * Question Prompt: `QuestionTextView` with serif prose (`Newsreader Regular` 20px) and dedicated high-contrast code block cards for triple-backtick Markdown snippets (`JetBrains Mono` 13px, ink-green background `#0A130E`, rounded corners).
      * Option Cards: 4 stacked cards (A, B, C, D). Click or keyboard shortcut selects the option (dark ink background in light mode, lime/vermilion indicator, `SELECTED` tag).
      * Bottom Bar: `← Previous` button, `Clear selection` text link, `Next →` button (switches to `Submit quiz →` on the final question).
    * Right Question Navigator (Fixed width `280px`):
      * Title: "Question navigator".
      * 5-column square button grid (`01` through `30`). Jump directly to any question. State styles: answered (dark ink filled), current active (vermilion border), unanswered (neutral outline).
      * Legend: Answered count, Current active indicator, Unanswered count.
      * `Submit quiz` secondary button.
      * Helper note: "Auto-submits when time runs out".
  * Keyboard Shortcuts:
    * `A`, `B`, `C`, `D`: Select/toggle corresponding answer option.
    * `N` / Right Arrow: Advance to next question.
    * `P` / Left Arrow: Return to previous question.
    * `Esc`: Dismiss open modal dialog safely without side effects.
  * Window Close Interception: Intercepts `WindowEvent.WINDOW_CLOSE_REQUEST` while quiz is active, displaying exit confirmation before closing.
* **Data Sources & Logic:**
  * Question Session: Initialized via `QuizService.prepare(setup)` (shuffling with injected Random, shortfall clamping).
  * State Machine: `QuizSession` tracks answers, navigation boundaries, answered count, and unanswered positions.
  * Timer: `QuizTimer` driven by single-thread daemon ScheduledExecutorService, calculating deadline remaining seconds via `System.nanoTime()`, dispatching ticks and expiration safely to JavaFX thread.

---

### Screens 7 & 8: Submit, Time's Up, and Exit Dialogs
* **Component:** `ModalOverlay` (reusable StackPane overlay with `modal-overlay-scrim` background `rgba(18,32,24,0.45)` in light, `rgba(10,18,14,0.65)` in dark, with `Esc` key safe handler).
* **Submit Confirmation Dialog:**
  * Card: `modal-card`, max width `480px`, centered.
  * Headline: "Submit quiz?".
  * Summary: "You've answered X of Y questions."
  * Unanswered Warning: Displayed in vermilion if unanswered > 0: `"Unanswered: Q4, Q9, Q15"`.
  * Actions: `Keep reviewing` (dismisses modal) | `Submit now` (transitions to "Submitting...", guarded by `SubmitGuard` against double submission).
* **Time's Up Dialog:**
  * Headline: "Time's up".
  * Summary: "Time has expired. Your answers have been submitted automatically."
  * Progress: "CALCULATING YOUR SCORE..." with active progress indicator while background submission transaction saves attempt.
  * Action: Enabled "View results →" button upon successful submission.
* **Exit Confirmation Dialog:**
  * Headline: "Exit quiz?".
  * Summary: "Your answers won't be saved."
  * Actions: `Keep going` (resumes quiz) | `Exit quiz` (cancels timer, cleans up listeners, returns to Practice Setup).
* **Submission Transaction (`QuizService.submit`):**
  * Atomically executed inside a single database transaction via `QuizAttemptDao.saveAttempt`:
    1. Insert row into `quiz_attempts` (userId, difficulty, questionCount, timeLimitSeconds, timeTakenSeconds, correctCount, scorePercent, completedAt).
    2. Batch insert into `attempt_answers` (attemptId, questionId, chosenOption, isCorrect, timeSpentSeconds, questionOrder).

---

### Screen 9: Quiz Results (`quiz-results.fxml`)
* **Controller:** `com.prepai.controller.quiz.QuizResultsController`
* **Layout & Sizing:**
  * Content container: `VBox` (maxWidth `960px`, padding `32px 48px 48px 48px`, alignment `TOP_CENTER`).
  * Mono summary line: `<Subjects> · <DIFFICULTY> · <d Mon>` (JetBrains Mono 12px uppercase, text-muted).
  * Hero Score Card: `card-raised` with padding `40px 48px`, containing:
    * Left side: "YOUR SCORE" label, huge italic serif score (`Newsreader Italic ~110px`, ink text).
    * Vertical hairline divider: `Separator` with orientation `VERTICAL`.
    * Right side: Hairline metrics list:
      * Correct count (Geist SemiBold 18px).
      * Incorrect count (Geist SemiBold 18px) with small subtext `N not answered` underneath when `notAnswered > 0`.
      * Time taken `Xm Ys` with subtext `of Z allowed`.
      * When auto-submitted: Vermilion subtext `"Submitted automatically when time ran out."`
  * Comparison line: Newsreader Italic 18px formatted via `ScoreComparison.format(scorePercent, priorAverage)` (e.g. `22 points above your average of 73%`); completely omitted when there is no prior attempt.
  * Legend: Row with Correct (ink square), Incorrect (vermilion square), Not answered (vermilion outline square).
  * Question Squares Grid: Row/flow of 36x36px question squares (spacing 8px, wrapping up to 30), numbered with 1-based index. Tooltip: `"Question N · Correct/Incorrect/Not answered"`. Clicking any square navigates to Answer Review at that question position with the "All" filter active.
  * Action Buttons:
    * `Review answers →` (vermilion filled button, height 40px).
    * `Start another quiz` (outline secondary button, prefills Practice Setup with identical subjects, difficulty, and question count).
    * `Back to dashboard` (underlined text link).
* **Data Sources & Logic:**
  * Method: `AttemptService.loadResult(userId, attemptId)` -> `ResultData`
  * SQL:
    * Attempt summary: `SELECT * FROM quiz_attempts WHERE id = ?`
    * Categories: `SELECT c.name FROM categories c JOIN quiz_attempt_categories qac ON c.id = qac.category_id WHERE qac.attempt_id = ? ORDER BY c.sort_order ASC`
    * Position statuses: `SELECT q.id, q.category_id, q.difficulty, q.question_text, q.option_a, q.option_b, q.option_c, q.option_d, q.correct_option, q.explanation, qaa.position, qaa.selected_option, qaa.is_correct FROM quiz_attempt_answers qaa JOIN questions q ON q.id = qaa.question_id WHERE qaa.attempt_id = ? ORDER BY qaa.position ASC`
    * Prior average:
      ```sql
      SELECT COUNT(qa.id), AVG(qa.score_percent) FROM quiz_attempts cur JOIN quiz_attempts qa ON qa.user_id = cur.user_id AND (qa.submitted_at < cur.submitted_at OR (qa.submitted_at = cur.submitted_at AND qa.id < cur.id)) WHERE cur.id = ? AND cur.user_id = ?
      ```

---

### Screen 10: Answer Review (`answer-review.fxml`)
* **Controller:** `com.prepai.controller.review.AnswerReviewController`
* **Layout & Sizing:**
  * Top navigation bar:
    * Left: `← Results` link button.
    * Center: Title `<Subjects> · <Difficulty> · <date>` (e.g. `Java, OOP · Medium · 8 Nov 2026`).
    * Right: Segmented filter `All (N) | Incorrect (N) | Correct (N)`. A segment with 0 matches is disabled.
  * Two-column split layout:
    * Left Rail: Scrollable question list (`prefWidth 170px`) with cards for each question in the active filter. Each card shows 1-based question number and SVG icon (tick `Icons.CHECK` for correct, cross `Icons.CLOSE` for incorrect/unanswered). The active question is highlighted.
    * Main Inspection Pane:
      * Mono position counter: `QUESTION X OF Y` (preserving original 1-based quiz position).
      * Question text: Rendered through `QuestionTextView` supporting multi-line fenced code snippets in JetBrains Mono and inline `code` spans.
      * Four options A–D in stored database order:
        * Correct option: Lime left indicator bar (4px) + tag `CORRECT ANSWER` in success token.
        * Selected wrong choice: Vermilion left indicator bar (4px) + tag `YOUR ANSWER`.
        * Selected correct choice: Lime left indicator bar (4px) + both `CORRECT ANSWER` and `YOUR ANSWER` tags.
        * Unanswered question: Vermilion mono banner `NOT ANSWERED` displayed above options, with correct answer still marked.
      * Explanation Card: `card-raised` with headline "Explanation" and Newsreader body text.
      * Bottom Nav: `← Previous` and `Next →` buttons bound to left/right arrow keys; disabled at filter bounds.
* **Data Sources & Logic:**
  * Method: `AttemptService.loadReview(userId, attemptId)` -> `ReviewData`
  * Pure helper: `ReviewNavigator` manages filter-aware indexing, boundary checks, and active item preservation.

---

### Screen 11: Past Attempts (`past-attempts.fxml`)
* **Controller:** `com.prepai.controller.attempts.PastAttemptsController`
* **Layout & Sizing:**
  * Content container: `ScrollPane` with maxWidth `1100px`, padding `32px 48px 48px 48px`.
  * Title: "Past attempts" (headline-lg).
  * Summary strip (from user's entire history): `%d QUIZZES · AVERAGE %s · BEST %s` (or `— QUIZZES · AVERAGE — · BEST —`).
  * Filter bar (`attempts-filter-bar`):
    * Subject ComboBox: `All subjects` + 8 categories in `sort_order`.
    * Difficulty ComboBox: `All difficulties`, `Easy`, `Medium`, `Hard`.
  * Table: 12 rows per page, hairline row dividers, mono numerals, hover highlight.
    * Sortable header buttons with SVG direction arrows (`Icons.ARROW_UP`, `Icons.ARROW_DOWN`): DATE, DIFFICULTY, SCORE, CORRECT, TIME TAKEN. Default is Date descending. Clicking active header flips direction. SUBJECT is not sortable.
    * Columns:
      * DATE: Relative timestamp (e.g. `Today, 08:00`, `6 Nov, 23:20`).
      * SUBJECT: Comma-separated category names (first 2, followed by `(+N)`).
      * DIFFICULTY: Text tag in pill style (`EASY`, `MEDIUM`, `HARD`).
      * SCORE: Whole percentage number + 50px mini ink progress bar.
      * CORRECT: Fraction `X / Y`.
      * TIME TAKEN: Duration formatted as `Xm Ys`.
      * Action: `Review →` link button navigating to Answer Review at Question 1.
  * Pagination row: Mono label `%d–%d of %d` (e.g. `1–12 of 23`), Previous and Next secondary buttons.
  * Empty States:
    * New user (0 attempts total): `card-raised` displaying "No quizzes yet."
    * Filter with 0 matches: `card-raised` displaying "No quizzes match these filters." with "Clear filters" link.
  * Responsive Behavior: At 1280x800 and 1440x900, page scrolls vertically with zero horizontal scroll.
* **Data Sources & Logic:**
  * Summary strip: `SqliteAnalyticsDao.overallStats(userId)`
  * Paginated query: `AttemptService.loadHistory(userId, query)` -> `SqliteQuizAttemptDao.findPage(userId, query)`
    ```sql
    SELECT qa.id, qa.user_id, qa.difficulty, qa.question_count, qa.time_limit_seconds,
           qa.time_taken_seconds, qa.score_percent, qa.correct_count, qa.wrong_count,
           qa.auto_submitted, qa.created_at, qa.submitted_at
    FROM quiz_attempts qa
    WHERE qa.user_id = ?
      [AND EXISTS (SELECT 1 FROM quiz_attempt_categories qac WHERE qac.attempt_id = qa.id AND qac.category_id = ?)]
      [AND qa.difficulty = ?]
    ORDER BY
      [CASE qa.difficulty WHEN 'EASY' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'HARD' THEN 3 END [ASC|DESC] | qa.submitted_at | qa.score_percent | qa.correct_count | qa.time_taken_seconds],
      qa.submitted_at DESC, qa.id DESC
    LIMIT ? OFFSET ?
    ```
  * Filtered count: `SqliteQuizAttemptDao.countFiltered(userId, query)` using matching WHERE criteria.

---

### Screen 12: Progress Analytics (`analytics.fxml`)
* **Controller:** `com.prepai.controller.analytics.ProgressAnalyticsController`
* **Layout & Sizing:**
  * Header: Title `Your progress` (`headline-lg`), Subtitle: `Based on the quizzes you've completed.` (When 0 attempts: `Complete a quiz to see your progress here.`).
  * Top Metrics Strip: Four 44px italic serif numerals divided strictly by 1px vertical hairlines (`metric-strip-card`):
    1. Quizzes completed: `quizzesCompletedValue` (`metric-serif-hero`)
    2. Questions attempted: `questionsAttemptedValue` (`metric-serif-hero`)
    3. Average score: `averageScoreValue` (`metric-serif-hero`, formatted as unweighted mean or `—`)
    4. Best score: `bestScoreValue` (`metric-serif-hero, text-vermilion`, formatted as max score or `—`)
  * Score History Section (Left column, ~60% width):
    * Header with segmented range toggle: `Last 10` | `Last 30` (default) | `All` (`segmented-group`, `segmented-btn`).
    * Meta labels: `Your average %s` (all-time average dashed guideline) and `Best · %s` (highest score in slice with ties to most recent).
    * JavaFX `LineChart<Number, Number>`:
      * X-axis (`NumberAxis`): Formatted with `#` prefix (`#1`, `#16`, etc.) with dynamic tick units ensuring at most ~10 tick labels without overlap.
      * Y-axis (`NumberAxis`): 0 to 100 with tick unit 25, formatted with `%` suffix.
      * Styling: Thin ink line (`-color-text-primary`), small dot markers, dotted gridlines (`-fx-stroke-dash-array: 2 4`), tooltips on hover (`Quiz #N · d MMM · X%`).
      * Vermilion marker dot on the highest point in slice (`chart-point-best`).
      * Empty state placeholder: `"Your score history appears here after your second quiz."` when `< 2` attempts.
  * Subject Performance Section (Right column, ~40% width):
    * Header: `"Subject performance"`, Subtitle: `"8 SUBJECTS · RANKED BY MASTERY"`.
    * 8 ranked subject rows in `SubjectRanking` order:
      * Two-digit index (`01`..`08`), Subject name (`nameLabel`), optional tag (`STRONGEST` lime pill, `NEEDS WORK` vermilion pill), right-aligned mono stats (`88%   58 of 66 answered` or `NOT ATTEMPTED`).
      * Horizontal progress bars (6px height): lime for strongest, vermilion for weakest, ink for standard, empty hairline track for unattempted.
  * Quiet Callouts Section (Bottom):
    * Two quiet callout cards with 4px accent indicator:
      * Left: `STRONGEST` lime indicator, title `{Subject} · {Accuracy}%`, subtext `({Correct} of {Answered} answered)`.
      * Right: `NEEDS WORK` vermilion indicator, title `{Subject} · {Accuracy}%`, subtext `({Correct} of {Answered} answered)`.
    * When `< 2` eligible subjects: single quiet callout banner: `"Answer at least 5 questions in two subjects to see your strongest and weakest subjects."`.
* **Data Sources & Logic:**
  * Top Strip: `SqliteAnalyticsDao.overallStats(userId)`:
    ```sql
    SELECT COUNT(*) AS total_attempts,
           (SELECT COUNT(*) FROM attempt_answers aa JOIN quiz_attempts qa ON qa.id = aa.attempt_id WHERE qa.user_id = ? AND aa.selected_option IS NOT NULL) AS total_answered,
           COALESCE(AVG(score_percent), 0.0) AS avg_score,
           COALESCE(MAX(score_percent), 0.0) AS max_score
    FROM quiz_attempts WHERE user_id = ?
    ```
  * Score History series: `SqliteAnalyticsDao.allScores(userId)`:
    ```sql
    SELECT id, submitted_at, score_percent FROM quiz_attempts
    WHERE user_id = ?
    ORDER BY submitted_at ASC, id ASC
    ```
  * Subject Performance: `SqliteAnalyticsDao.categoryPerformance(userId)`:
    ```sql
    SELECT c.id, c.name, COUNT(CASE WHEN aa.selected_option IS NOT NULL THEN 1 END) AS answered, COUNT(CASE WHEN aa.is_correct = 1 THEN 1 END) AS correct FROM categories c LEFT JOIN questions q ON q.category_id = c.id LEFT JOIN attempt_answers aa ON aa.question_id = q.id AND aa.attempt_id IN (SELECT id FROM quiz_attempts WHERE user_id = ?) GROUP BY c.id, c.name, c.sort_order ORDER BY c.sort_order ASC
    ```
  * In-Memory Slicing & Ranking:
    * `com.prepai.util.ScoreRange.apply(list)`: Pure slicing for `LAST_10`, `LAST_30`, and `ALL`.
    * `com.prepai.util.SubjectRanking.rank(allCategories, queriedPerf)`: Pure ranking sorting attempted by accuracy descending, ties broken by answered descending, then `sort_order` ascending; unattempted subjects last by `sort_order` ascending. Tag eligibility requires `>= 5` answered questions in at least 2 subjects.

---

### Screen 13: Mock Interview — Placeholder (`mock-interview.fxml`)
* **Controller:** `com.prepai.controller.mock.MockInterviewController`
* **Layout & Sizing (from Stitch HTML):**
  * Sidebar badge: `SOON` (JetBrains Mono 9px uppercase pill).
  * Main Header: "Mock Interview" (Newsreader Serif 32px), tag: "PLANNED — NEXT PHASE" (Vermilion badge 10px uppercase).
  * Editorial Paragraph: "A future module for rehearsing a full interview, with follow-up questions based on your answers." (14px serif/sans text, max-width 640px).
  * Action Button: Disabled button labeled `Start interview` with tooltip `Not available yet`.
  * Grid of 10 Planned Capability Cards (2 columns, dashed border `-fx-border-style: dashed; -fx-border-color: -color-hairline; -fx-border-radius: 8px;`, padding 16px):
    1. AI-generated technical and aptitude questions (`PLANNED`)
    2. AI evaluation of descriptive answers (`PLANNED`)
    3. Personalised feedback and improvement suggestions (`PLANNED`)
    4. AI-powered mock interviews (`PLANNED`)
    5. Follow-up questions based on your previous answers (`PLANNED`)
    6. Resume upload and analysis (`PLANNED`)
    7. Interview questions based on your resume (`PLANNED`)
    8. Question difficulty that adapts to you (`PLANNED`)
    9. Personalised study plans (`PLANNED`)
    10. Coding question evaluation (`PLANNED`)
  * Hard Rule: No fake waveforms, no microphone input, no mock interview sessions, no fake audio transcript.

---

### Screen 14: Settings (`settings.fxml`)
* **Controller:** `com.prepai.controller.settings.SettingsController`
* **Layout & Sizing (from Stitch HTML):**
  * Header: Title "Settings" (Newsreader 28px serif), Subtitle "Your account and how PrepAI looks." (13px muted).
  * Two-column split layout:
    * Left anchor navigation (width: ~200px): `01. PROFILE`, `02. APPEARANCE`, `03. ABOUT`, `04. SESSION`. Clicking scrolls to corresponding section.
    * Right vertical content (max-width: 720px, spacing 24px):
  * Section 1: User Profile (`#profileSection`):
    * Header: "Profile"
    * Read-only rows: Full name, Email, Member since (formatted via `DisplayFormat.fullDate` as e.g. "8 Nov 2026").
  * Section 2: Appearance & Theme (`#appearanceSection`):
    * Header: "Appearance", label: "Theme"
    * Miniature preview cards (Light and Dark) styled using preview tokens (`-preview-light-*` and `-preview-dark-*`) with identical hex in both theme stylesheets.
    * Active theme card highlighted with 2px vermilion border and check icon.
    * Helper line: "Applies immediately and is saved to your account."
    * Full keyboard navigation (arrow keys, Enter/Space) with focus rings.
    * Save failure message: "Theme changed, but we couldn't save it." with "Try again" button.
  * Section 3: About Application (`#aboutSection`):
    * Header: "About"
    * Product name: "PrepAI"
    * Tagline: "Interview preparation for students and job seekers."
    * Version: "Version 1.0" (`AppConfig.VERSION`)
    * Stack: "Built with Java, JavaFX and SQLite."
    * Data note: "Your quizzes and results are stored only on this computer."
    * AI note: "AI features are planned for a future version."
  * Section 4: Session Control (`#sessionSection`):
    * Header: "Session"
    * "Log out" button (outlined vermilion text `.btn-logout-vermilion`).
    * Helper note: "You'll return to the sign-in screen."
* **Data Sources & Logic:**
  * Profile Data: `SettingsService.load(userId)` -> `SqliteUserDao.findById`
    ```sql
    SELECT id, full_name, email, password_hash, created_at FROM users WHERE id = ?
    ```
  * Theme Persistence: `SettingsService.saveTheme(userId, theme)` -> `SqliteUserPreferenceDao.saveTheme`
    ```sql
    INSERT INTO user_preferences (user_id, theme) VALUES (?, ?) ON CONFLICT(user_id) DO UPDATE SET theme = excluded.theme
    ```
  * Theme Retrieval: `SqliteUserPreferenceDao.getTheme`
    ```sql
    SELECT theme FROM user_preferences WHERE user_id = ?
    ```
* **Known Limitation:**
  * Sign In and Create Account always open in Light theme. The saved theme loads after login (defaulting to Light if the user has no preference row). On logout, the current theme is preserved on the Sign In screen.

---

## 5. Technical Adaptations for Plain JavaFX CSS

| Stitch (Tailwind / Web CSS) | Plain JavaFX Equivalent | Implementation Details |
|---|---|---|
| `backdrop-blur-md`, `blur(12px)` | Semi-transparent flat color fill | `rgba(18, 32, 24, 0.45)` for modals. No expensive or unsupported blur filters. |
| Box shadows (`shadow-sm`, `shadow-lg`) | Surface step contrast & 1px borders | JavaFX `DropShadow` can cause performance degradation on large layouts. Replaced with flat 1px `-color-hairline` borders and surface tone differences (`-color-card-bg` vs `-color-card-raised`). |
| `letter-spacing: 0.08em` | Uppercase text + font size adjustment | JavaFX CSS does not support `-fx-letter-spacing`. Emulated by `.toUpperCase()` on `JetBrains Mono` and 10px–11px sizing. |
| Flexbox auto-wrap (`flex-wrap`) | `FlowPane` or `GridPane` with column constraints | Used `GridPane` with percentage width constraints for consistent multi-column cards (e.g. subject tiles, options). |
| SVG icons via web fonts / ligatures | `SVGPath` nodes with CSS `-fx-fill` | Created an `Icons` utility providing raw SVG path strings styled using JavaFX looked-up colors. Eliminates font ligature rendering issues in JavaFX. |
| Variable fonts (`wght 100..900`) | Static TTF font files | Bundled static TTF files (`Regular.ttf`, `Medium.ttf`, `SemiBold.ttf`, `Italic.ttf`) to avoid JavaFX variable font parsing bugs. |
| Tailwind CSS gradients | Flat solid colors | All buttons and card backgrounds use pure solid flat colors (`-color-vermilion`, `-color-card-bg`, etc.). |
| Dotted/dashed lines (`border-dashed`) | `-fx-border-style: dashed` | Native JavaFX CSS dashed border styles used for "PLANNED" cards and chart average gridlines. |

---

## 6. Layout Measurements Reference

* **Target Window Resolution:** Default `1440 × 900` px; Minimum `1100 × 680` px (resizable). Initial size is calculated via `WindowSizing` as `min(1440x900, 90% of screen visual bounds)` and centered on screen. Screens narrower than 1100px are not supported.
* **Sidebar Dimensions:** Width fixed `240px`, height `100%`.
* **Content View Padding:** `32px` horizontal, `28px` vertical.
* **Standard Card Padding:** `20px` to `24px`.
* **Compact Card / Tile Padding:** `12px` to `16px`.
* **Element Spacings (Gaps):**
  * Section gap: `24px` to `28px`.
  * Grid card gap: `16px`.
  * Form input vertical gap: `14px`.
  * Chip / Pill gap: `8px`.
* **Border Radii:**
  * Small (buttons, chips, inputs): `4px` (`-fx-background-radius: 4; -fx-border-radius: 4;`)
  * Medium (cards, dialogs): `8px` (`-fx-background-radius: 8; -fx-border-radius: 8;`)
  * Full (pills, badges): `12px` to `16px`.

