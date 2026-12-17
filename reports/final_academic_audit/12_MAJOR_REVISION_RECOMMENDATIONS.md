# 12 Major Revision Recommendations

1. Complete BAB 5 conclusion and recommendations. The current template text was deliberately not authored because the task prohibits completing it without the research results being complete.
2. Run independent physical-depth validation with a phantom/caliper reference and matching anterior/center/posterior point. Report MAE, RMSE, bias, repeatability, and error by depth only after valid rows exist.
3. Build a separately annotated needle-tip/needle-shaft dataset; implement and validate detection, association, depth, and 2D projection-angle modules before claiming them as system output.
4. Test live `MediaProjectionFrameSource` isolation from overlay feedback; replay is not a replacement for this validation.
5. Conduct a protocolled expert temporal review and, if in scope, clinical/user evaluation. Do not infer clinical performance from replay telemetry.
6. Preserve/export model-training metadata and a labelled evaluation split before reporting architecture/training metrics beyond what the app artifact exposes.
7. Replace remaining BAB 5 and appendix template content when the author supplies the final research conclusions and appendix material.
