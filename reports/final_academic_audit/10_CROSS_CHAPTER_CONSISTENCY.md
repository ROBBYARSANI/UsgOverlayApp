# 10 Cross-Chapter Consistency

| Problem/goal | Theory | Design/implementation | Experiment/status | Consistency |
|---|---|---|---|---|
| Visualize lumen vena in difficult access | US, speckle, segmentation | FP32 instance segmentation and mask geometry | On-device replay | Consistent, partial research completion |
| Stabilize overlay | Temporal consistency/tracker limits | Minimal anti-blink FSM; interpolation is presentation-only | Long replay state telemetry | Consistent; manual target-validity review remains limited |
| Estimate depth | Geometric mask/calibration theory | SM_T295_D20 profile conversion | No independent physical reference | Consistent only when described as an estimate/profile conversion |
| Detect/track needle and calculate angle | Needle literature | Stage-lanjut design only | No active detector, tracking, or physical evaluation | Clearly incomplete; not presented as achieved |
| Improve clinical venipuncture | Clinical literature | Nonrobotic visual-assistance prototype | No clinical trial | Not an achieved outcome |

The revised wording now distinguishes implemented components, replay-tested components, pending physical validation, and future-stage needle work.
