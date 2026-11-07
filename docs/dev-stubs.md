# PrepAI Development Stubs Register

This document registers temporary developer preview stubs. As features are implemented end-to-end, stubs are replaced with verified production components.

| File | Component / Stub | Description | Status |
|---|---|---|---|
| `com.prepai.controller.auth.SignInController` | Dev Sign In Bypass | When launched with `--dev`, clicking `Sign in →` previously bypassed auth. Removed in Phase 3; sign in now performs real asynchronous database authentication and session creation. | REMOVED in Phase 3 |
| `com.prepai.controller.shell.AppShellController` | Mock Sidebar User Identity | Sidebar previously defaulted to hardcoded profile ("Ananya Kumar"). Removed in Phase 3; user block now dynamically binds to `SessionManager.getCurrentUser()` with initials avatar and personalized greeting. | REMOVED in Phase 3 |
| `src/main/resources/fxml/shell/app-shell.fxml` | Preview Metric Cards | Displays static preview metrics ("412 questions", "23 quizzes", "72% avg", "94% best") and developer shortcut hints within the content area. Visible only in `--dev` mode. | Scheduled for Phase 4 (Dashboard & Navigation Routing) |
