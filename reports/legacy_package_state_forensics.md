# Legacy package state forensics

The legacy package remains installed/restored for historical reference. AppOps and standby snapshots are stored in `production_appops_matrix.txt`, `appops_baseline.txt`, and `standby_bucket_baseline.txt`.

No privileged AppOps reset was performed in this migration run. The exact-ID minimal probe had already failed after a fresh diagnostic install, so the legacy state remains unresolved:

`LEGACY_PACKAGE_STATE_UNRESOLVED`
