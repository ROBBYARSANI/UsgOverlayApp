# Background capture validation v6

The exact production-ID minimal probe failed on the SM-T295, while the same minimal probe under an alternate applicationId passed. The production APK was restored after the diagnostic install.

- Package identity/state control: FAIL.
- Full production: FAIL.
- Manifest/provider bisection: not started; identity gate failed first.
- Minimum fix: none.
- ML/temporal/depth: unchanged.
- RecordedVideoFrameSource: existing 20/20 smoke and SESSION_END evidence remains PASS.
- Live self-capture: not audited because lifetime remains unresolved.

Final verdict: `FAIL — PACKAGE IDENTITY / OS PACKAGE STATE CAUSAL`
