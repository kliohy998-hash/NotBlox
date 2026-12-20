# NotBlox — Android WebView shell (honest scope)

This folder adds a small native Android shell whose visible name is
**NotBlox**. It opens the official playable site
(https://www.notblox.online/play/test, with the other official modes such
as `/play/obby` linked inside the site) in a full-screen landscape WebView.

Why a WebView and not an embedded copy of `front/`:
the production game server (`back/`) only accepts WebSocket upgrades whose
`Origin` is `https://www.notblox.online`. A self-hosted copy of the
front-end under another origin would be rejected by that server, so the
honest shell loads the official origin. This APK therefore needs internet
and the authors' server; it is not offline and contains no game server.

Touch: the upstream front-end already renders mobile controls below the
`lg` breakpoint (`front/components/GameHud.tsx`): a left joystick wired to
`InputManager.handleJoystickMove/Stop` and a round Jump button
(`inputState.s` on touchstart, cleared on touchend — holding it keeps the
jump input on, so it jumps again on landing). The camera
(`front/game/ecs/system/OrbitCameraFollowSystem.ts`, camera-controls)
treats two/three fingers as dolly (pinch zoom). This shell disables
browser pinch-zoom so gestures reach the canvas, forces
`touch-action:none` on the canvas, and enlarges the Jump button slightly.
Keyboard/mouse are left untouched.

Build: `.github/workflows/build-notblox-apk.yml` builds a debug-signed
arm64-v8a APK (`app-arm64-v8a-debug.apk`) on GitHub Actions. Debug signature
is per-build and only for sideload testing.

Upstream licence: see `../LICENCE.md` (MIT plus the author's extra
restriction against blockchain/cryptocurrency use). This shell code is
offered under the same terms as the upstream project for consistency.
