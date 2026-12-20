#!/usr/bin/env python3
"""Render MemoryProbe CSV as a self-contained SVG using only the Python standard library."""
import argparse
import csv
from pathlib import Path
from xml.sax.saxutils import escape

WIDTH, HEIGHT = 1100, 680
LEFT, RIGHT, TOP, BOTTOM = 90, 40, 70, 100
SERIES = [
    ("max_bytes", "#2563eb", "max"),
    ("total_bytes", "#16a34a", "total"),
    ("free_bytes", "#d97706", "free"),
    ("used_bytes", "#dc2626", "used"),
]


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("csv_file", nargs="?", default="memory.csv")
    parser.add_argument("--output", default="memory-usage.svg")
    args = parser.parse_args()

    rows = list(csv.DictReader(Path(args.csv_file).open(newline="", encoding="utf-8")))
    if not rows:
        raise SystemExit("CSV contains no samples; run MemoryProbe first.")

    xs = [int(row["sample"]) for row in rows]
    values = {name: [int(row[name]) / (1024 * 1024) for row in rows] for name, _, _ in SERIES}
    ymax = max(max(series) for series in values.values()) or 1.0
    xspan = max(1, max(xs) - min(xs))
    plot_w, plot_h = WIDTH - LEFT - RIGHT, HEIGHT - TOP - BOTTOM

    def x_coord(index: int) -> float:
        return LEFT + (xs[index] - min(xs)) / xspan * plot_w

    def y_coord(value: float) -> float:
        return TOP + (1.0 - value / ymax) * plot_h

    parts = [
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{WIDTH}" height="{HEIGHT}" viewBox="0 0 {WIDTH} {HEIGHT}">',
        '<rect width="100%" height="100%" fill="white"/>',
        '<text x="550" y="36" text-anchor="middle" font-family="sans-serif" font-size="24" font-weight="bold">JVM heap metrics</text>',
    ]
    for tick in range(6):
        value = ymax * tick / 5
        y = y_coord(value)
        parts.append(f'<line x1="{LEFT}" y1="{y:.1f}" x2="{WIDTH-RIGHT}" y2="{y:.1f}" stroke="#e5e7eb"/>')
        parts.append(f'<text x="{LEFT-12}" y="{y+5:.1f}" text-anchor="end" font-family="sans-serif" font-size="13">{value:.1f}</text>')
    parts.extend([
        f'<line x1="{LEFT}" y1="{TOP}" x2="{LEFT}" y2="{HEIGHT-BOTTOM}" stroke="#374151"/>',
        f'<line x1="{LEFT}" y1="{HEIGHT-BOTTOM}" x2="{WIDTH-RIGHT}" y2="{HEIGHT-BOTTOM}" stroke="#374151"/>',
        f'<text x="25" y="{HEIGHT/2:.0f}" transform="rotate(-90 25 {HEIGHT/2:.0f})" text-anchor="middle" font-family="sans-serif" font-size="16">Heap size (MiB)</text>',
        f'<text x="{WIDTH/2}" y="{HEIGHT-25}" text-anchor="middle" font-family="sans-serif" font-size="16">Sample</text>',
    ])
    for name, color, label in SERIES:
        points = " ".join(f"{x_coord(i):.1f},{y_coord(value):.1f}" for i, value in enumerate(values[name]))
        parts.append(f'<polyline fill="none" stroke="{color}" stroke-width="2.5" points="{points}"/>')
    legend_x = LEFT + 10
    for index, (_, color, label) in enumerate(SERIES):
        x = legend_x + index * 220
        parts.append(f'<line x1="{x}" y1="{HEIGHT-66}" x2="{x+30}" y2="{HEIGHT-66}" stroke="{color}" stroke-width="3"/>')
        parts.append(f'<text x="{x+40}" y="{HEIGHT-61}" font-family="sans-serif" font-size="14">{escape(label)}</text>')
    parts.append("</svg>")
    Path(args.output).write_text("\n".join(parts), encoding="utf-8")
    print(f"Saved {args.output}")


if __name__ == "__main__":
    main()
