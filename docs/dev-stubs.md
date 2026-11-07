# PrepAI Development Stubs Register

This document registers temporary developer preview stubs introduced for Phase 1 visual verification. All stubs are strictly gated behind the `--dev` CLI flag and will be removed in subsequent implementation phases.

| File | Component / Stub | Description | Planned Removal Phase |
|---|---|---|---|
| `com.prepai.controller.auth.SignInController` | Dev Sign In Bypass | When launched with `--dev`, clicking `Sign in →` skips authentication validation and navigates directly to `AppShell`. In standard launches, an informative Phase 3 activation prompt is displayed instead. | Phase 3 (Authentication & Session Management) |
| `com.prepai.controller.shell.AppShellController` | Mock Sidebar User Identity | Under `--dev`, populates the sidebar footer block with stub student profile ("Ananya Kumar", `ananya@university.edu`). In standard mode, labels remain blank until populated by an authenticated user session. | Phase 3 (Authentication & Session Management) |
| `src/main/resources/fxml/shell/app-shell.fxml` | Preview Metric Cards | Displays static preview metrics ("412 questions", "23 quizzes", "72% avg", "94% best") and developer shortcut hints within the content area. Visible only in `--dev` mode. | Phase 4 (Dashboard & Navigation Routing) |

