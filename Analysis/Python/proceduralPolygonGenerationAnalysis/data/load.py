from pathlib import Path

import pandas as pd
from pandas import DataFrame

from data.DataFormat import DataFormat


def load_data(path: Path, data_format: DataFormat = DataFormat.CSV, separator: str = ";") -> DataFrame:
    """
    Loads data from an external file. Data-format must be specified. Defaults to CSV data
    :param path: the path of the file to load
    :param data_format: data format to load (default: csv)
    :param separator: the separator to use (default: ;)
    :return:
    """
    match data_format:
        case DataFormat.CSV:
            df = pd.read_csv(filepath_or_buffer=path, sep=separator)
        case _:
            raise NotImplementedError

    if isinstance(df, pd.DataFrame):
        return df

    raise ValueError("internal error")
