"""Reproducible, read-only analysis for BAB 4 progress report."""
from __future__ import annotations

import csv
import json
import math
from collections import Counter
from pathlib import Path
from statistics import mean, median, pstdev

import matplotlib.pyplot as plt


ROOT = Path(__file__).resolve().parents[3]
OUT = Path(__file__).resolve().parents[1]
PROCESSED = OUT / "processed_data"
FIGURES = OUT / "figures"
for directory in (PROCESSED, FIGURES):
    directory.mkdir(parents=True, exist_ok=True)


def read_csv(path: Path):
    with path.open(encoding="utf-8-sig", newline="") as handle:
        return list(csv.DictReader(handle))


def percentile(values, q):
    values = sorted(values)
    if not values:
        return math.nan
    position = (len(values) - 1) * q
    lo, hi = math.floor(position), math.ceil(position)
    return values[lo] if lo == hi else values[lo] + (values[hi] - values[lo]) * (position - lo)


def numeric_summary(values):
    return {
        "n": len(values),
        "mean": mean(values),
        "sd_population": pstdev(values),
        "p50": median(values),
        "p90": percentile(values, 0.90),
        "p95": percentile(values, 0.95),
        "p99": percentile(values, 0.99),
        "minimum": min(values),
        "maximum": max(values),
    }


def write_csv(path: Path, rows, fieldnames):
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=fieldnames)
        writer.writeheader()
        writer.writerows(rows)


def main():
    model_rows = read_csv(ROOT / "reports" / "raw_model_ab_comparison.csv")
    labels = {"old": "YoloV8_320.tflite", "hardneg": "YoloV8_320_clean_hardneg_fp32.tflite"}
    comparison = []
    for key, model_name in labels.items():
        status = [row[f"{key}_status"] for row in model_rows]
        gt_valid = [row["gt_valid"].lower() == "true" for row in model_rows]
        tp = sum(s == "TP" for s in status)
        fp = sum(s == "FP" for s in status)
        fn = sum(s == "FN" for s in status)
        tn = sum(s == "TN" for s in status)
        present = tp + fp
        latency = [float(row[f"{key}_latency_ms"]) for row in model_rows]
        centroid_error = [float(row[f"{key}_centroid_error_px"]) for row in model_rows if row[f"{key}_centroid_error_px"]]
        comparison.append({
            "model": model_name, "samples": len(model_rows), "reference_valid": sum(gt_valid),
            "reference_invalid": len(model_rows) - sum(gt_valid), "tp": tp, "fp": fp, "fn": fn, "tn": tn,
            "presence": present, "precision_pct": 100 * tp / present if present else math.nan,
            "recall_pct": 100 * tp / (tp + fn) if (tp + fn) else math.nan,
            "false_positive_rate_pct": 100 * fp / (fp + tn) if (fp + tn) else math.nan,
            "mean_centroid_error_px": mean(centroid_error), "latency_mean_ms": mean(latency),
            "latency_p50_ms": median(latency), "latency_p95_ms": percentile(latency, 0.95),
        })
    write_csv(PROCESSED / "model_ab_summary.csv", comparison, list(comparison[0]))

    temporal_path = ROOT / "reports" / "temporal_long_final2_pull" / "temporal_long_physical2" / "full_temporal_state_events.csv"
    temporal_rows = [row for row in read_csv(temporal_path) if row["event_type"] == "INFERENCE"]
    inf_ms = [float(row["inference_ms"]) for row in temporal_rows]
    interval_ms = [float(row["fresh_inference_interval_ms"]) for row in temporal_rows[1:]]
    states = Counter(row["state_after"] for row in temporal_rows)
    transitions = Counter(f"{row['state_before']}->{row['state_after']}" for row in temporal_rows if row["state_before"] != row["state_after"])
    temporal_summary = {
        "inference_events": len(temporal_rows),
        "inference_latency_ms": numeric_summary(inf_ms),
        "fresh_interval_ms_excluding_first": numeric_summary(interval_ms),
        "state_after_counts": dict(states),
        "state_transition_counts": dict(transitions),
        "bbox_mask_mismatch_rows": sum(row["bbox_visible"] == "true" and row["authoritative_mask_present"] != "true" for row in temporal_rows),
        "depth_visible_after_lost_rows": sum(row["state_after"] == "LOST" and row["depth_valid"] == "true" for row in temporal_rows),
    }
    (PROCESSED / "temporal_long_run_summary.json").write_text(json.dumps(temporal_summary, indent=2), encoding="utf-8")
    write_csv(PROCESSED / "temporal_state_distribution.csv", [{"state": k, "count": states[k], "percent": 100 * states[k] / len(temporal_rows)} for k in ("SEARCH", "LOCKED", "COAST", "LOST")], ["state", "count", "percent"])
    write_csv(PROCESSED / "temporal_transition_distribution.csv", [{"transition": k, "count": v} for k, v in sorted(transitions.items())], ["transition", "count"])

    review_rows = read_csv(ROOT / "reports" / "temporal_event_review.csv")
    review_counts = Counter(row["transition"] for row in review_rows)
    review_statuses = Counter(row["review_class"] for row in review_rows)
    write_csv(PROCESSED / "temporal_review_inventory.csv", [{"transition": k, "count": v, "review_class": "UNREVIEWED"} for k, v in sorted(review_counts.items())], ["transition", "count", "review_class"])

    replay_rows = read_csv(ROOT / "reports" / "final_long_run_events.csv")
    replay_latency = [float(row["inference_ms"]) for row in replay_rows]
    replay_total = [float(row["total_latency_ms"]) for row in replay_rows]
    replay_summary = {"inference_events": len(replay_rows), "inference_latency_ms": numeric_summary(replay_latency), "total_latency_ms": numeric_summary(replay_total)}
    (PROCESSED / "direct_replay_summary.json").write_text(json.dumps(replay_summary, indent=2), encoding="utf-8")

    depth_rows = read_csv(ROOT / "reports" / "depth_physical_experiment.csv")
    verified = {
        "model_ab_rows": len(model_rows), "temporal_inference_rows": len(temporal_rows),
        "direct_replay_inference_rows": len(replay_rows), "temporal_review_events": len(review_rows),
        "review_unreviewed": review_statuses.get("UNREVIEWED", 0), "physical_depth_rows": len(depth_rows),
    }
    (PROCESSED / "data_inventory.json").write_text(json.dumps(verified, indent=2), encoding="utf-8")

    plt.rcParams.update({"font.family": "DejaVu Sans", "font.size": 9})
    colors = ["#2878B5", "#E07B39"]
    fig, axes = plt.subplots(1, 2, figsize=(9.0, 3.6), constrained_layout=True)
    x = [0, 1]
    axes[0].bar([v - 0.18 for v in x], [r["tp"] for r in comparison], 0.36, label="TP", color="#4C9F70")
    axes[0].bar([v + 0.18 for v in x], [r["fp"] for r in comparison], 0.36, label="FP", color="#C44E52")
    axes[0].set_xticks(x, ["Baseline FP32", "Kandidat hard-negative"])
    axes[0].set_ylabel("Jumlah frame replay")
    axes[0].set_title("Hasil terhadap referensi replay (N=199)")
    axes[0].legend(frameon=False)
    axes[0].set_ylim(0, 125)
    axes[1].bar([v - 0.18 for v in x], [r["precision_pct"] for r in comparison], 0.36, label="Precision", color=colors[0])
    axes[1].bar([v + 0.18 for v in x], [r["recall_pct"] for r in comparison], 0.36, label="Recall", color=colors[1])
    axes[1].set_xticks(x, ["Baseline FP32", "Kandidat hard-negative"])
    axes[1].set_ylabel("Persentase (%)")
    axes[1].set_ylim(0, 105)
    axes[1].set_title("Metrik pada referensi replay")
    axes[1].legend(frameon=False)
    fig.savefig(FIGURES / "Gambar_4_2_perbandingan_model_replay.png", dpi=300, bbox_inches="tight")
    plt.close(fig)

    fig, axes = plt.subplots(1, 2, figsize=(9.0, 3.6), constrained_layout=True)
    axes[0].hist(inf_ms, bins=35, color="#2878B5", edgecolor="white")
    axes[0].axvline(median(inf_ms), color="#C44E52", linestyle="--", label=f"p50 {median(inf_ms):.1f} ms")
    axes[0].axvline(percentile(inf_ms, 0.95), color="#6C757D", linestyle=":", label=f"p95 {percentile(inf_ms, 0.95):.1f} ms")
    axes[0].set_xlabel("Latensi inferensi (ms)")
    axes[0].set_ylabel("Frekuensi")
    axes[0].set_title("Long-run temporal (N=1.700)")
    axes[0].legend(frameon=False)
    state_names = ["SEARCH", "LOCKED", "COAST", "LOST"]
    vals = [states[name] for name in state_names]
    axes[1].bar(state_names, vals, color=["#9ECAE1", "#4C9F70", "#F4B942", "#C44E52"])
    axes[1].set_ylabel("Jumlah hasil inferensi")
    axes[1].set_title("Distribusi state setelah inferensi")
    for idx, val in enumerate(vals): axes[1].text(idx, val + 25, str(val), ha="center", va="bottom", fontsize=8)
    axes[1].set_ylim(0, max(vals) * 1.15)
    fig.savefig(FIGURES / "Gambar_4_3_latensi_dan_state_long_run.png", dpi=300, bbox_inches="tight")
    plt.close(fig)

    coast_rows = read_csv(ROOT / "reports" / "antiblink_coast_comparison.csv")
    fig, ax = plt.subplots(figsize=(6.2, 3.5), constrained_layout=True)
    names = [f"{row['factor']}×\n({float(row['coast_ms']):.0f} ms)" for row in coast_rows]
    values = [float(row["total_ghost_ms"]) for row in coast_rows]
    ax.bar(names, values, color=["#4C9F70", "#86BBD8", "#E07B39"])
    ax.set_ylabel("Akumulasi ghost pada replay referensi (ms)")
    ax.set_title("Uji kandidat durasi COAST")
    for idx, val in enumerate(values): ax.text(idx, val + 50, f"{val:.0f}", ha="center", fontsize=8)
    fig.savefig(FIGURES / "Gambar_4_4_perbandingan_durasi_coast.png", dpi=300, bbox_inches="tight")
    plt.close(fig)


if __name__ == "__main__":
    main()
