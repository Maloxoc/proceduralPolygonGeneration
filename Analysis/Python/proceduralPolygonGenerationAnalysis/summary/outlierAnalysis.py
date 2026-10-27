import sys
from pathlib import Path

import pandas as pd
import plotly.express as px

from data.load import load_data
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

    fig.show()


def show_time_graphs(path: Path):
    files: list[tuple[str, Path]] = gather_correct_files(path, Path(), False, predicates.non_summary_csv)
    for name, file in files:
        show_time_graph(load_data(file), name)


if __name__ == "__main__":
    arguments = sys.argv[1:]

    for arg in arguments:
        show_time_graphs(Path(arg))
