# Clean-ID explicit Stop test

The clean app UI Stop action was invoked during an active session. After cleanup, `dumpsys media_projection` returned `null`, and the Activity returned to `Status: Siap dimulai.` with the Start button enabled. No crash was observed.

The complete ordered cleanup trace (worker, VirtualDisplay, ImageReader, overlay, notification, service) was not captured in this run, so formal explicit-stop certification is `NOT_RUN` rather than PASS.
