# Anland mouse drag motion fix (2026-12-03)

Base: installed consumer revision 36722171707eb53025e4ccc10b2f90e3dc875792.
Backported from local source fix 64e3317; no newer consumer functionality included.
Installed Android consumer reports 5.23-3672217; matching revision 3672217
contains the same affected handleMouseEvent logic.

During user reproduction, evdev continued reporting REL_X/REL_Y while BTN_MOUSE
was held (2119, 1478, and 2317 axis events in three drag intervals). This excludes
loss of hardware reports for those intervals; it does not identify every downstream
failure. The code defect is that drag motion defaults to zero unless the event has
historical absolute samples. Niri consumes relative dx/dy, so those zero reports
cannot move its pointer. Absolute coordinates can also clamp at Android boundaries.

The fix reads current and batched AXIS_RELATIVE_X/Y values, maps them into native
output coordinates, and falls back to inter-event positions for absolute-only
sources. A new drag, device switch, hover exit, or pause avoids reusing stale
coordinates. Ordinary hover and captured/immersive input routing are preserved.

Validation: diff whitespace check and source review only. Regression JUnit tests
are included for unbatched absolute motion, relative motion at clamped edges,
relative-axis priority, invalid coordinates, resets, and device switches.
Per user preference, no compilation or test execution was performed. No APK was
built or installed and no application or desktop session was restarted.

Build/test from consumers/anland_v5/android_consumer using the project's Android
SDK/JDK setup: ./gradlew :app:testDebugUnitTest :app:assembleDebug
Use the original signing identity for an in-place upgrade; do not uninstall the
existing consumer or replace a live window without user authorization. Physical
verification must repeat held-left-button dragging and release/recovery after the
fixed consumer has been installed and loaded. The source change is not a live fix.

## Follow-up: consistent hover and drag sensitivity

The user confirmed the first APK fixes the held-button freeze, but reported
unequal hover/drag speeds. Hover had still forwarded only the current raw relative
sample without output scaling, while drag summed batched samples and scaled them.
Both ordinary event paths now call handleMouseEvent, sharing batch handling,
coordinate fallback, scaling, and button-state synchronization. Physical sensitivity
comparison is pending installation of this follow-up APK.

## 2026-12-03: ordinary-pointer wheel compatibility

Reported: ordinary Android pointer scroll works in the terminal but not VS Code;
user reports captured mode works. VS Code is currently launched with X11.
The JNI scroll sender always set discrete=0, while Niri advertises Wheel and
forwards discrete*120, yielding zero wheel ticks. This is a source-level defect;
no event trace has yet proven that it alone explains the captured-mode contrast.

The sender now retains the smooth distance and accumulates ten distance units
per discrete tick, independently for each axis. Fractional scrolls retain their
remainder; malformed axis/nonfinite input is rejected. This changes only the
consumer APK, without changing Niri or cursor visibility/position routing.
Added host regression cases for directions, multiple/fractional steps, independent
axes and invalid values. Source whitespace checks passed; tests/build/install and
physical ordinary/captured-mode regressions have NOT been performed.
