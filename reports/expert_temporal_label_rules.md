# Expert temporal label rules

## Blinded review procedure

Reviewers receive only `blinded_expert_review/clips/REVIEW_NNN.mp4`, the matching contact sheet, and `expert_temporal_review_form.csv`. The fixed randomization seed is **20261130**. The telemetry mapping and original transition names remain internal.

For each item, inspect the raw SonoStar image first and enter only the allowed values:

- Visibility fields: `YES`, `NO`, or `UNCERTAIN`.
- `same_target_continuous`: `YES`, `NO`, or `UNCERTAIN`.
- `visual_quality`: `GOOD`, `MODERATE`, or `POOR`.
- `review_confidence`: `HIGH`, `MEDIUM`, or `LOW`.

Do not use YOLO confidence or the hidden transition as anatomy ground truth.

## Deterministic post-review derivation

Labels are derived only after a valid review row exists and the internal mapping is joined.

### COAST→LOST

- `TRUE_TARGET_LOSS`: target visible before = `YES`, and target at/after event is not visibly valid (`NO`), with no critical uncertainty.
- `FALSE_BLINK`: the same target remains visibly valid across the event: before, at, and after are `YES`, and same-target-continuous = `YES`.
- `AMBIGUOUS`: any critical field is `UNCERTAIN`, visual quality is insufficient, or evidence does not support either class.

### LOST→LOCKED

- `TRUE_REACQUISITION`: target is absent/invalid before (`NO`) and visibly valid after (`YES`), with same-target continuity = `NO` or not applicable.
- `BLINK_REACQUISITION`: target is continuously visible through the preceding LOST interval: before, at, and after are `YES`, same-target-continuous = `YES`.
- `SUSPECTED_FALSE_REACQUISITION`: a visible accepted region does not correspond to a plausible vein target; this requires an explicit reviewer note.
- `AMBIGUOUS`: insufficient or conflicting evidence.

Ambiguous events are excluded from confirmed blink and ghost rates. No label is pre-populated in the review form.
