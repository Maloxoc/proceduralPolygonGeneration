package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey.datastructures;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey.ShamosHoey;

import java.util.Comparator;
import java.util.TreeSet;

/**
 * Sweep-line datastructure T of the {@link ShamosHoey}-Algorithm. Improved by generative AI
 * Keeps all currently "active" segments ordered by their y-coordinate at the current sweep position.
 */
public class SweepLineStatus {
    private static final double EQUAL_THRESHOLD = 1e-12;
    private final TreeSet<LineSegment> segments = new TreeSet<>(new SweepComparator());
    private double sweepX = Double.NEGATIVE_INFINITY;

    /**
     * Sets the current x-position of the sweep line. Must be called before every operation.
     */
    public void setSweepX(double sweepX) {
        this.sweepX = sweepX;
    }

    /**
     * Inserts the segment at its correct position.
     */
    public void insert(LineSegment segment) {
        segments.add(segment);
    }

    /**
     * Removes the segment (found by identity).
     */
    public void delete(LineSegment segment) {
        if (!segments.remove(segment)) {
            segments.removeIf(s -> s == segment);
        }
    }

    /**
     * @return the direct neighbor with a larger y at the sweep position, or null if none exists.
     * The segment may or may not be contained in the structure yet.
     */
    public LineSegment above(LineSegment segment) {
        return segments.higher(segment);
    }

    /**
     * @return the direct neighbor with a smaller y at the sweep position, or null if none exists.
     * The segment may or may not be contained in the structure yet.
     */
    public LineSegment below(LineSegment segment) {
        return segments.lower(segment);
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@ HELPERS @@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    private class SweepComparator implements Comparator<LineSegment> {
        @Override
        public int compare(LineSegment s1, LineSegment s2) {
            return SweepLineStatus.this.compare(s1, s2);
        }
    }

    /**
     * Orders two segments at the current sweep position:
     * <ol>
     *     <li>by the y on the current sweep line</li>
     *     <li>(on previous tie) by slope</li>
     *     <li>(on previous tie) by id of the segment</li>
     * </ol>
     * @param s1 the first segment
     * @param s2 the second segment
     * @return -1, if s1 is smaller by the ranking described above, 1 if s2 is smaller
     */
    private int compare(LineSegment s1, LineSegment s2) {
        if (s1 == s2) return 0;

        double y1 = s1.getYAt(sweepX);
        double y2 = s2.getYAt(sweepX);
        if (Math.abs(y1 - y2) > EQUAL_THRESHOLD) return Double.compare(y1, y2);

        int bySlope = Double.compare(slope(s1), slope(s2));
        if (bySlope != 0) return bySlope;

        return Integer.compare(s1.getId(), s2.getId());
    }

    /**
     * calculates the slope of a segment.
     * Vertical segments count as +infinity (they extend upwards from their lower point).
     * @param s the line to calculate the slope for
     * @return the slope of the line
     */
    private static double slope(LineSegment s) {
        double dx = s.getB().x() - s.getA().x();
        if (dx == 0) return Double.POSITIVE_INFINITY;
        return (s.getB().y() - s.getA().y()) / dx;
    }
}