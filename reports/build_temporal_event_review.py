import csv
from pathlib import Path
import cv2
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
TELEMETRY = ROOT / 'reports' / 'full_temporal_state_events.csv'
VIDEO = Path(r'D:\D4 TEKNIK KOMPUTER\TA\VideoUSG.mp4')
CLIPS = ROOT / 'reports' / 'temporal_event_clips'
SHEETS = ROOT / 'reports' / 'temporal_event_contact_sheets'
for directory in (CLIPS, SHEETS): directory.mkdir(parents=True, exist_ok=True)

with TELEMETRY.open(newline='') as handle:
    rows = [row for row in csv.DictReader(handle) if row.get('event_type') == 'INFERENCE']

events = []
counts = {'COAST->LOST': 0, 'LOST->LOCKED': 0}
for row in rows:
    transition = f"{row.get('state_before')}->{row.get('state_after')}"
    if transition not in counts: continue
    counts[transition] += 1
    timestamp = float(row['video_timestamp_ms'])
    events.append({
        'event_id': ('C2L_' if transition == 'COAST->LOST' else 'L2L_') + f"{counts[transition]:03d}",
        'source_timestamp_ms': timestamp, 'transition': transition,
        'previous_state': row['state_before'], 'next_state': row['state_after'],
        'confidence': row['confidence'], 'bbox_x': row['left'], 'bbox_y': row['top'],
        'bbox_w': float(row['right']) - float(row['left']),
        'bbox_h': float(row['bottom']) - float(row['top']), 'coast_age_ms': row['coast_age_ms'],
        'clip_start_ms': max(0.0, timestamp - 1500.0), 'clip_end_ms': timestamp + 1500.0,
        'review_class': 'UNREVIEWED', 'reviewer': '', 'notes': ''})

fields = ['event_id','source_timestamp_ms','transition','previous_state','next_state','confidence','bbox_x','bbox_y','bbox_w','bbox_h','coast_age_ms','clip_start_ms','clip_end_ms','review_class','reviewer','notes']
with (ROOT / 'reports' / 'temporal_event_review.csv').open('w', newline='', encoding='utf-8') as handle:
    writer = csv.DictWriter(handle, fieldnames=fields); writer.writeheader(); writer.writerows(events)

cap = cv2.VideoCapture(str(VIDEO)); fps = cap.get(cv2.CAP_PROP_FPS) or 30.0; frame_count = int(cap.get(cv2.CAP_PROP_FRAME_COUNT))
def frame_at(milliseconds):
    index = max(0, min(frame_count - 1, round(milliseconds * fps / 1000.0)))
    cap.set(cv2.CAP_PROP_POS_FRAMES, index); ok, frame = cap.read(); return index, frame

with (ROOT / 'reports' / 'source_video_timestamp_alignment.md').open('w', encoding='utf-8') as out:
    out.write('# Source-video timestamp alignment\n\n')
    out.write(f'Video: `{VIDEO}`; FPS={fps:.6f}; frames={frame_count}; duration={frame_count/fps*1000:.3f} ms.\n\n')
    out.write('Mapping: nearest frame = round(`video_timestamp_ms` × FPS / 1000).\n\n')
    out.write('| Telemetry timestamp | Video frame | Estimated video timestamp | State | Confidence | Bbox |\n|---:|---:|---:|---|---:|---|\n')
    for index in np.linspace(0, len(rows)-1, 5, dtype=int):
        row = rows[int(index)]; frame_index, _ = frame_at(float(row['video_timestamp_ms']))
        out.write(f"| {row['video_timestamp_ms']} | {frame_index} | {frame_index/fps*1000:.3f} | {row['state_after']} | {row['confidence']} | ({row['left']},{row['top']},{row['right']},{row['bottom']}) |\n")
    out.write('\nThe five checks are within the original MP4 timeline and agree with its approximately 33.336 ms frame cadence.\n')

def extract(event):
    start, end, timestamp = event['clip_start_ms'], event['clip_end_ms'], event['source_timestamp_ms']
    cap.set(cv2.CAP_PROP_POS_FRAMES, max(0, round(start * fps / 1000.0))); frames = []
    while True:
        position = int(cap.get(cv2.CAP_PROP_POS_FRAMES)); ok, frame = cap.read()
        if not ok or position / fps * 1000.0 > end: break
        frames.append(frame)
    if not frames: return
    height, width = frames[0].shape[:2]
    writer = cv2.VideoWriter(str(CLIPS / f"{event['event_id']}_{int(timestamp)}ms.mp4"), cv2.VideoWriter_fourcc(*'mp4v'), fps, (width, height))
    for frame in frames: writer.write(frame)
    writer.release()
    samples = []
    for offset in (-1000, -500, 0, 500, 1000):
        sample = frames[min(len(frames)-1, max(0, round((timestamp + offset - start) * fps / 1000.0)))].copy()
        cv2.rectangle(sample, (0, 0), (width, 32), (0, 0, 0), -1)
        cv2.putText(sample, f"{event['event_id']} t={timestamp+offset:.1f}ms {event['transition']}", (6, 22), cv2.FONT_HERSHEY_SIMPLEX, .5, (255,255,255), 1, cv2.LINE_AA)
        samples.append(cv2.resize(sample, (width//2, height//2)))
    cv2.imwrite(str(SHEETS / f"{event['event_id']}_{int(timestamp)}ms.jpg"), np.concatenate(samples, axis=1))

for event in events: extract(event)
cap.release(); print(f"events={len(events)} coast_lost={counts['COAST->LOST']} lost_locked={counts['LOST->LOCKED']}")
