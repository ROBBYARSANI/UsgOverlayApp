# INT8 production decision

## Decision: retain FP32

The production asset remains [`YoloV8_320.tflite`](../app/src/main/assets/YoloV8_320.tflite). No INT8 candidate is deployed.

### Reasons

- Full-integer conversion failed on a TFLite `CONCATENATION` scale-consistency check.
- The fallback generated only float32/float16/dynamic-range artifacts, not the required full-integer model.
- Calibration images had no labels, so they cannot support an accuracy claim.
- RAW replay, negative-frame, direct SM-T295 latency/FPS, thermal, and temporal A/B gates therefore remain unverified.

This is a controlled rejection, not evidence that INT8 is inaccurate. A future attempt must use a verified labelled training calibration split, resolve the concat scale issue (or retrain/export with a quantization-compatible graph), then rerun every gate on identical clean replay input before deployment.
