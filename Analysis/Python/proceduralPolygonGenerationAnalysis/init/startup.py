import plotly.io as pio


def set_default_viewer(renderer: str = "default"):
    if not (renderer in pio.renderers):
        print(f"could not find renderer {renderer}. Using default renderer")
        return

    pio.renderers.default = renderer
