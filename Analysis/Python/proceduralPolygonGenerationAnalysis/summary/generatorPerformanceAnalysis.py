from pathlib import Path

import pandas as pd

from data.DataFormat import DataFormat
from data.load import load_data


def time_analysis(data: pd.DataFrame, description: str) -> pd.DataFrame:
    """
    calculates the time analysis
    :param data: the data to be analyzed
    :param description: a description of the analysis
    :return: an analysis of the timing
    """
    analysis: pd.DataFrame = pd.DataFrame({
        "min. " + description: [data["generationTime"].min()],
        "1. quart." + description: [data["generationTime"].quantile(0.25)],
        "median " + description: [data["generationTime"].median()],
        "3. quart." + description: [data["generationTime"].quantile(0.75)],
        "max. " + description: [data["generationTime"].max()],
        "avg. " + description: [data["generationTime"].mean()],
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
    successful_data = cleaned_data[cleaned_data.isSuccessful]
    simple_data = successful_data[successful_data.isSimpleMesh]
    simple_changed_data = simple_data[~simple_data.remainsUnchanged]

    summary: pd.DataFrame = pd.DataFrame({
        "total runs": [cleaned_data.shape[0]],
        "successful runs": [successful_data.shape[0]],
        "generated simple polygons": [simple_data.shape[0]],
        "generated simple, changed polygons": [simple_changed_data.shape[0]],
    })

    summary = pd.concat([summary, time_analysis(cleaned_data, "time per generation")], axis=1)
    summary = pd.concat([summary, time_analysis(successful_data, "time (successful runs)")], axis=1)
    summary = pd.concat([summary, time_analysis(simple_data, "time (simple polygons)")], axis=1)
    summary = pd.concat([summary, time_analysis(simple_changed_data, "time (simple changed polygons)")], axis=1)

    summary.to_csv(file.with_stem(file.stem + "summary"), index=False, sep=";", decimal=",")
    return summary


def show_summary(loaded_files: list[pd.DataFrame]) -> None:
    pass


def main(*files):
    summary_frames: list[pd.DataFrame] = []

    for file in files:
        summary_frames.append(summarize_generation_performance(file))

    show_summary(summary_frames)


if __name__ == '__main__':
    df = summarize_generation_performance(
        Path("C:\\Users\\marvi\\Documents\\proceduralPolygonGeneration\\out\\zip\\2026-10-25_13-00-37.131.csv"))
