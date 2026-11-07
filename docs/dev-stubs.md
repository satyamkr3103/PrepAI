# PrepAI Development Stubs Register

This document registers temporary developer preview stubs and tooling. As features are implemented end-to-end, stubs are replaced with verified production components.

| Component / File | Description | Status / Planned Removal |
|---|---|---|
| `com.prepai.util.DevSnapshot` | Visual snapshot capture tool (`--snapshot`). Generates multi-resolution (1440x900, 1280x800) light and dark PNG renders for visual comparison. | Dev tool; scheduled for removal in Phase 8 |
| `src/main/resources/fxml/shell/app-shell.fxml` (Preview Metric Cards) | Displays static preview metrics ("412 questions", "23 quizzes", "72% avg", "94% best") and developer shortcut hints within the content area. Visible only in `--dev` mode. | Scheduled for Phase 4 (Dashboard & Navigation Routing) |
| `com.prepai.controller.auth.SignInController` (Dev Sign In Bypass) | Dev bypass skipping authentication validation. | REMOVED in Phase 3 |
| `com.prepai.controller.shell.AppShellController` (Mock Sidebar User Identity) | Hardcoded profile ("Ananya Kumar") in sidebar footer. | REMOVED in Phase 3 |
