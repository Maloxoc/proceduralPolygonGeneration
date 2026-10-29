package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;

/**
 * Stores 2 arbitrary values in a single instance
 */
@PublicClass
public class Tuple<A, B> {
    private final A first;
    private final B second;

    public Tuple(A first, B second) {
        this.first = first;
        this.second = second;
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@ GETTER @@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */
    @PublicMethodGetter
    public A getFirst() {
        return first;
    }

    @PublicMethodGetter
    public B getSecond() {
        return second;
    }
}

