# Projection AppOps audit

The following snapshots were collected on the SM-T295:

- `reports/appops_before_projection.txt`
- `reports/appops_projection_active_dump.txt`
- `reports/appops_after_home.txt`
- `reports/current_appops_after_recents.txt`

`PROJECT_MEDIA` was reported as `ignore` both before/after the tested session, while `START_FOREGROUND` was allowed. No clear AppOp transition caused by HOME was observed. The decisive evidence remains the framework MediaProjection stop and `dumpsys media_projection` becoming `null`.
