# 04 Technical Fact Verification

## Read-only implementation checks

| Item | Verified evidence | Status |
|---|---|---|
| Active asset | `YoloV8_320.tflite`, FP32 | Verified |
| Tensor contract | Input `[1,3,320,320]` NCHW; outputs `[1,37,2100]` and `[1,32,80,80]` | Verified |
| Thresholds | confidence 0.35, NMS IoU 0.45, mask 0.45, min bbox 12 px | Verified |
| ROI | width 0.60, height 0.45, top 0.07 | Verified |
| Temporal production path | MINIMAL_ANTIBLINK with SEARCH/LOCKED/COAST/LOST and 344 ms coast | Verified |
| Overlay interpolation | 75 ms presentation interpolation; not inference FPS | Verified |
| Depth profile | SM_T295_D20, 1280 x 800, 56/416/56 px, 20 mm | Verified |
| Needle detection/tracking | No active production detector/tracker | Not implemented |
| RML-BF/CLAHE | Not on production pipeline | Not implemented |
| INT8 | No verified full-integer asset deployed | Rejected/pending |

## Experiment-evidence checks

The final direct replay ran 641.977 s with 1,525 fresh inferences; inference median was 340.372 ms and fresh inference FPS was 2.375. The temporal production run lasted 631.788 s with 1,700 persisted rows; observed bbox/mask mismatches and numeric-depth-after-LOST counts were both zero. These are replay/on-device observations, not clinical proof.

Physical depth validation remains pending: the workspace contains no independently measured phantom/caliper reference rows. The final document therefore states this limitation explicitly.
