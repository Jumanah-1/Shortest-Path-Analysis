import csv
from pathlib import Path
import matplotlib.pyplot as plt

ROOT = Path(__file__).resolve().parent.parent
RESULTS = ROOT / "results"

with open(RESULTS / "algorithm_comparison.csv", newline="") as file:
    data = list(csv.DictReader(file))

for graph_type in ["Sparse", "Dense"]:

    rows = sorted(
        [row for row in data if row["GraphType"] == graph_type],
        key=lambda row: int(row["Vertices"])
    )

    vertices = [int(row["Vertices"]) for row in rows]
    bellman_ford = [float(row["BellmanFordMs"]) for row in rows]
    dijkstra = [float(row["DijkstraMs"]) for row in rows]

    plt.figure(figsize=(10, 6))

    plt.plot(
        vertices,
        bellman_ford,
        marker="o",
        linewidth=2.5,
        label="Bellman-Ford",
        color="#DC2626"
    )

    plt.plot(
        vertices,
        dijkstra,
        marker="s",
        linewidth=2.5,
        label="Dijkstra",
        color="#2563EB"
    )

    plt.title(
        f"{graph_type} Graph Performance Comparison",
        fontsize=16,
        fontweight="bold"
    )

    plt.xlabel("Number of Vertices")
    plt.ylabel("Average Execution Time (ms)")
    plt.xticks(vertices)
    plt.ylim(bottom=0)
    plt.grid(True, linestyle="--", alpha=0.3)
    plt.legend()
    plt.tight_layout()

    output = RESULTS / f"{graph_type.lower()}_comparison.png"

    plt.savefig(output, dpi=300, bbox_inches="tight")
    plt.close()

    print(f"Saved: {output}")

print("All charts generated successfully.")
