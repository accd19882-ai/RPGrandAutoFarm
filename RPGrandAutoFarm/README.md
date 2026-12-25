# RP Grand Auto Farm — Android prototype 0.1

This is an Android Studio source project, not an installable APK. It targets Android 11+ and uses an AccessibilityService for screenshots and touch gestures.

## Important limitations
- The current detector looks for yellow pixels and estimates their centroid. Yellow HUD elements, lighting, effects, or other objects can cause false detections.
- The current TEST MODE steering is deliberately limited to a horizontal joystick nudge. It does **not** understand 3D camera yaw, obstacle avoidance, target distance, arrival, or the game's action state. It is not a finished auto-farm and should not be left running unattended.
- Do not use it if it violates RP Grand's rules or risks your account.
- Android may block screenshots or gestures in some games. The user must explicitly enable the accessibility service in Android Settings.

## Build
1. Open this folder in Android Studio (recent version with Android Gradle Plugin 8.7.3 support).
2. Let Gradle sync, then Build > Build APK(s).
3. Install the debug APK on your Android phone.
4. Open the app and enable **RP Grand Auto Farm control** in Accessibility settings.
5. Return to the app and toggle TEST MODE only for a brief, supervised test.

## Next calibration needed
A reliable version needs a clean gameplay capture with the target marker visible at several positions, plus joystick center/range calibration and a way to recognize the in-game action progress indicator. The present code is only a starting prototype.
