# Installed package/environment comparison

Artifacts: `production_dumpsys_package.txt`, `probe_dumpsys_package.txt`, `production_appops_matrix.txt`, and `probe_appops_matrix.txt`.

| property | production | probe |
|---|---|---|
| package/UID | `com.example.usgandroidapp` / 10006 | `com.example.projectionprobe` / 10026 |
| target/compile/min SDK | 34 / 34 / 26 | 34 / 34 / 26 |
| service | VeinDetectionService + ProbeLikeProjectionService | ProbeService + ProdLikeService |
| application class | default Android application | default Android application |
| overlay permission | requested/granted | not requested |
| projection permissions | foreground + mediaProjection | foreground + mediaProjection |

ProbeLikeProjectionService uses probe logic inside the production package and fails. ProdLikeService uses production-like capture logic under the probe package and passes the quick physical gate. This points to package/application environment, subject to 120-second confirmation.
