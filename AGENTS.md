# AGENTS.md — gokfre

## Project overview

gokfre is a keyboard-driven tiling window manager for Linux (X11 / Wayland) and
macOS. The user presses a global hotkey (default Super+K) to open a preview
window, then selects one or two tile keys to arrange the currently focused
window.

## Stack

- **Language:** Kotlin 2.1.10 targeting JVM 22 bytecode.
- **UI:** JetBrains Compose Desktop 1.7.3.
- **Build:** Gradle 9 with Kotlin DSL on the JDK 25 LTS toolchain/runtime.
  Gradle and packaging must run on JDK 25 because Compose bundles the daemon
  JVM; the build rejects older daemons.
- **State:** Compose `mutableStateOf` / `SnapshotStateList`, persisted as JSON
  via kotlinx.serialization.
- **Native interop:** JNA for platform APIs; Rust `kbd-global` crate for Linux
  evdev global hotkeys; Carbon `RegisterEventHotKey` via JNA for macOS global
  hotkeys.
- **D-Bus:** `dbus-java` (core + native unixsocket transport) is used on KDE to
  host the bridge KWin scripts report through.
- **Testing:** Kotest + JUnit 4 + MockK (Compose UI tests via `createComposeRule`),
  plus real-desktop E2E tests under `src/e2e/kotlin`. Detekt 2 alpha is required
  because Detekt 1.23 cannot parse the JDK 25 version string.

## Project layout

```
src/main/kotlin/com/adrinand/gokfre/
  Main.kt                 # App bootstrap and single-instance socket.
  ui/                     # Compose screens, windows, tray, settings UI.
  viewmodel/              # SettingsViewModel + AppLayoutSettings.
  core/screen/            # WindowManager abstraction + OS backends.
  core/hotkey/            # Global hotkey abstraction + providers.
  core/persistence/       # SettingsRepository + serialized entities.
  core/startup/           # Launch-at-login registration for Linux and macOS.
  core/comms/             # Unix-domain socket single-instance handshake.
  core/logging/           # AppLogging initialization.
  utils/                  # Shared filesystem and packaging helpers.
lib/gokfre-hotkey/        # Rust library for Linux evdev hotkeys.
extensions/               # GNOME Shell extension.
```

## Build and test commands

```bash
./gradlew run

./gradlew check

cd lib/gokfre-hotkey && cargo test

./gradlew e2e

./gradlew package
```

`./gradlew check` runs unit tests, detekt, ktlint, and kover; it does not run
E2E. `./gradlew e2e` needs a real desktop (skipped when headless); on Wayland it
needs the GNOME extension or KWin scripting, and `xdotool` activates the target
window. `cargo test` is Linux-only. Install the GNOME extension with
`./gradlew installGnomeExtension`.

## Agentic pre-PR workflow

This repo is configured for opencode:

- `AGENTS.md` and `REVIEW.md` are loaded as instructions.
- `/pre-pr` runs verification (`./gradlew check`, `cargo test`, `./gradlew e2e`),
  invokes the code and security reviewers, commits, reports the pre-push summary,
  then pushes and ensures a draft PR exists.
- `/review` re-runs code and security review only.
- Review agents are read-only (`edit: deny`); the parent agent decides what to fix.

### Definition of done (mandatory)

An implementation task is not finished until the work is reviewed, committed,
pushed, and has a PR. This is unconditional: implementation agents must commit,
push, and ensure a draft PR exists even when the user did not explicitly ask, so
the branch is available for review and local testing. Before reporting
completion, the parent agent must:

1. Run `./gradlew check` (plus `cargo test` / `./gradlew e2e` when the change
   touches those areas).
2. Invoke both review subagents (`reviewer` and `security-reviewer`) with the
   Task tool on the current diff. Address `Important` findings, or report
   explicitly why they are out of scope.
3. Stage only the intended files and commit with a message matching the repo
   style.
4. Before pushing, summarize the changes, state the assumptions made, and list
   what the human still needs to do (see below).
5. Push the current branch (`git push -u origin HEAD`). Never finish with
   unpushed commits.
6. Ensure a PR exists. Always create it as a draft (`gh pr create --draft ...`);
   if a PR already exists, update it instead of opening a new one. Never mark a
   PR ready for review unless the user explicitly asks.
7. Report the PR URL, or the exact blocker that prevented pushing or opening it.

### Pre-push report

Every implementation task ends with a short report containing:

- **Changes:** what was implemented and which files/areas were touched.
- **Assumptions:** environment or backend assumptions, tests that could not run,
  and any behavior deliberately left out of scope.
- **Human follow-ups:** actions only the user can take (e.g. log out/in to reload
  the GNOME extension, install a package, grant device permissions, verify on
  real hardware, or mark the PR ready).

Review subagents are read-only, so the parent agent performs the commit, push,
and PR steps. If pushing or PR creation is impossible (no remote, missing auth),
say so explicitly instead of silently finishing.

Implementation agents must always push. Never leave implementation work only in
the local working tree; pushing is part of the task, not an optional follow-up.

## Conventions

- Package: `com.adrinand.gokfre.*`.
- Use `java.util.logging` via the project logger; never `println` in production.
- UI composables live in `ui.*`; business logic in `viewmodel.*` or `core.*`.
- OS-specific code is isolated behind interfaces (`WindowManager`,
  `GlobalHotkeyProvider`).
- Prefer immutable value objects for persistence; use `SnapshotStateList` only
  for Compose-bound mutable UI state.
- Keep composables focused; extract reusable components to small files.
- Keep comments to 1–2 lines and only for non-obvious *why* (compatibility
  quirks, security, ordering). Do not narrate code. Longer explanations belong
  in this file, not in code comments; move them here when you add or change a
  comment. Apply this to Kotlin, JS, and shell alike.

## Wayland backends

Both backends run outside the app, so `core/screen/` talks to them over the
session bus. Design notes live here instead of in code comments.

- **GNOME (`GnomeWindowManager`)** needs the `gokfre@adrinand` extension.
  GNOME has no scripting D-Bus API: `org.gnome.Shell.Eval` returns
  `(false, '')` for external callers unless `unsafe-mode` is enabled (a
  deliberate security restriction), and `org.gnome.Shell.Introspect` is
  read-only. The extension runs in-process and exposes
  `org.gnome.Shell.Extensions.Gokfre`. GNOME disables extensions while the
  screen is locked.
- **KDE (`KdeWindowManager`)** needs nothing installed. KWin ships
  `org.kde.KWin.Scripting`, so each operation loads a short script, runs it, and
  unloads it. KWin scripts cannot own D-Bus names, so the app hosts
  `org.kde.gokfre.Bridge` (`KdeBridge`) and scripts report results with
  `callDBus` (`Report(token, json)`); `KdeScriptRunner` matches replies by token.
  The script is `src/main/resources/kde/gokfre-kde.js`; `KdeScriptRenderer`
  renders it per operation by substituting `__GOKFRE_*__` placeholders. Every
  script gets a fresh JS context, so the file stays self-contained. KWin owns
  the X11 listening socket and spawns Xwayland lazily on the first X11 client
  connection, so CI probes `/tmp/.X11-unix/X0`–`X9` with `xdpyinfo` instead of
  waiting for an `Xwayland` process; CI starts KWin with `--virtual --xwayland`
  (virtual backend, QPainter compositing), so no GPU or logind session is
  needed.
- **KWin compatibility:** Plasma 5 exposes `activeClient`/`clientList`, Plasma 6
  `activeWindow`/`windowList` (support both). Scripts live at `/<id>` on 5.27
  and `/Scripting/Script<id>` on newer builds. `frameGeometry` is read-write;
  `internalId` exists on 5.27+; maximize uses `setMaximize(bool, bool)`, and
  `maximizeMode` is read-only (3 = full).

### Preview focus and work areas

- **Show-path ownership:** `GokfreWindow` only manages Compose state (fade,
  key selection, focus requester). `WindowManager.showAndFocusPreview` owns monitor
  tracking, placement, the bounds-drift guard, and the same-monitor maximize
  decision. `keepsPreviewMaximizedWhenHidden` defaults to `true`; X11 overrides it
  to `false` because some X11 WMs drop the maximized state across unmap. Platform
  quirks stay in backends: X11 configures the taskbar hint, macOS activates the
  app and requests AWT focus inside `showAndFocusPreview` before the reveal (the AX call
  must run on the AWT thread), and Linux ties `alwaysOnTop` to visibility.
- **macOS async frames:** `NSWindow.setFrame` is dispatched with
  `performOnMainThreadWaiting:NO`, so AWT reports the requested bounds while the
  native window still shows the old frame. `SingleBackendWindowManager` moves the
  preview through `applyPreviewBounds`, which backends override when they must
  confirm the frame; `MacWindowManager` installs `MacPreviewGeometryWatcher`, sets
  the bounds, and waits for the peer's `COMPONENT_MOVED`/`COMPONENT_RESIZED` event
  (250 ms timeout) before the reveal. AWT only emits those events for top-level
  windows from the peer (JDK-5025858), so they mark the applied native frame, not
  the request. The timeout only covers the monitor-switch placement and the
  bounds-drift restore, both of which run before the reveal while the preview is
  still transparent. A timeout reveals anyway and is logged; the monitor is not
  recorded as placed, so the next open re-runs placement, but AWT may already
  report the target and cannot force a second native request.
- **Focus layers:** the preview needs compositor focus, AWT window focus, and
  Compose focus. Make it focusable before mapping (`Window(focusable = true)`,
  `alwaysOnTop = visible`). On show, finish backend placement while the window is
  still transparent, then reveal immediately and run focus in the background; the
  100 ms fade-in masks the ~60 ms handoff, so the preview never waits on focus
  confirmation. macOS is the exception: it activates and focuses inside
  `showAndFocusPreview` before the reveal, so the caller must not focus again. Placement/
  maximize must never gate an already visible window.
- **macOS utility windows:** Gokfre is packaged as an `LSUIElement` agent, so
  macOS does not activate it or raise a newly created window; settings and warning
  windows can open behind the active Space's windows. `MacUtilityWindowActivator`
  (created early in `ApplicationState`) activates the app, calls `toFront`/
  `requestFocus`, and sets
  `NSWindowCollectionBehaviorMoveToActiveSpace | Transient`; the preview has its
  own path in `showAndFocusPreview`. Reaching the native window uses JDK-internal
  AWT reflection, so the macOS `jvmArgs` open `java.desktop/sun.lwawt` and
  `java.desktop/sun.lwawt.macosx`; keep them when changing packaging args.
- **Target capture:** capture the active window once per open on
  `Dispatchers.IO` before the preview is shown, with a short timeout; if it
  fails, still show the preview and keep the previous target. Do not poll the
  active window in the background: it costs IPC and can capture gokfre's own
  preview.
- On GNOME, `FocusPreview` uses `Main.activateWindow` with a roundtrip timestamp
  and returns `preview.has_focus()`; the app retries for ~500 ms in the
  background before falling back to AWT. Shell-side activation is required
  because `arrange()` just activated the target app, so Mutter's focus-stealing
  prevention blocks AWT activation; do not call AWT `toFront()`/`requestFocus()`
  after it.
- **Coordinate spaces:** AWT/XWayland can report native pixels when JVM UI scaling
  is off (common in E2E), while GNOME and KWin compositor APIs use logical
  coordinates. `WindowManager.getWorkArea(window, bounds)` must return the
  backend's own work area; `awtWorkAreaForWindowBounds` is AWT-space only. GNOME,
  KDE, and macOS report or cache the work area during capture; X11 resolves it
  from the captured bounds.
- **Linux preview translucency:** ship a JDK 22+ runtime
  (JDK-8006421/JDK-8304900); the project pins JDK 25 LTS. Older runtimes can
  switch a moved window to an opaque `GraphicsConfiguration` and render the
  preview black. Do not add in-app configuration workarounds: switching
  configurations recreates the native peer and causes visible blinks.
- On GNOME, place the preview shell-side (atomic unmaximize + move + maximize);
  client-side moves of a maximized window race the WM and can leave the preview
  maximized on the previous monitor. Capture the logical work area in the same
  `CaptureActiveWindow` call to avoid an extra blocking `gdbus` call. Older
  extensions without logical work areas use client-side AWT placement instead.
- `WindowManager.showAndFocusPreview` records the preview's monitor only after placement
  succeeds; a failed move must be retried on the next open.
- **Extension reloads:** GNOME Shell 45+ caches `extension.js`; disabling/enabling
  or `ReloadExtension` does not reload it. Log out/in after changing the GNOME
  extension before testing new D-Bus methods. Older extensions may lack
  `RestorePreview`; the XWayland preview then falls back to EWMH unmaximize.

## Things that are easy to break

- **OS window management:** Changes in `core/screen/` can break X11, Wayland,
  or macOS behavior. Always test on the target OS. E2E arrangement tests run
  on X11 and on Wayland GNOME/KDE when the helper backend is enabled (GNOME
  needs the extension installed; KDE uses KWin scripting and needs nothing
  installed). GNOME disables extensions while the screen is locked, which makes
  the arrangement test fail with a clear message.
- **GNOME extension version gate:** GNOME Shell silently marks extensions
  `OUT OF DATE` when `metadata.json` `shell-version` does not list the running
  major version, so the E2E D-Bus check times out. Add new releases there.
- **Compose Desktop window themes:** Window content does not inherit composition
  locals from the application root. Apply `GokfreTheme` inside each window that
  uses Material components; keep the transparent preview on explicit colors.
- **Window GraphicsConfiguration inheritance:** Compose creates every new window
  with the `GraphicsConfiguration` of the last focused window
  (`WindowLocationTracker`), and on Linux that is the transparent preview's
  per-pixel-translucent (ARGB) configuration once the preview has been focused.
  Any window created afterwards inherits it and lets the desktop show through
  on XWayland, or renders nothing at all. `SettingsWindow` and the warning
  windows are therefore composed permanently and toggle `visible` instead of
  entering and leaving the composition, so their windows are created at startup
  with an opaque configuration; new window types must follow the same pattern.
  `warnIfTranslucent` logs a warning if a non-preview window ends up with a
  translucency-capable configuration.
- **E2E does not cover preview focus:** `E2EUtils.sendKeyToWindow` dispatches
  synthetic AWT events directly to the component, bypassing compositor/AWT focus,
  and `waitForPreviewWindow` only checks `isShowing`. When changing focus logic,
  add explicit window-active/focus-owner assertions (ideally with real key
  injection) rather than relying on arrangement tests.
- **Global hotkeys:** Linux evdev needs `/dev/input/event*` and `/dev/uinput`
  access. The Rust native lib must be rebuilt after changes. The grab+forward
  path can deliver one physical event twice (physical + virtual device); rapid
  callbacks are coalesced so one press produces one toggle. macOS registers a
  Carbon hotkey through JNA, so the keystroke is consumed before the front app;
  a conflicting system or global hotkey fails with `eventHotKeyExistsErr`.
- **Single-instance socket:** `AppSocketComms` uses a fixed Unix socket path
  under `/tmp`. Tests use isolated settings paths but share the socket logic.
- **Settings persistence:** `SettingsRepository` auto-saves with a 500ms
  debounce. Closing the app too fast in tests can lose changes.
- **Tray icon:** Linux uses dorkbox/SystemTray with AppIndicator. Can fail
  silently on headless or unsupported desktops. The E2E task sets
  `GOKFRE_DISABLE_TRAY=1` because dorkbox's GTK thread aborts the JVM when GTK
  cannot initialize on a bare compositor session.

## Non-goals

- Do not add a web UI or remote control API.
- Do not support Windows in this repo.
- Do not replace the OS compositor; gokfre is a helper, not a WM server.

## When editing this file

Update this file when you change the stack, build commands, or project
structure. Reviewers should flag changes that make a line here out of date.
