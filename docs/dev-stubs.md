# PrepAI Development Stubs Register

This document registers temporary developer preview stubs and tooling. As features are implemented end-to-end, stubs are replaced with verified production components.

| Component / File | Description | Status / Planned Removal |
|---|---|---|
| `Results Placeholder Panel` | Temporary card in AppShell displaying saved attempt ID. Replaced with full Quiz Results screen in Phase 5B. | REMOVED in Phase 5B |
| `Review Placeholder Panel & NavigationState Hand-off` | Temporary placeholder card in AppShell displaying pending target attempt ID. Replaced with full Answer Review screen in Phase 5B. | REMOVED in Phase 5B |
| `Past Attempts Placeholder Panel` | Temporary placeholder card in AppShell for attempt history. Replaced with full Past Attempts screen in Phase 5B. | REMOVED in Phase 5B |
| `Practice Placeholder Panel & NavigationState Hand-off` | Replaced with full Practice Setup screen in Phase 5A | REMOVED in Phase 5A |
| `Progress Analytics Placeholder Panel` | Temporary placeholder card in AppShell for analytics trends. Replaced with full Progress Analytics screen in Phase 6. | REMOVED in Phase 6 |
| `Settings Placeholder Panel` | Temporary placeholder card in AppShell for preferences. | Scheduled for Phase 7 (Settings & Profile) |
| `Mock Interview Placeholder Panel` | Sidebar item with "SOON" badge pointing to placeholder view. | Future phase |
| `com.prepai.util.DevSnapshot` | Visual snapshot capture tool (`--snapshot`). Generates multi-resolution (1440x900, 1280x800) light and dark PNG renders for visual comparison. | Dev tool; scheduled for removal in Phase 8 |
| `PrepAIApp` Developer Shortcuts (`Ctrl+Shift+D`, `Ctrl+Shift+S`, `--seconds-per-question=N`) | Keyboard shortcuts and CLI flags for rapid view/theme toggling and fast timer during pair-programming. Inaccessible without `--dev`. | Dev tool; scheduled for removal in Phase 8 |
| `src/main/resources/fxml/shell/app-shell.fxml` (Preview Metric Cards) | Displays static preview metrics and developer shortcut hints. | REMOVED in Phase 4 |
| `com.prepai.controller.auth.SignInController` (Dev Sign In Bypass) | Dev bypass skipping authentication validation. | REMOVED in Phase 3 |
| `com.prepai.controller.shell.AppShellController` (Dev Fallback User Identity) | Fallback profile ("Ananya Kumar", `demo@example.com`, `AK`) for sidebar footer when opened without authentication strictly under `--dev` or `--snapshot`. Completely inaccessible in production builds without `--dev`. | Dev tool; scheduled for removal in Phase 8 |
| `com.prepai.controller.shell.AppShellController` (Mock Sidebar User Identity) | Hardcoded profile ("Ananya Kumar") in sidebar footer. | REMOVED in Phase 3 |
