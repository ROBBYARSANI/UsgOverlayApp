# Blinded expert temporal review package

This package contains 113 anonymized review items randomized with fixed seed `20261130`:

- `clips/REVIEW_NNN.mp4` — raw source-video clip, approximately 1.5 s before and after the event;
- `contact_sheets/REVIEW_NNN.jpg` — five raw frames with only anonymized ID and sample position.

The files do not expose confidence, state names, automatic labels, or original event IDs. Use `reports/expert_temporal_review_form.csv` for annotations. Keep `reports/expert_review_event_mapping.csv` internal and do not provide it to reviewers.

The review form is intentionally blank. A second reviewer must receive the same blinded package independently; do not share reviewer answers before agreement/adjudication.
