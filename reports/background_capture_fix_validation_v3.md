# Background capture physical validation v3

The exact Samsung SM-T295 Android 11 HOME test fails. The process survives and the service is started, but Android/OEM stops the MediaProjection session. No code fix was applied because the first failure is outside the Activity binding/lifecycle path.

## Acceptance answers

1. PID survives HOME: **YES**, 21691 at T0, T1, and T2.
2. Inference continues after HOME: **NO**; counter stops at 148.
3. PID survives normal SonoStar switch: **NOT TESTED**; HOME gate failed first.
4. Service remains RUNNING: **service record remains started (`startRequested=true`), but capture state becomes PROJECTION_STOPPED**.
5. MediaProjection remains active: **NO**, dumpsys is `null` after HOME.
6. `MEDIA_PROJECTION_ON_STOP` fires: **YES**, 15:16:27.664.
7. Immediately preceded by: framework VirtualDisplay release because MediaProjection stopped; HOME/Launcher transition preceded it.
8. SonoStar starts another MediaProjection session: **NOT PROVEN**; SonoStar was not opened.
9. VirtualDisplay survives: **NO**, released at 15:16:27.636.
10. InferenceCount keeps increasing: **NO**; 147 before HOME, 148 at callback, then unchanged.
11. Overlay remains attached: **NOT RELIABLY MEASURED after projection stop**.
12. First actual failure: system/OEM MediaProjection stop and VirtualDisplay release.
13. Evidence-backed root cause: `MEDIAPROJECTION_REVOKED_BY_SYSTEM`.
14. Minimal fix applied: **NONE**.
15. Same physical scenario passes afterward: **NO**.
16. Live YOLO input clean/self-overlay: **NOT RUN**; SonoStar phase was blocked.

## Final verdict

`FAIL — ROOT CAUSE: MEDIAPROJECTION_REVOKED_BY_SYSTEM`
