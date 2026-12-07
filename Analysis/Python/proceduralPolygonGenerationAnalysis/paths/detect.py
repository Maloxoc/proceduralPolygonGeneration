import os
from pathlib import Path
from typing import Callable


def gather_correct_files(path: Path,
                         sub_path: Path,
                         named: bool,
                         predicate: Callable[[Path], bool],
                         rename: bool = False) \
        -> list[tuple[str, Path]]:
    """
    Gathers all files with certain properties within a specified directory and it's subdirectories
    recursively and returns them in a list
    :param path: the specified directory
    :param sub_path: the current path from the base directory to where the method is right now
    :param named: if the files should get a different name other than their filename
    :param predicate: which files should be selected
    :param rename: should the file be renamed
    :return: a list of paths to files in the specified directory and its subdirectories with the
    properties checked by predicate
    """
    files: list[tuple[str, Path]] = []
    for file in path.iterdir():
        name = file.stem
        if file.is_file():
            if predicate(file):
                if named:
                    name = input(f"name of {sub_path.joinpath(name)}: ")
                    if rename:
                        abs_path = path.joinpath(file)
                        new_path = abs_path.parent / (name + abs_path.suffix)
                        os.rename(abs_path, new_path)
                        file = new_path
                files.append((name, file))

        elif file.is_dir():
            files.extend(gather_correct_files(file, sub_path.joinpath(name), named, predicate))

    return files
