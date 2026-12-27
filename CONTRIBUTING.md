# Contributing & Git Workflow — LazyScroll

This project follows **Conventional Commits 1.0.0** and keeps every logical feature, fix, test suite, tool, and documentation update in focused commits.

See [AGENTS.md](AGENTS.md) for the complete permanent project rules.

## Commit Format

```
<type>(<scope>): <description>
```

Examples:
- `feat(controls): detect physical volume button events`
- `fix(privacy): remove transitive network permissions`
- `test(gestures): validate swipe coordinate calculations`
- `chore(adb): automate device deployment and app launch`
- `docs(readme): document project features and installation`

## Local Verification Commands

```powershell
# Build debug APK
.\scripts\build.ps1

# Run unit tests & lint
.\gradlew.bat testDebugUnitTest lintDebug --no-daemon

# Deploy update without clearing app data
.\scripts\deploy.ps1 -Launch

# Run non-destructive instrumented tests on connected device
.\scripts\test-ui.ps1

# Monitor LazyScroll-only Logcat
.\scripts\logcat.ps1 -Level W
```

## Safety Guidelines

- Never commit keystores, passwords, `.env` files, APKs, AABs, or personal device serials.
- Always update devices using `adb install -r` to preserve user settings and Accessibility state.
- Do not push, rewrite history, or create release tags without explicit approval.
