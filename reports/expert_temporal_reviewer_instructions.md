# Instruksi Review Visual Citra USG

Tujuan review ini adalah menilai keberadaan dan kontinuitas target vena pada cuplikan citra ultrasonografi. Reviewer tidak perlu menilai performa algoritma, confidence model, atau state aplikasi.

Untuk setiap `REVIEW_xxx`, periksa video dan contact sheet yang tersedia. Isi form hanya berdasarkan kondisi visual citra USG.

## Kolom review

`target_visible_before`, `target_visible_at_event`, dan `target_visible_after`:

- `YES`
- `NO`
- `UNCERTAIN`

`same_target_continuous`:

- `YES`
- `NO`
- `UNCERTAIN`

`visual_quality`:

- `GOOD`
- `MODERATE`
- `POOR`

`review_confidence`:

- `HIGH`
- `MEDIUM`
- `LOW`

Tuliskan catatan pada `reviewer_notes` jika citra terlalu gelap, probe bergerak cepat, struktur vena kurang jelas, target keluar dari area scan, terdapat beberapa struktur mirip vena, atau ada kondisi lain yang menyulitkan interpretasi.

Jangan menentukan `FALSE_BLINK`, `TRUE_TARGET_LOSS`, atau label performa sistem. Label tersebut dihitung setelah anotasi visual selesai.
