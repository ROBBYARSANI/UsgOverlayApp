"""Reproducible, non-production INT8 export for the verified YOLOv8 checkpoint.

Run in Linux/Colab after installing the pinned dependencies documented in
int8_model_audit.md. The calibration source must remain training images only.
"""
from pathlib import Path
from ultralytics import YOLO

CHECKPOINT = Path("YoloV8_320_best.pt")
DATA = Path("int8_calibration_data.yaml")

model = YOLO(str(CHECKPOINT))
model.export(
    format="tflite",
    imgsz=320,
    int8=True,
    data=str(DATA),
    fraction=1.0,
    nms=False,
)
