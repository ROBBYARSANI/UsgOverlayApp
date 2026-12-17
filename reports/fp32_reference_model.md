# FP32 reference model

Status: **frozen reference** (30 November 2026).

| Item | Value |
|---|---|
| Android asset | `app/src/main/assets/YoloV8_320.tflite` |
| SHA-256 | `778FB62434E1B3DD2CA192AB012E914A0F61B84B9616FA99C9694E1321646EBE` |
| Size | 13,215,292 bytes |
| Input | `[1, 3, 320, 320]`, `float32`, quantization `(0.0, 0)` |
| Output 0 | `[1, 37, 2100]`, `float32`, quantization `(0.0, 0)` |
| Output 1 | `[1, 32, 80, 80]`, `float32`, quantization `(0.0, 0)` |

This file is the production baseline. It was not overwritten during the INT8 experiment.
