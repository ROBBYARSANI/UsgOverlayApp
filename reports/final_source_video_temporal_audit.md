# Final source-video temporal audit

## Timestamp alignment

Telemetry was aligned to the original `D:\D4 TEKNIK KOMPUTER\TA\VideoUSG.mp4` using `video_timestamp_ms` and the measured MP4 rate (29.997156 FPS). Five widely separated points were checked; the nearest-frame error was below one frame and all points were within the source duration. Details are in [`source_video_timestamp_alignment.md`](source_video_timestamp_alignment.md).

## Event manifest and evidence

The manifest contains all 113 required transitions, each initially marked `UNREVIEWED`. For every event, a 3-second clip (1.5 s before/after) and a five-frame contact sheet were extracted from the original MP4—never from an application screen recording.

| Transition | Count | TRUE class | FALSE/BLINK class | Ambiguous/unreviewed |
|---|---:|---:|---:|---:|
| COAST→LOST | 57 | 0 verified | 0 verified | 57 |
| LOST→LOCKED | 56 | 0 verified | 0 verified | 56 |

No automatic visual classification was made from confidence or detector output. Consequently:

- verified false-blink count/rate: **NOT MEASURABLE**;
- maximum verified blink duration: **NOT MEASURABLE**;
- maximum measurable ghost duration: **NOT MEASURABLE**;
- no false-blink or ghost value is reported as zero.

The telemetry-only synchronization checks remain: bbox/mask mismatch 0 and numeric depth after LOST 0.

## Coast decision

The evidence is majority ambiguous, so retain the frozen **344 ms** coast. Do not start a coast comparison experiment until a qualified reviewer classifies the extracted raw-USG clips.

## Final recommendation

**EXPERT VISUAL REVIEW REQUIRED**

No production-code modification is necessary or authorized by this audit. The configuration remains frozen at FP32, AntiBlink coast 344 ms, and display interpolation 75 ms.
