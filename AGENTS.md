# LazyScroll — Permanent Project Rules (`AGENTS.md`)

These rules apply to every development task, bug fix, refactor, test, and documentation update in **LazyScroll** (`com.lazyscroll.app`).

## 1. Git Version Control & Conventional Commits

Follow **Conventional Commits 1.0.0**:

```
<type>(<scope>): <description>
```

Allowed types: `feat`, `fix`, `refactor`, `perf`, `test`, `docs`, `style`, `build`, `ci`, `chore`, `revert`.

Rules:
- Imperative present tense, lowercase description, no trailing full stop.
- Keep the subject line under 72 characters.
- Always include a descriptive scope (e.g. `accessibility`, `controls`, `gestures`, `privacy`, `home`, `apps`, `timer`, `analytics`, `tile`, `adb`, `scripts`, `readme`).
- Explain *why* in the commit body when appropriate, and cite real verification results (never fabricate test output).
- Avoid generic messages (`update`, `changes`, `final`, `done`, `fixed`, `bug fix`, `updated code`, `complete project`, `latest version`, `working now`).

## 2. Permanent Feature-Wise Development Workflow

For every future task:
1. Inspect the current Git working tree (`git status`, `git diff`).
2. Understand the requested functionality and keep scope focused.
3. Implement the feature or fix cleanly.
4. Run relevant automated tests (`testDebugUnitTest`, `lintDebug`, and/or instrumented tests when appropriate).
5. Verify compilation (`assembleDebug`).
6. Check for regressions (never weaken or delete existing test assertions).
7. Review `git diff`.
8. Stage only relevant changes (use selective staging when multiple topics touch one file).
9. Review `git diff --cached` and check for secrets, credentials, device serials, or unrelated modifications.
10. Create a meaningful Conventional Commit immediately after validating each logical feature — do not wait until the end of the session.
11. Report the commit hash and message.
12. Proceed to the next feature.

## 3. Repository Hygiene

Never commit:
- `.gradle/`, `build/`, `app/build/`, `local.properties`
- `*.apk`, `*.aab`
- `*.jks`, `*.keystore`, `keystore.properties`, `signing.properties`, `.env`, credentials, or secrets
- Machine-specific IDE config (`.idea/`, `.vscode/`)
- Personal device identifiers (e.g. ADB serial numbers), logs, or temp files

Always preserve:
- Gradle wrapper files (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties`)
- Source code, Android resources, build files, version catalog
- Unit tests, instrumented tests, Room database schemas (`app/schemas/`)
- Documentation, reusable PowerShell scripts (`scripts/`), and `AGENTS.md`

## 4. Git Safety Rules

- **Never** run `git push` without explicit user permission.
- **Never** force push, delete branches, rewrite existing history, or run destructive Git commands (`reset --hard`, `clean -fd`, etc.).
- **Never** modify global Git configuration or fabricate author identity.
- **Never** create empty, duplicate, or artificial commits.
- **Never** create release tags without explicit user approval.

## 5. Mobile Privacy, Security & Debugging Rules

- Only test and debug `com.lazyscroll.app`.
- Do **not** access other applications or personal files on the user's device.
- Do **not** collect device-wide logs — always use PID-scoped Logcat (`scripts/logcat.ps1`).
- Do **not** take screenshots or screen recordings.
- Do **not** modify Android system settings or automatically enable Accessibility permissions.
- Do **not** uninstall apps or clear app data — always deploy updates with `adb install -r` (`scripts/deploy.ps1`).
- Keep `INTERNET` and `ACCESS_NETWORK_STATE` blocked via `tools:node="remove"` and `canRetrieveWindowContent="false"`.
- Ask before performing any operation outside this scope.
- Never use Gradle's `connectedDebugAndroidTest` directly on a user's device (it uninstalls `com.lazyscroll.app` afterward); use `scripts/test-ui.ps1`.
