# Physical SM-T295 background failure root cause

## Test identity

- Device: Samsung SM-T295, Android 11
- Package: `com.example.usgandroidapp`
- Scenario completed: A (HOME only)
- PID: 21691
- Scenarios B–D were intentionally not started because the HOME acceptance gate failed.

## Evidence

Baseline was valid: `VeinDetectionService` received `onStartCommand`, called `startForeground`, created MediaProjection, VirtualDisplay and ImageReader, started inference, and attached the overlay. The baseline inference counter reached 147.

| checkpoint | PID | MediaProjection | service |
|---|---:|---|---|
| T0 foreground | 21691 | active package entry | started, `startRequested=true`, foreground |
| T1 immediately after HOME | 21691 | `null` | same started service/process |
| T2 HOME +10 s | 21691 | `null` | same started service/process |

Failure sequence from `reports/background_projection_failure_logcat.txt`:

1. `15:16:26.761` — `ACTIVITY_ON_PAUSE`; service RUNNING, projection active, inferenceCount 147; app logged `capture_left_untouched=true`.
2. `15:16:27.636` — Android `VirtualDisplayAdapter`: “Virtual display device released because media projection stopped”.
3. `15:16:27.664` — `MEDIA_PROJECTION_ON_STOP` callback.
4. `15:16:27.703` — service records the callback and begins downstream cleanup.
5. `15:16:27.719–27.722` — resources and inference worker are released/stopped.

The process PID remains 21691. No `SERVICE_ON_DESTROY` or process-death event precedes the callback. The callback precedes application cleanup; cleanup is not the initiating event. No second SonoStar MediaProjection session was present in this HOME-only trace, so `COMPETING_MEDIAPROJECTION_SESSION` is not established.

## Decision

**Primary root cause:** `MEDIAPROJECTION_REVOKED_BY_SYSTEM` — on this SM-T295/Android 11 run, pressing HOME caused the system/OEM MediaProjection session to stop while the hosting process and started service remained alive. Service cleanup is a downstream effect.

No production workaround or ML/temporal change was applied. Reusing the stopped MediaProjection instance would be invalid.

## Verdict

`FAIL — ROOT CAUSE: MEDIAPROJECTION_REVOKED_BY_SYSTEM`
