package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey.datastructures.LineSegment;

/**
 * Represents a possible Event executed by the {@link ShamosHoey}-Algorithm
 */
class Event implements Comparable<Event>{
    private final double x;
    private final EventType type;
    private final LineSegment segment;

    Event(double x, EventType type, LineSegment segment) {
        this.x = x;
        this.type = type;
        this.segment = segment;
    }

    @Override
    public int compareTo(Event o) {
        if (this.x != o.x) return Double.compare(this.x, o.x);

        // special case, x is equal --> process left points first
        if (this.type == o.type) return Integer.compare(this.segment.getId(), o.segment.getId());
        return this.type == EventType.LEFT ? -1 : 1;
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@ GETTER @@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    double getX() {
        return x;
    }

    LineSegment getSegment() {
        return segment;
    }

    EventType getType() {
        return type;
    }

    /**
     * What event is cataloged (a leftmost point or a rightmost point)
     */
    enum EventType {
        LEFT,
        RIGHT,
    }
}