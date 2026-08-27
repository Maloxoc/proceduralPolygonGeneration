package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.helper;

import lombok.Getter;
import lombok.Setter;

/**
 * Stores 3 arbitrary values in a single instance
 */
@Getter
@Setter
public class Triple<A, B, C> {
    private A first;
    private B second;
    private C third;

    public Triple(A first, B second, C third) {
        this.first = first;
        this.second = second;
        this.third = third;
    }
}

