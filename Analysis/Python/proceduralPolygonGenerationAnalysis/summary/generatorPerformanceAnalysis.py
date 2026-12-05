import re
import sys

import pandas as pd
import plotly.graph_objects as go
import plotly.express as px

from pathlib import Path
from data.DataFormat import DataFormat
from data.load import load_data
from plotly.subplots import make_subplots

from init.startup import set_default_viewer
from paths.detect import gather_correct_files
from summary import predicates

BASE_COLUMNS = [
    "total runs",
    "successful runs",
    "generated simple polygons",
    "generated simple, changed polygons",
]
N_BASE: int = len(BASE_COLUMNS)  # total runs, successful runs, simple, simple+changed
SEG_LEN: int = 6  # min, 1. quartile, mean/median, 3. quartile, max, avg
BAR_WIDTH: float = 0.25
COLORS: list[str] = ["#C7D3E3", "#8FB0D6", "#4C78A8", "#1F3F6B"]


def avg_analysis(data: pd.DataFrame, description: str, frame: str) -> pd.DataFrame:
    """
    calculates the time analysis
    :param data: the data to be analyzed
    :param description: a description of the analysis
    :param frame: the frame to analyze
    :return: an analysis of the timing
    """
    analysis: pd.DataFrame = pd.DataFrame({
        "min. " + description: [data[frame].min()],
        "1. quart." + description: [data[frame].quantile(0.25)],
        "median " + description: [data[frame].median()],
        "3. quart." + description: [data[frame].quantile(0.75)],
        "max. " + description: [data[frame].max()],
        "avg. " + description: [data[frame].mean()],
    })

    return analysis


def summarize_generation_performance(file: Path) -> pd.DataFrame:
    """
    Summarizes a generation performance dataframe. Expected format: csv with separator ';'.
    Expected dataheader:    "isSuccessful;isSimpleMesh;remainsUnchanged;generationTime"
    Expected datatypes:         boolean     boolean         boolean         integer
    :param file: the path of the file to load
    :return: a summary dataframe
    """

    data = load_data(file, DataFormat.CSV)
    cleaned_data = data.dropna()
    cleaned_data = cleaned_data[cleaned_data["generationTime"] < 5000]

    cleaned_data["size_change_vertices"] = cleaned_data["finalSizeVertices"] / cleaned_data["initialSizeVertices"]
    cleaned_data["size_change_edges"] = cleaned_data["finalSizeEdges"] / cleaned_data["initialSizeEdges"]

    successful_data = cleaned_data[cleaned_data.isSuccessful]
    simple_data = successful_data[successful_data.isSimpleMesh]
    simple_changed_data = simple_data[~simple_data.remainsUnchanged]

    summary: pd.DataFrame = pd.DataFrame({
        "total runs": [cleaned_data.shape[0]],
        "successful runs": [successful_data.shape[0]],
        "generated simple polygons": [simple_data.shape[0]],
        "generated simple, changed polygons": [simple_changed_data.shape[0]],
    })

    summary = pd.concat([summary, avg_analysis(cleaned_data, "time per generation", "generationTime")], axis=1)
    summary = pd.concat([summary, avg_analysis(successful_data, "time (successful runs)", "generationTime")], axis=1)
    summary = pd.concat([summary, avg_analysis(simple_data, "time (simple polygons)", "generationTime")], axis=1)
    summary = pd.concat([summary, avg_analysis(simple_changed_data, "time (simple changed polygons)", "generationTime")], axis=1)

    summary = pd.concat([summary, avg_analysis(successful_data, "vertex size change (successful runs)", "size_change_vertices")], axis=1)
    summary = pd.concat([summary, avg_analysis(simple_data, "vertex size change  (simple polygons)", "size_change_vertices")], axis=1)
    summary = pd.concat([summary, avg_analysis(simple_changed_data, "vertex size change  (simple changed polygons)", "size_change_vertices")], axis=1)

    summary.to_csv(file.with_stem(file.stem + "summary"), index=False, sep=";", decimal=",")
    return summary


def show_summary(summary_frames: list[tuple[str, pd.DataFrame]]) -> None:
    """
    Shows the summaries as pyplot plots
    :param summary_frames: the frame to show
    :return: Nothing
    """
    names = [data[0] for data in summary_frames]
    summaries = [data[1] for data in summary_frames]

    show_amount_summary(summaries, names)
    show_segment_comparison(summaries, names)


def _spread_labels(values: list[float], min_gap: float, bottom_offset: float) -> list[float]:
    """
    Nudge label heights downward so labels of (nearly) equal values don't overlap,
    while keeping the last label above bottom_offset.
    """
    positions = []
    for v in values:  # values are processed top to bottom
        y = v if not positions else min(v, positions[-1] - min_gap)
        positions.append(y)

    if not positions:
        return positions

    # Bottom-up pass: lift the last label to at least bottom_offset, then push
    # earlier labels back up just enough to restore the gap (and no further).
    positions[-1] = max(positions[-1], bottom_offset)
    for i in range(len(positions) - 2, -1, -1):
        positions[i] = max(positions[i], positions[i + 1] + min_gap)

    return positions


def _segment_label(df: pd.DataFrame, seg: int) -> str:
    """Function generated by generative AI.
    Derive the segment label (e.g. 'A') from the 'min. A' column name."""
    name = str(df.columns[N_BASE + seg * SEG_LEN])
    label = re.sub(r"^\s*min\.?\s*", "", name, flags=re.IGNORECASE).strip()
    return label or f"Segment {seg + 1}"


def show_segment_comparison(
        summarized_frames: list[pd.DataFrame],
        names: list[str] | None = None,
) -> None:
    """Function generated by generative AI.
    Compare each segment (A, B, ...) across all files using boxplots.

    One subplot per segment, one box per file. Each segment consists of the
    columns (min, 1. quartile, mean, 3. quartile, max, avg) and is read by
    position, so the column names only matter for the subplot titles.
    The first row of each frame is used.
    """
    names = names or []
    i = len(names) + 1
    while len(names) < len(summarized_frames):
        names.append(f"File {i}")
        i = i + 1
    colors = px.colors.qualitative.Plotly

    n_segments = max((len(df.columns) - N_BASE) // SEG_LEN for df in summarized_frames)
    if n_segments == 0:
        raise ValueError("No segment columns found after the first 4 columns.")

    titles = []
    for s in range(n_segments):
        source = next(
            (df for df in summarized_frames if (len(df.columns) - N_BASE) // SEG_LEN > s),
            None,
        )
        if source is None:
            continue
        titles.append(_segment_label(source, s))

    fig = make_subplots(
        rows=1,
        cols=n_segments,
        horizontal_spacing=0.08,
        subplot_titles=titles,
    )

    for s in range(n_segments):
        start = N_BASE + s * SEG_LEN
        for f, (df, name) in enumerate(zip(summarized_frames, names)):
            if len(df.columns) < start + SEG_LEN:
                continue  # this file has fewer segments
            mn, q1, med, q3, mx, avg = (float(df.iloc[0, start + k]) for k in range(SEG_LEN))
            fig.add_trace(
                go.Box(
                    x=[name],
                    lowerfence=[mn],
                    q1=[q1],
                    median=[med],
                    q3=[q3],
                    upperfence=[mx],
                    mean=[avg],
                    boxmean=False,  # the avg is shown as a diamond below
                    name=name,
                    marker_color=colors[f % len(colors)],
                    boxpoints=False,
                    showlegend=False,
                ),
                row=1,
                col=s + 1,
            )
            # Mark the average as a diamond
            fig.add_trace(
                go.Scatter(
                    x=[name],
                    y=[avg],
                    mode="markers",
                    marker=dict(symbol="diamond", size=8, color="black"),
                    name="avg",
                    legendgroup="avg",
                    showlegend=(s == 0 and f == 0),
                    hovertemplate=f"{name} avg: {avg:,.3f}<extra></extra>",
                ),
                row=1,
                col=s + 1,
            )

    fig.update_yaxes(showgrid=True, gridcolor="#EEEEEE")
    fig.update_layout(
        height=450,
        width=max(500, 380 * n_segments),
        margin=dict(l=10, r=10, t=40, b=10),
        template="plotly_white",
        legend=dict(orientation="h", yanchor="top", y=-0.1, xanchor="center", x=0.5),
    )
    fig.show()


def show_amount_summary(summarized_frames: list[pd.DataFrame], names: list[str]) -> None:
    """
    Function generated by generative AI.
    Show one compact horizontal bar chart per frame, side by side.

    Each bar shows the absolute value at its left (inside the bar) and the
    share relative to the previous metric at its right (after the bar).
    Each frame is expected to hold one summary row (the first row is used).
    :param summarized_frames: the frames to summarize
    :param names: the names of the summarized frames
    :return: Nothing
    """

    names = names or []
    i = len(names) + 1
    while len(names) < len(summarized_frames):
        names.append(f"File {i}")
        i = i + 1

    n = len(summarized_frames)
    fig = make_subplots(
        rows=1,
        cols=n,
        shared_yaxes=True,
        horizontal_spacing=0.04,
        subplot_titles=names,
    )

    for i, df in enumerate(summarized_frames, start=1):
        values = [float(df[c].iloc[0]) for c in BASE_COLUMNS]
        max_val = max(values) if max(values) > 0 else 1.0
        label_y = _spread_labels(values, min_gap=max_val * 0.04, bottom_offset=100)

        # Overlaid bars: one trace per metric, same x position
        for name, color, v in zip(BASE_COLUMNS, COLORS, values):
            # noinspection PyTypeChecker
            fig.add_trace(
                go.Bar(
                    x=[0],
                    y=[v],
                    width=BAR_WIDTH,
                    name=name,
                    marker_color=color,
                    legendgroup=name,
                    showlegend=(i == 1),  # legend only once
                    hovertemplate=f"{name}: {v:,.0f}<extra></extra>",
                ),
                row=1,
                col=i,
            )

        # Absolute values on the left of the bar
        fig.add_trace(
            go.Scatter(
                x=[-BAR_WIDTH / 2] * len(values),
                y=label_y,
                mode="text",
                text=[f"{int(v):,}" for v in values],
                textposition="middle left",
                showlegend=False,
                hoverinfo="skip",
            ),
            row=1,
            col=i,
        )

        # Relative values (vs. previous metric) on the right of the bar
        rel_text = [""] + [
            f"{cur / prev:.1%}" if prev else "n/a"
            for prev, cur in zip(values[:-1], values[1:])
        ]
        fig.add_trace(
            go.Scatter(
                x=[BAR_WIDTH / 2] * len(values),
                y=label_y,
                mode="text",
                text=rel_text,
                textposition="middle right",
                showlegend=False,
                hoverinfo="skip",
            ),
            row=1,
            col=i,
        )

        fig.update_xaxes(
            range=[-1.1, 1.1],
            visible=False,
            row=1,
            col=i,
        )

    fig.update_yaxes(showgrid=True, gridcolor="#EEEEEE", rangemode="tozero")
    fig.update_layout(
        barmode="overlay",
        height=450,
        width=max(500, 330 * n),
        margin=dict(l=10, r=10, t=40, b=10),
        template="plotly_white",
        legend=dict(orientation="h", yanchor="top", y=-0.02, xanchor="center", x=0.5),
    )
    fig.show()


def summarize_and_show(files: list[tuple[str, Path]]):
    summary_frames: list[tuple[str, pd.DataFrame]] = []

    for name, file in files:
        summary_frames.append((name, summarize_generation_performance(file)))

    show_summary(summary_frames)


def summarize_path(path: Path, named=False):
    files: list[tuple[str, Path]] = gather_correct_files(path, Path(), named, predicates.non_summary_csv)
    summarize_and_show(files)


if __name__ == '__main__':
    arguments = sys.argv[1:]
    is_named = False
    set_default_viewer("browser")

    for arg in arguments:
        if arg == "--toggle_named":
            is_named = not is_named
        else:
            print(arg)
            summarize_path(Path(arg), is_named)
