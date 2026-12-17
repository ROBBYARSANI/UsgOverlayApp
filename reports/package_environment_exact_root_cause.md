# Package environment exact-root-cause status

## Result

The minimal probe with the exact production applicationId fails, while the byte-equivalent minimal probe with an alternate applicationId and the same signing certificate passes. This clears the capture implementation and implicates package identity or package-specific OS state.

## Classification

`FAIL — PACKAGE IDENTITY / OS PACKAGE STATE CAUSAL`

The exact OS-maintained state responsible (AppOps record, UID history, package policy, or another identity-bound MediaProjection policy) has not been isolated. No production manifest component can be called causal because the exact-ID minimal APK omitted those components and still failed.

No minimum production fix was applied.
