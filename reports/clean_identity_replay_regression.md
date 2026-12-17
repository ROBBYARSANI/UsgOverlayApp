# Clean-ID replay regression

Existing `RecordedVideoFrameSource` smoke evidence remains valid:

- 20/20 inference completed
- 20/20 temporal updates
- `SESSION_START` present
- `SESSION_END` present
- CSV parse passed

The applicationId flavor change did not modify replay source logic or frozen temporal parameters. A new full replay run was not required to establish a source/code-path change because the replay implementation is shared and unchanged.
