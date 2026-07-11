package com.hawhamburg.wcw569.proceduralpolygongeneration.components.id_allocation.facade.api;

/**
 * API for exposed color-related tasks. Currently Unused
 */
@SuppressWarnings("unused")
public interface ColorFacade {
    /**
     * returns the RGBA-Value of the color with a given ID
     * @param id the id to search
     * @return the RGBA-Value of the color if it exists, -1 otherwise
     */
    int getColor(long id);

    /**
     * globally registers a new color by its r, g, b and a channel
     * @param red the red channel
     * @param green the green channel
     * @param blue the blue channel
     * @param alpha the alpha channel
     * @return the global ID, under which it was registered
     */
    long registerColor(byte red, byte green, byte blue, byte alpha);
}
