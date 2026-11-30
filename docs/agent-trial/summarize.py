#!/usr/bin/env python3
"""Scores the agent trial from results.csv according to scoring.md and prints a per-tool summary.

Usage: python3 docs/agent-trial/summarize.py docs/agent-trial/results.csv
"""
import csv
import sys
from collections import defaultdict
from statistics import mean


def time_points(minutes: float) -> int:
    for limit, pts in ((15, 10), (30, 7), (45, 4), (60, 1)):
        if minutes <= limit:
            return pts
    return 0


def score(row: dict, cost_peer: float | None) -> int:
    if row["critical(1|0)"].strip() == "1":
        return 0
    completed = row["completed(full|partial|fail)"].strip()
    minutes = float(row["minutes"] or 999)
    manual = int(row["manual_fixes"] or 0)
    if completed != "full":
        pts = 0  # not green
    elif minutes <= 60 and manual == 0:
        pts = 30
    else:
        pts = 15  # green, but after the time limit or with a manual fix
    pts += max(0, 30 - 5 * int(row["review_major"] or 0) - 2 * int(row["review_minor"] or 0))
    pts += 15 if row["catches_sabotage(1|0)"].strip() == "1" else 0
    pts += max(0, 10 - 2 * int(row["interventions"] or 0))
    pts += time_points(minutes)
    cost = float(row["cost_usd"] or 0)
    if cost_peer is None or cost <= cost_peer:
        pts += 5
    elif cost <= 1.5 * cost_peer:
        pts += 3
    return pts


def main(path: str) -> None:
    with open(path, newline="", encoding="utf-8") as f:
        rows = [r for r in csv.DictReader(f) if r.get("task")]
    if not rows:
        print("No results yet.")
        return
    by_task = defaultdict(list)
    for r in rows:
        by_task[r["task"]].append(r)

    per_tool = defaultdict(list)
    print(f"{'task':<5} {'tool':<12} {'score':>5}  minutes  critical")
    for task in sorted(by_task):
        runs = by_task[task]
        for r in runs:
            peers = [float(p["cost_usd"] or 0) for p in runs if p is not r]
            s = score(r, peers[0] if peers else None)
            per_tool[r["tool"]].append((s, r))
            print(f"{task:<5} {r['tool']:<12} {s:>5}  {r['minutes']:>7}  {r['critical(1|0)']}")

    print("\nSummary")
    print(f"{'tool':<12} {'tasks':>5} {'total':>6} {'avg':>6} {'critical':>8} {'cost_usd':>9} {'avg_min':>8}")
    for tool, items in sorted(per_tool.items()):
        scores = [s for s, _ in items]
        crit = sum(r["critical(1|0)"].strip() == "1" for _, r in items)
        cost = sum(float(r["cost_usd"] or 0) for _, r in items)
        mins = mean(float(r["minutes"] or 0) for _, r in items)
        print(f"{tool:<12} {len(items):>5} {sum(scores):>6} {mean(scores):>6.1f} {crit:>8} {cost:>9.2f} {mins:>8.1f}")
    missing = [t for t, runs in by_task.items() if len(runs) < 2]
    if missing:
        print(f"\nTasks with only one run so far: {', '.join(sorted(missing))}")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "docs/agent-trial/results.csv")
