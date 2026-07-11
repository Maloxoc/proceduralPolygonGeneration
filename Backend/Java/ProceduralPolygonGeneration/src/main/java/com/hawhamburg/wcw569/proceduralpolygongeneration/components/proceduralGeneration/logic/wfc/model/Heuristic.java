package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model;

/**
 * Stores Heuristic Values
 */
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
