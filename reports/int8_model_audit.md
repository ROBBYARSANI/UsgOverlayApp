# INT8 candidate audit

## Provenance and calibration

- Source checkpoint: `D:/D4 TEKNIK KOMPUTER/TA/UsgDetection/models/YoloV8_320_best.pt` (Ultralytics segmentation checkpoint; 6,743,348 bytes).
- Calibration source: `D:/D4 TEKNIK KOMPUTER/TA/UsgDetection/dataset`, 393 PNG files.
- The dataset scan found **0 labelled images and 393 backgrounds**. Therefore it is usable only as a provisional calibration source; it is not valid for accuracy/mAP claims.
- No replay, validation, or test frames were used for calibration.
- Reproduction script: [`export_int8_candidate.py`](export_int8_candidate.py); dataset declaration: [`int8_calibration_data.yaml`](int8_calibration_data.yaml).

## Conversion result

Two conversion paths were attempted without touching the Android FP32 asset.

1. Ultralytics/ONNX-TF full integer conversion failed at TFLite preparation with `CONCATENATION` scale mismatch: `t->params.scale != output->params.scale` (node 266).
2. The TensorFlow-converter retry completed only float32, float16, and dynamic-range outputs. The requested full-integer output was not produced; the command also rejected the incomplete `-oiqt` custom-input specification.

The generated dynamic-range file (`YoloV8_320_best_dynamic_range_quant.tflite`, 3,467,280 bytes) is **not** an INT8 production candidate because its runtime input/output contract remains float32 and it has not passed the required RAW or device gates.

## Gate decision

No file named `app/src/main/assets/YoloV8_320_int8_candidate.tflite` was installed. Full-integer tensor audit, RAW A/B, accuracy, negative-frame, device, thermal, and temporal gates are `NOT_RUN` because there is no valid full-integer candidate.
