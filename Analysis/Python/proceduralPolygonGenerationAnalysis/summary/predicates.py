from pathlib import Path


def non_summary_csv(file: Path) -> bool:
    return file.suffix == ".csv" and file.stem.lower().find("summary") < 0
