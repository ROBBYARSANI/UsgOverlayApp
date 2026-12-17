"""Create a blinded, reproducible expert-review package."""
import csv
import random
import shutil
from pathlib import Path
import cv2
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
REPORTS = ROOT / 'reports'
SOURCE_CLIPS = REPORTS / 'temporal_event_clips'
SOURCE_SHEETS = REPORTS / 'temporal_event_contact_sheets'
PACKAGE = REPORTS / 'blinded_expert_review'
CLIPS = PACKAGE / 'clips'
SHEETS = PACKAGE / 'contact_sheets'
CLIPS.mkdir(parents=True, exist_ok=True)
SHEETS.mkdir(parents=True, exist_ok=True)

with (REPORTS / 'temporal_event_review.csv').open(newline='', encoding='utf-8') as handle:
    events = list(csv.DictReader(handle))
seed = 20261130
rng = random.Random(seed)
rng.shuffle(events)
items = []

for number, event in enumerate(events, 1):
    original_id = event['event_id']
    anon = f'REVIEW_{number:03d}'
    source_clip = next(SOURCE_CLIPS.glob(original_id + '_*.mp4'))
    source_sheet = next(SOURCE_SHEETS.glob(original_id + '_*.jpg'))
    shutil.copyfile(source_clip, CLIPS / f'{anon}.mp4')

    cap = cv2.VideoCapture(str(source_clip)); frames = []
    while True:
        ok, frame = cap.read()
        if not ok: break
        frames.append(frame)
    cap.release()
    if frames:
        height, width = frames[0].shape[:2]
        samples = []
        for sample_number, fraction in enumerate((.166, .333, .5, .667, .833), 1):
            image = frames[min(len(frames)-1, max(0, round((len(frames)-1)*fraction)))].copy()
            cv2.rectangle(image, (0, 0), (width, 34), (0, 0, 0), -1)
            cv2.putText(image, f'{anon} | sample {sample_number}/5 | center sample = event time',
                        (6, 23), cv2.FONT_HERSHEY_SIMPLEX, .48, (255, 255, 255), 1, cv2.LINE_AA)
            samples.append(cv2.resize(image, (width // 2, height // 2)))
        cv2.imwrite(str(SHEETS / f'{anon}.jpg'), np.concatenate(samples, axis=1))
    items.append((anon, event, number))

with (REPORTS / 'expert_temporal_review_form.csv').open('w', newline='', encoding='utf-8') as handle:
    fields = ['event_id','reviewer_id','target_visible_before','target_visible_at_event','target_visible_after','same_target_continuous','visual_quality','review_confidence','reviewer_notes']
    writer = csv.DictWriter(handle, fieldnames=fields); writer.writeheader()
    for anon, _, _ in items:
        writer.writerow({field: anon if field == 'event_id' else '' for field in fields})

with (REPORTS / 'expert_review_event_mapping.csv').open('w', newline='', encoding='utf-8') as handle:
    fields = ['event_id','original_timestamp','telemetry_transition','original_event_index']
    writer = csv.DictWriter(handle, fieldnames=fields); writer.writeheader()
    for anon, event, original_index in items:
        writer.writerow({'event_id': anon, 'original_timestamp': event['source_timestamp_ms'],
                         'telemetry_transition': event['transition'], 'original_event_index': original_index})
print(f'created={len(items)} seed={seed}')
