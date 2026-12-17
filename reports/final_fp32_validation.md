# Final FP32 validation report

## Scope and evidence

The frozen FP32 asset hash and tensor contract were verified. The startup configuration logger was added without changing detector, thresholds, temporal behavior, interpolation, or depth calibration. `assembleDebug` completed successfully.

The workspace contains representative SonoStar MP4 files under `D:/D4 TEKNIK KOMPUTER/TA/Data_Citra_USG`, including files longer than 60 seconds. However, no Android device could be connected in this environment (`adb` is not available), so direct `RecordedVideoFrameSource` execution and SM-T295 long-run measurements were not performed.

## Acceptance answers

1. **Visible blinking:** NOT VERIFIED in this run. Existing anti-blink behavior remains frozen; no new blink claim is made.
2. **Ghost detections:** NOT VERIFIED. No event log was captured; the 344 ms coast and 750 ms stale-drop constants remain unchanged.
3. **Displayed bbox smoothness:** NOT MEASURED on device. The existing 75 ms visual interpolation remains unchanged.
4. **Segmentation synchronization:** code path remains unchanged; runtime audit is NOT RUN.
5. **Depth validity:** code path remains unchanged; runtime LOST-state audit is NOT RUN.
6. **Sustained FP32 FPS:** NOT RUN; no physical device telemetry was available.
7. **Performance degradation:** NOT RUN; no 10-minute session was available.
8. **Memory/resource issues:** NOT RUN; no Android process or thermal telemetry was available.
9. **FP16/dynamic-range benefit:** no new comparison was run. Earlier INT8 work produced non-production alternatives, but no replacement decision is made here.
10. **Final Android baseline:** configuration is suitable as the frozen software baseline, but the requested production acceptance is **pending physical long-run evidence**, not declared passed.

## Remaining limitations

| Category | Description | Severity | Reproducibility | Blocks final demonstration? |
|---|---|---|---|---|
| PERFORMANCE | SM-T295 10-minute replay and thermal/RAM telemetry unavailable | Medium | Unknown until device run | Yes for long-run acceptance |
| TEMPORAL | Blink/ghost classifications lack captured event stream and manual review | Medium | Unknown until replay | Yes for blink claim |
| SEGMENTATION | Runtime bbox/mask mismatch audit not captured | Medium | Unknown until replay | Yes for synchronization claim |
| DEPTH | Runtime LOST transition to `Depth: --` not captured | Medium | Unknown until replay | Yes for depth acceptance |
| FRAME SOURCE | ADB/device execution unavailable in this environment | High (environmental) | Reproducible here | Yes |

No claim of zero failures is made. The correct next step is to install the built APK on SM-T295, run the longest direct MP4 replay, export the event/telemetry logs, and then fill the `NOT_RUN` rows in the accompanying CSV files.
