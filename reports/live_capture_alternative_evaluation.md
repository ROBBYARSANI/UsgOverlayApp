# Live capture alternative evaluation

## SonoStar raw/SDK/stream

No documented SonoStar SDK, raw-frame callback, RTSP, USB/UVC, or local stream interface was found in the project workspace. No proprietary protocol reverse engineering was performed.

## Accessibility screenshot

Not implemented. It would require explicit user authorization and a separate latency/FPS/self-overlay proof-of-concept; it must not be silently enabled.

## Split-screen

Not physically validated in this run. If tested later, the existing 1280×800 depth calibration must not be reused without geometry validation.

The clean `RecordedVideoFrameSource` path remains the safe validation source.
