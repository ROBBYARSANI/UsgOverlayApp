# Clean application ID migration validation

## New identity

`com.example.usgandroidapp.v2`, implemented as the `clean` Gradle flavor with shared source and unchanged namespace.

## Evidence

- Clean capture-only passed the recorded HOME quick repetitions.
- Clean full production passed HOME quick gates and one direct SonoStar session at +125 seconds with the same PID and active MediaProjection.
- No `MEDIA_PROJECTION_ON_STOP` occurred in the clean sessions recorded here.
- Legacy `com.example.usgandroidapp` remains the historically failing identity.
- RecordedVideoFrameSource existing smoke evidence remains 20/20 inference, 20/20 temporal updates, SESSION_END.

## Acceptance status

The formal requirement of 3/3 HOME at 120 seconds and 3/3 SonoStar at 120 seconds was not fully completed. Therefore migration is technically promising but not yet certified as final production acceptance. No ML/temporal/depth change was made.

## Verdict status

The formal acceptance gate remains incomplete. The current certification verdict is recorded in `clean_identity_final_certification.md` as `FAIL — CLEAN ID ACCEPTANCE GATE FAILED`, meaning insufficient completed trials—not a demonstrated clean-ID runtime failure.
