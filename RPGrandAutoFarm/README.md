# RP Grand Auto Farm — Android test overlay 0.2

This is an experimental Android AccessibilityService prototype for the mobile game RP Grand (package: com.Grand.Napal).

## Included in 0.2
- RP Grand-branded launcher dashboard.
- Accessibility settings shortcut and test-mode toggle.
- Floating in-game panel with test status, yellow-marker detection status, Start/Stop, and Hide Panel.
- Experimental yellow-pixel centroid detector and a short horizontal joystick gesture.

## Important limitations
- This is NOT a finished auto-farmer.
- It does not yet determine 3D distance, camera yaw/depth, obstacle avoidance, whether the character has arrived, or whether the in-game action has completed.
- It does not yet implement the full repeat cycle of move → confirm arrival → wait ~5 seconds → wait for next target.
- Yellow HUD elements or environmental effects may cause false detections. The current joystick gesture is only a basic horizontal nudge.
- Keep the test supervised and stop immediately if movement is incorrect. Do not use it if it violates RP Grand's rules or risks your account.
- Accessibility access is powerful; enable it only for this app if you trust the build.

## Install
1. Download the debug APK from the GitHub Actions artifact.
2. Extract the ZIP and tap app-debug.apk.
3. If Android blocks it, open the system prompt or Settings search for "Install unknown apps" and allow the app used to open the APK.
4. Open RP Grand Auto Farm, enable its Accessibility service, then launch RP Grand.
5. Start with a brief supervised test.

## What is still needed for a reliable farm loop
A gameplay capture showing the yellow target at multiple screen positions, the exact visual indicator for the 5-second action, and calibration of joystick center/range are needed before implementing safe arrival and repeat-state detection.