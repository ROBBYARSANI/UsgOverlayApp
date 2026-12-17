# Passing probe versus production capture diff

| component | independent probe | production | causal status |
|---|---|---|---|
| applicationId/UID | `com.example.projectionprobe` / separate UID | `com.example.usgandroidapp` / UID 10006 | same-package failure boundary observed |
| SDK/manifest service type | 34/34, mediaProjection | 34/34, mediaProjection | not causal by itself |
| runtime foreground type | explicit mediaProjection | explicit mediaProjection | not causal |
| ImageReader | RGBA_8888, maxImages 2, acquireLatest, close finally | same frame-source pattern | not isolated as first cause |
| VirtualDisplay | AUTO_MIRROR, display metrics | AUTO_MIRROR, service display metrics | not isolated as first cause |
| Handler | main looper | dedicated capture HandlerThread | candidate difference, not proven |
| overlay | none | production WindowManager overlay in full mode; skipped in capture-only | capture-only still fails, so overlay is not required |
| YOLO/temporal/depth | none | skipped in capture-only | not required for observed failure |
| package state | fresh probe package | existing production package | package/service implementation/state boundary remains |

The decisive experiment is same-package `MP_MODE_CAPTURE_ONLY`: it uses production consent/service/frame source and no overlay/inference, yet fails after HOME.
