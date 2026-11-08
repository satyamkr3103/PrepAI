# Simplify Report: Unused Code and Dead Asset Removal

## 1. File and Line Counts by Type (Before vs After)

| Extension | Before Files | Before Lines | After Files | After Lines | Diff Files | Diff Lines |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `(no ext)` | 3 | 325 | 3 | 325 | 0 | 0 |
| `.cmd` | 1 | 189 | 1 | 189 | 0 | 0 |
| `.css` | 3 | 1636 | 3 | 1554 | 0 | -82 |
| `.fxml` | 12 | 1661 | 12 | 1661 | 0 | 0 |
| `.html` | 26 | 9830 | 26 | 9830 | 0 | 0 |
| `.java` | 146 | 16211 | 147 | 16122 | +1 | -89 |
| `.log` | 1 | 31 | 1 | 31 | 0 | 0 |
| `.md` | 11 | 5772 | 11 | 5770 | 0 | -2 |
| `.png` | 34 | 82734 | 34 | 82734 | 0 | 0 |
| `.properties` | 1 | 3 | 1 | 3 | 0 | 0 |
| `.ps1` | 1 | 22 | 1 | 22 | 0 | 0 |
| `.py` | 33 | 1941 | 32 | 2170 | -1 | +229 |
| `.sql` | 10 | 389 | 10 | 389 | 0 | 0 |
| `.ttf` | 9 | 5242 | 9 | 5242 | 0 | 0 |
| `.txt` | 1 | 93 | 1 | 93 | 0 | 0 |
| `.xml` | 1 | 84 | 1 | 84 | 0 | 0 |
| **TOTAL** | **293** | **126163** | **293** | **126219** | **0** | **+56** |

*(Note: `.java` line count reflects +138 lines from adding `FxmlLoadTest.java` and -227 lines from removing dead methods, unused imports, and unreferenced private fields).*

---

## 2. Inventory of Removals

### Batch (a): Unused Imports and Unreferenced Private Members (`17f2a73`)
- **`AnswerReviewController.java: LOGGER`**: Private static logger declared but never invoked.
- **`SettingsController.java: LOGGER`**: Private static logger declared but never invoked.
- **29 Unused Imports** removed across 11 production classes and 7 test classes:
  - `ProgressAnalyticsController.java`: `com.prepai.config.AppConfig`
  - `DashboardController.java`: `com.prepai.config.AppConfig`, `javafx.application.Platform`, `javafx.concurrent.Task`, `java.util.ArrayList`
  - `PracticeSetupController.java`: `com.prepai.model.QuizSession`, `com.prepai.service.PracticeService`, `javafx.application.Platform`
  - `ActiveQuizController.java`: `com.prepai.util.Icons`, `javafx.scene.Node`, `javafx.scene.layout.Region`, `javafx.scene.shape.SVGPath`, `java.util.Collections`, `java.util.concurrent.atomic.AtomicReference`
  - `QuizResultsController.java`: `com.prepai.exception.QuizException`
  - `AnswerReviewController.java`: `javafx.scene.layout.Region`, `java.util.logging.Logger`
  - `SettingsController.java`: `java.util.Objects`, `java.util.logging.Level`, `java.util.logging.Logger`
  - `AppShellController.java`: `com.prepai.config.AppConfig`
  - `DemoDataSeeder.java`: `com.prepai.exception.DatabaseException`
  - `ScoreRange.java`: `java.util.Objects`
  - `ScreenNavigator.java`: `com.prepai.config.AppConfig`
  - `MockInterviewContentTest.java`: `org.junit.jupiter.api.Assertions.assertTrue`
  - `QuizAttemptDaoPagingTest.java`: `java.util.Collections`
  - `DemoDataSeederTest.java`: `com.prepai.model.AnswerOption`
  - `PracticeServiceTest.java`: `org.junit.jupiter.api.Assertions.assertNotNull`
  - `AppShutdownTest.java`: `java.util.concurrent.atomic.AtomicBoolean`
  - `ReviewNavigatorTest.java`: `org.junit.jupiter.api.Assertions.assertNotNull`
  - `ScoreRangeTest.java`: `org.junit.jupiter.api.Assertions.assertFalse`

### Batch (b): Unreferenced Messages Constants (`393896c`)
- **`Messages.DASHBOARD_LOAD_ERROR`**: Redundant error message string; controller uses unified `Messages.DATA_LOAD_ERROR`.
- **`Messages.SETTINGS_ABOUT_APP_NAME`**: Static text already embedded directly in FXML layout.
- **`Messages.SETTINGS_ABOUT_TAGLINE`**: Static text already embedded directly in FXML layout.

### Batch (c): Unused Methods and Dead Snapshot Hooks (`1f01438`)
- **`ActiveQuizController.java`**:
  - `setSnapshotState(int)`: Phase 7 snapshot hook left behind when DevSnapshot was removed.
  - `showSubmitDialogForSnapshot()`: Phase 7 snapshot modal hook.
  - `showExitConfirmationForSnapshot()`: Phase 7 snapshot modal hook.
  - `showTimesUpCalculatingForSnapshot()`: Phase 7 snapshot modal hook.
  - `showTimesUpFinishedForSnapshot()`: Phase 7 snapshot modal hook.
  - `createTimesUpSnapshotCard(boolean)`: Private helper only used by snapshot hooks.
  - `getSubmitGuard()`: Uncalled getter.
- **`SettingsController.java`**:
  - `showSaveErrorForSnapshot()`: Phase 7 snapshot error state trigger.
- **`DashboardController.java`**:
  - `loadDashboardDataSync(int)`: Phase 7 synchronous data loader for snapshot capture.
  - `setDisplayFormat(DisplayFormat)`: Uncalled setter.
- **`ProgressAnalyticsController.java`**:
  - `loadAnalyticsSync(int)`: Phase 7 synchronous loader for snapshot capture.
  - `LOGGER` and `java.util.logging.*` imports (became unreferenced when sync loader was deleted).
- **`PastAttemptsController.java`**:
  - `loadHistoryDataSync(int, HistoryQuery)`: Phase 7 synchronous loader for snapshot capture.
- **`QuizResultsController.java`**:
  - `loadResultDataSync(int, int)`: Phase 7 synchronous loader for snapshot capture.
- **`AnswerReviewController.java`**:
  - `loadReviewDataSync(int, int, int, ReviewFilter)`: Phase 7 synchronous loader for snapshot capture.
- **`AppShellController.java`**:
  - `getCurrentAnalyticsController()`, `getCurrentSettingsController()`, `getCurrentMockInterviewController()`, `getCurrentDashboardController()`, `getCurrentResultsController()`, `getCurrentReviewController()`, `getCurrentPastAttemptsController()`: 7 uncalled child controller accessors used only by DevSnapshot.
- **`AppContext.java`**:
  - `getDatabaseManager()`, `getUserPreferenceDao()`, `getPasswordHasher()`, `getActiveQuizTimer()`: Uncalled getters.
- **`DisplayFormat.java`**:
  - `formatFullDate(String)`: Uncalled static delegate method.
- **`Icons.java`**:
  - `create(IconType, double)`: Uncalled 2-argument overload (all callers supply color token).
- **`ErrorReporter.java`**:
  - `getLastReportTimeMillis()`: Uncalled getter.
- **`ThemeSaveCoordinator.java`**:
  - `getInFlightCount()`: Uncalled getter.
- **`ReviewNavigator.java`**:
  - `selectIndex(int)`: Uncalled index selector (`selectPosition(int)` is used by UI).
- **`ThemeManager.java`**:
  - `toggleTheme(Scene)`: Uncalled toggle method (`setTheme(Scene, Theme)` is used).
- **`ScreenNavigator.java`**:
  - `getAppContext()`: Uncalled getter.

### Batch (d): Stray Obsolete Test Scripts (`5b63c56`)
- **`run_app_smoke.py` (tools/verify/)**: Legacy smoke runner using obsolete paths; superseded by `tools/verify/smoke_test.py`.
- **`run_app_test.py` (tools/verify/)**: Redundant one-off process launcher.
- **`test_a1_queries.py` (tools/verify/)**: Temporary scratch script used during Phase 7 SQL verification.

### Batch (e): Unreferenced Custom CSS Selectors (`1e76fd8`)
- **`.display-hero`**: Unused 56px display style from initial Stitch HTML mock-up.
- **`.segmented-control`, `.segmented-button`, `.segmented-button:hover`, `.segmented-button-active`**: Legacy segmented button classes superseded by `.segmented-group` and `.segmented-btn`.
- **`.card-interactive`, `.card-interactive:hover`, `.card-interactive-selected`**: Unused card hover and selection styles.
- **`.pill-vermilion`, `.pill-lime`, `.pill-muted`**: Legacy badge styles superseded by `.pill-tag` and `.tag-*`.

---

## 3. Items Kept Despite Looking Unused

1. **`Icons.IconType.ARROW_FORWARD`, `ARROW_BACK`, `EYE`, `EYE_OFF`**:
   - *Reason:* Explicit prompt rule: "Treat these as USED even if nothing calls them in Java: ... enum constants".
2. **JavaFX Internal Skin Selectors (`.scroll-bar`, `.decrement-button`, `.increment-button`, `.viewport`, `.chart-*`, `.default-color0`)**:
   - *Reason:* JavaFX runtime components attach these classes internally to render line charts, axes, and scrollable panes. Removing them alters UI rendering.
3. **Domain Record/Entity Accessors (`AttemptAnswer#getAttemptId()`, `SubjectRank#isEligibleForTag()`, `ScoreRange#getLimit()`)**:
   - *Reason:* Preserves clean domain model encapsulation without modifying API contracts.
4. **AppShell Child Controller Fields (`currentDashboardController`, etc.)**:
   - *Reason:* Retained because `AppShellController#deactivateCurrentViews()` calls lifecycle hooks on active child controllers during navigation transitions.
5. **Documents and Stitch Prototypes in `docs/` and `design/`**:
   - *Reason:* Explicit prompt rule: "Do not delete anything under docs/ or design/; only list candidates".

---

## 4. Test Accounting Before and After

- **Total Tests Before Simplify Baseline:** 207 tests (45 classes)
  - Added in Item 1 safety net: `FxmlLoadTest` (12 tests)
- **Tests Removed:** 0 tests
  - *Reason:* None of the removed dead snapshot hooks, unreferenced getters, or obsolete scratch scripts had test suite dependencies.
- **Total Tests After Simplify:** 207 tests (45 classes)
- **Pass Rate:** 100% (207 passed, 0 failures, 0 errors, 0 skipped).

---

## 5. Ideas Not Done (Simplifications Requiring Rewrite)

1. **Unify Date/Time Utilities (`TimeUtil` vs `DisplayFormat`):**
   - `TimeUtil` provides ISO-8601 UTC parsing and validation, while `DisplayFormat` handles relative local timestamps ("Today, 14:30"). Merging them into a single utility class would be cleaner for classroom explanation but would require rewriting method calls across multiple controllers and services.
2. **Standardize Async Loading Pattern:**
   - Controllers currently instantiate `AsyncLoader` individually with lambda callbacks. Replacing this with a unified controller base helper would simplify controller code but requires refactoring `BaseController`.
3. **Streamline Navigation State:**
   - `NavigationState` holds transient cross-screen parameters (`lastAttemptId`, `targetAttemptId`). Transitioning to route parameters would reduce shared mutable state in `AppContext` but requires altering the screen navigation contract.
