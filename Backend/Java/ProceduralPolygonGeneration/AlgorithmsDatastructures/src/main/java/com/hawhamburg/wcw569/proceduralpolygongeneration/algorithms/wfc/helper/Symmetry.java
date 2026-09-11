package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper;

/**
 * Stores Symmetry Values
 */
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
