# 03 Mathematical Formula Audit

## Coverage

Native Word/OMML formulas and their rendered appearance were inspected. The audit covered the formulas for FASR, ultrasound wavelength, multiplicative speckle, ROI/letterbox, normalization, convolution, prototype-mask reconstruction, temporal association, centroid, Euclidean distance, needle-angle projection, calibration, F1, fresh-result FPS, signed error, and MAE.

## Corrected issue

BAB 2 contained a duplicated display label `(2.8)`. The temporal-association formula is now `(2.9)` and the following centroid, distance, and angle labels are consecutively `(2.10)` through `(2.13)`. The original mask-reconstruction formula remains `(2.8)`.

## Calibration verification

The implemented profile agrees with the report:

`s_y = D_scan / (y_bottom - y_origin) = 20 / (416 - 56) = 0.055556 mm/pixel`.

The document correctly treats `y_skin = 56 px` as a manual/session profile reference, not an automatically detected skin surface. The formulas for anterior, center, and posterior depth use source-frame coordinates, not 320 x 320 model coordinates. This establishes a profile conversion only; it is not a physical-accuracy result.

## Limit

MAE/RMSE equations are mathematically suitable but no physical-reference rows exist, so the report does not claim a measured MAE/RMSE/bias/repeatability value.
