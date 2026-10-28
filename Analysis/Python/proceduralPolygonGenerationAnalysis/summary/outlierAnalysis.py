import sys
from pathlib import Path

import pandas as pd
import plotly.graph_objs as go
from plotly.subplots import make_subplots

from data.load import load_data
from init.startup import set_default_viewer
from paths.detect import gather_correct_files
from summary import predicates


def add_time_chart(fig: go.Figure, data: pd.DataFrame,
                   median: float, mean: float,
                   row: int, col: int,
                   show_legend=True):
    x = data.index

    fig.add_trace(
        go.Scatter(
            x=x,
            y=data["generationTime"],
            mode="lines+markers",
            name="Generation Time",
            showlegend=False,
        ),
        row=row,
        col=col,
    )

    x_range = [x.min(), x.max()]
    fig.add_trace(
        go.Scatter(
            x=x_range, y=[median, median],
            mode="lines",
            line=dict(color="red", dash="dot"),
            name="Median generation time",
            legendgroup="median",
            showlegend=show_legend,
        ),
        row=row,
        col=col,
    )

    fig.add_trace(
        go.Scatter(
            x=x_range, y=[mean, mean],
            mode="lines",
            line=dict(color="green", dash="dash"),
            name="Mean generation time",
            legendgroup="mean",
            showlegend=show_legend,
        ),
        row=row,
        col=col,
    )

    return fig


def add_time_histogram(fig: go.Figure, data: pd.DataFrame,
                       median: float, mean: float,
                       row: int, col: int,
                       show_legend=True):
    counts = data.groupby("generationTime").size().reset_index(name="count")

    fig.add_trace(
        go.Bar(
            x=counts["generationTime"],
            y=counts["count"],
            width=1,
            name="Count",
            showlegend=False,
        ),
        row=row,
        col=col,
    )

    y_range = [0, counts["count"].max()]
    fig.add_trace(
        go.Scatter(
            x=[median, median],
            y=y_range,
            mode="lines",
            line=dict(color="red", dash="dot"),
            name="Median generation time",
            legendgroup="median",
            showlegend=show_legend,
        ),
        row=row,
        col=col,
    )

    fig.add_trace(
        go.Scatter(
            x=[mean, mean],
            y=y_range,
            mode="lines",
            line=dict(color="green", dash="dash"),
            name="Mean generation time",
            legendgroup="mean",
            showlegend=show_legend,
        ),
        row=row,
        col=col,
    )


def get_combined_figure(data: pd.DataFrame, name: str | None = None) -> go.Figure:
    median, mean = data["generationTime"].median(), data["generationTime"].mean()

    name = name or "unnamed"

    fig = make_subplots(
        rows=1, cols=2,
        horizontal_spacing=0.08,
        subplot_titles=(f"{name} - development of generation time", f"{name} - distribution of generation times"),
    )

    add_time_chart(fig, data, median, mean, row=1, col=1, show_legend=True)
    add_time_histogram(fig, data, median, mean, row=1, col=2, show_legend=False)
    fig.update_layout(
        legend=dict(orientation="h", yanchor="top", xanchor="center", x=0.5, y=-0.15),
    )

    return fig


def show_time_graphs(path: Path):
    files: list[tuple[str, Path]] = gather_correct_files(path, Path(), False, predicates.non_summary_csv)
    for name, file in files:
        data = load_data(file)
        fig = get_combined_figure(data, name)

        fig.show()


if __name__ == "__main__":
    arguments = sys.argv[1:]
    set_default_viewer("browser")

    for arg in arguments:
        show_time_graphs(Path(arg))
