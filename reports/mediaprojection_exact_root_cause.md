# Exact root-cause status

## 2×2 result

- A: probe code + probe package = PASS.
- B: probe code + production package = FAIL after HOME.
- C: production-like capture code + probe package = PASS in recorded quick HOME and SonoStar gates.
- D: production code + production package = FAIL.

This matches the `PRODUCTION_PACKAGE_ENVIRONMENT_CAUSAL` pattern: minimal probe logic fails only when hosted by the production application environment, while production-like capture logic passes under the probe package.

The precise package subcomponent (manifest/provider/permission metadata or another process-wide package interaction) is not yet isolated. No minimum production fix was applied.
