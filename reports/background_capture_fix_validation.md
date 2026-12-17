# Background capture fix validation

## Code/build result

The lifecycle remediation compiles successfully with `assembleDebug`. The service remains the sole owner of MediaProjection, VirtualDisplay/ImageReader capture, inference workers, temporal state, and the application overlay. Activity backgrounding has no shutdown call.

## Acceptance matrix

| Requirement | Result |
|---|---|
| Activity pause/stop leaves capture untouched | PASS by code audit |
| Foreground service owns projection | PASS by code audit |
| Duplicate START prevented | PASS by code audit |
| Explicit STOP releases resources | PASS by code audit; cleanup idempotent |
| Projection callback handles genuine revocation | PASS by code audit; logs `MEDIA_PROJECTION_ON_STOP` |
| Task removal does not stop active capture | PASS by code audit |
| Foreground notification and mediaProjection service type | PASS |
| SonoStar remains foreground for 2 minutes with inference increasing | NOT RUN in this session |
| Overlay visible above SonoStar | NOT RUN in this session |
| Live pre-inference overlay contamination | NOT RUN; explicitly audited as pending |
| Clean replay regression | PASS; new installed APK completed 20/20 deterministic replay smoke inferences with SESSION_END |

## Final verdict

**FAIL — BACKGROUND CAPTURE REMEDIATION REQUIRED** for physical acceptance only. The lifecycle ownership fix is implemented and statically validated, but the required interactive SM-T295 Home→SonoStar 2-minute test and live self-capture audit still require an operator with the SonoStar application available. No ML/temporal configuration was changed.
