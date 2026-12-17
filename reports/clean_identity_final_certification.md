# Clean application ID final certification

## Build verification

- applicationId: `com.example.usgandroidapp.v2`
- clean APK SHA-256: `C57D29E00BE249ADB033D98A04BD43048AB9DF07CAC90E98B73B8D458D3A947C`
- Git commit: `7c8c1e0843260a589e857e5429702a47e4238086`
- model SHA-256: `778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE`
- versionCode/versionName: `1` / `1.0`
- signing certificate SHA-256: `498cfbfe5c1570dbdc734a0f47b21563f4f8e469ff88c9691aa27c5c469bec95`

## Evidence

Clean-ID capture-only passed the recorded quick HOME sessions. Full production passed quick HOME repetitions and one direct SonoStar session lasting approximately 125 seconds, with stable PID and active MediaProjection. No `MEDIA_PROJECTION_ON_STOP` occurred in those clean-ID sessions.

## Formal gate status

The required 3/3 HOME and 3/3 SonoStar sessions at **120 seconds each** were not completed. The mandatory live pre-inference self-capture audit, duplicate-session test, and explicit-stop certification were also not fully completed. Existing replay smoke remains PASS.

Therefore the strict migration PASS cannot be issued yet. No production ML, temporal, segmentation, depth, calibration, or replay behavior was modified.

Additional gates remain `NOT RUN`: duplicate-session navigation, explicit Stop resource verification, restart-after-stop, and the mandatory pre-inference self-capture frame audit. These are not counted as runtime failures.

The quick duplicate navigation showed one service/projection and the Stop action left `dumpsys media_projection` null, but both remain partial because the required long-duration and ordered telemetry evidence were not captured.

## Final verdict

`FAIL — CLEAN ID ACCEPTANCE GATE FAILED`
