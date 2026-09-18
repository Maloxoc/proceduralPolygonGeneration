package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;

/**
 * Stores Heuristic Values
 */
@PublicClass
public enum Heuristic {
    ENTROPY,
    MRV,
    SCANLINE;

    @Override
    public String toString() {
        return switch (this) {
            case ENTROPY -> "Entropy";
            case MRV -> "MRV";
            case SCANLINE -> "Scanline";
        };
    }
}
