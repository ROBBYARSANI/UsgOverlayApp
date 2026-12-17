# Clean-ID duplicate session test

A quick navigation cycle was performed: clean app → SonoStar → clean app → SonoStar → clean app. `dumpsys activity services com.example.usgandroidapp.v2` showed one `VeinDetectionService` record with `startForegroundCount=1`, and `dumpsys media_projection` showed one package projection entry. No duplicate service/projection was observed in this quick test.

Formal long-duration duplicate-session certification remains `NOT_RUN`.
