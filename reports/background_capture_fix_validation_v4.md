# Background capture validation v4

- Independent probe: PASS after HOME and direct SonoStar for >=120 s.
- Production `MP_MODE_CAPTURE_ONLY`: FAIL; MediaProjection callback at `16:52:56.324`, approximately 13.6 s after projection creation.
- Fresh-state `MP_MODE_CAPTURE_ONLY` repeat: FAIL after `pm clear` and new consent; callback at `16:54:23.117`.
- Full production: previously FAIL.
- First failing component boundary: same production package capture-only mode.
- Overlay cause: not supported; overlay was skipped and failure remained.
- YOLO/temporal/depth cause: not supported; all were skipped and failure remained.
- Destructive app call before callback: **NO** in the captured sequence; callback/framework stop precedes service cleanup.
- Replay: existing `RecordedVideoFrameSource` smoke report remains PASS (20/20 inference, 20/20 temporal updates, SESSION_END).

Final verdict: `FAIL — SAME-PACKAGE CAPTURE-ONLY FAILURE`
