# PrepAI Development Stubs Register

This document registers temporary developer preview stubs and tooling. As features are implemented end-to-end, stubs are replaced with verified production components.

| Component / File | Description | Status / Planned Removal |
|---|---|---|
| `Results Placeholder Panel` | Temporary card in AppShell displaying saved attempt ID. Replaced with full Quiz Results screen in Phase 5B. | REMOVED in Phase 5B |
| `Review Placeholder Panel & NavigationState Hand-off` | Temporary placeholder card in AppShell displaying pending target attempt ID. Replaced with full Answer Review screen in Phase 5B. | REMOVED in Phase 5B |
| `Past Attempts Placeholder Panel` | Temporary placeholder card in AppShell for attempt history. Replaced with full Past Attempts screen in Phase 5B. | REMOVED in Phase 5B |
| `Practice Placeholder Panel & NavigationState Hand-off` | Replaced with full Practice Setup screen in Phase 5A | REMOVED in Phase 5A |
| `Progress Analytics Placeholder Panel` | Temporary placeholder card in AppShell for analytics trends. Replaced with full Progress Analytics screen in Phase 6. | REMOVED in Phase 6 |
| `Settings Placeholder Panel` | Temporary placeholder card in AppShell for preferences. Replaced with full Settings screen in Phase 7. | REMOVED in Phase 7 |
| `Mock Interview Placeholder Panel` | Temporary placeholder card in AppShell. Replaced with full calm editorial Mock Interview view in Phase 7. | REMOVED in Phase 7 |
| `com.prepai.util.DevSnapshot` (`src/main/java/com/prepai/util/DevSnapshot.java:37`) | Visual snapshot harness triggered by `--snapshot`. Generates multi-resolution (1440x900, 1280x800) light and dark PNG renders for visual comparison. | Dev tool; scheduled for removal in Phase 8 |
| `PrepAIApp` Developer Shortcuts (`src/main/java/com/prepai/PrepAIApp.java:119-148`) | Keyboard shortcuts `Ctrl+Shift+D` (theme toggle) and `Ctrl+Shift+S` (view toggle) for rapid UI inspection. Inaccessible without `--dev`. | Dev tool; scheduled for removal in Phase 8 |
| `LaunchOptions` overrides (`src/main/java/com/prepai/config/LaunchOptions.java:47-90`) | Developer CLI flags `--seconds-per-question=N` and `--db=path` for custom timer and test databases. Inaccessible without `--dev`. | Dev tool; scheduled for removal in Phase 8 |
| `AccessPolicy.canOpen` dev bypass (`src/main/java/com/prepai/util/AccessPolicy.java:18`) | Bypasses session check for protected screens when `devMode=true`. Without `--dev`, strictly blocks unauthenticated access. | Dev tool; scheduled for removal in Phase 8 |
| `AppShellController` fallback identity (`src/main/java/com/prepai/controller/shell/AppShellController.java:102-112`) | Populates sidebar profile with `"Demo User"`, `"demo@example.com"`, `"DU"` strictly when `currentUser == null` and `AppConfig.isDevMode()`. Never shown on normal launch. | Dev tool; scheduled for removal in Phase 8 |
| `src/main/resources/fxml/shell/app-shell.fxml` (Preview Metric Cards) | Displays static preview metrics and developer shortcut hints. | REMOVED in Phase 4 |
| `com.prepai.controller.auth.SignInController` (Dev Sign In Bypass) | Dev bypass skipping authentication validation. | REMOVED in Phase 3 |
| `com.prepai.controller.shell.AppShellController` (Mock Sidebar User Identity) | Hardcoded profile ("Ananya Kumar") in sidebar footer. | REMOVED in Phase 3 |
