import sys
from pathlib import Path

import pandas as pd
import plotly.express as px

from data.load import load_data
from init.startup import set_default_viewer
from paths.detect import gather_correct_files
from summary import predicates


def show_time_graph(data: pd.DataFrame, name: str | None = None):
    if name is None:
        name = "unnamed"

    fig = px.line(
        data,
        x=data.index,
        y="generationTime",
        title=name,
        markers=True,
    )

    fig.add_hline(
        y=data["generationTime"].median(),
        line_color="red",
        showlegend=True,
        name="Median generationTime",
        line_dash="dot",
    )

    fig.add_hline(
        y=data["generationTime"].mean(),
        line_color="green",
        showlegend=True,
        name="Mean generationTime",
        line_dash="dash",
    )

    fig.update_layout(
        legend=dict(orientation="h", yanchor="top", xanchor="center", x=0.5)
    )

    fig.show()


def show_time_graphs(path: Path):
    files: list[tuple[str, Path]] = gather_correct_files(path, Path(), False, predicates.non_summary_csv)
    for name, file in files:
        show_time_graph(load_data(file), name)


if __name__ == "__main__":
    arguments = sys.argv[1:]
    set_default_viewer("browser")

    for arg in arguments:
        show_time_graphs(Path(arg))
