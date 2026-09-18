package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;

/**
 * Stores Symmetry Values
 */
@PublicClass
public enum Symmetry {
    L,
    T,
    I,
    F,
    DIAGONAL,
    NONE;

    @Override
    public String toString() {
        return switch (this){
            case L -> "l";
            case T -> "t";
            case I -> "i";
            case F -> "f";
            case DIAGONAL -> "\\";
            case NONE -> "x";
        };
    }
}
