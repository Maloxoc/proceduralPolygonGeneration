package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey.datastructures.LineSegment;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey.datastructures.SweepLineStatus;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import static com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.PolygonHelper.cross;

/**
 * Implementation of the <a href=https://euro.ecom.cmu.edu/people/faculty/mshamos/1976GeometricIntersection.pdf>Shamos-Hoey-Algorithm</a>
 * used to determine if an intersection exists within a given set of line-segments.
 * @apiNote this implementation does not detect intersections, if 2 lines merely share an end-point. This is useful for simplicity checks of polygons.
 * @implNote can not use {@link TreeSet} because ordering would not be preserved correctly.
 */
public class ShamosHoey {

    /**
     * Implementation of Algorithm 1 from the Paper
     * @param lineSegments the line segments to check for intersections
     * @return true, if any intersections are detected, false otherwise
     *
     * @implNote Uses {@link SweepLineStatus} as the datastructure T mentioned in the paper
     */
    public static boolean apply(Vector2D[][] lineSegments) {
        //sort step
        List<Event> events = new ArrayList<>();

        int numSegments = 0;

        for (Vector2D[] lineSegment : lineSegments) {
            if (lineSegment.length != 2) throw new IllegalStateException("Line segments must have exactly 2 elements");
            LineSegment segment = new LineSegment(lineSegment[0],  lineSegment[1], numSegments++);
            events.add(new Event(segment.getLeftMostX(), Event.EventType.LEFT, segment));
            events.add(new Event(segment.getRightMostX(), Event.EventType.RIGHT, segment));
        }

        Collections.sort(events);

        // create datastructure T
        SweepLineStatus sweepStatus = new SweepLineStatus();

        // Implementation of for loop
        for (Event event : events) {
            sweepStatus.setSweepX(event.getX());
            LineSegment segment = event.getSegment();

            LineSegment above = sweepStatus.above(segment);
            LineSegment below = sweepStatus.below(segment);
            if (event.getType() == Event.EventType.LEFT) {
                sweepStatus.insert(segment);
                if (intersects(segment, above, numSegments) || intersects(segment, below, numSegments)) return true;
            } else {

                if (intersects(above, below, numSegments)) return true;
                sweepStatus.delete(segment);
            }
        }

        return false;
    }

    /**
     * Helper method that checks, if 2 lines intersect
     * @param line1 the first line
     * @param line2 the second line
     * @param numSegments the amount of vertices to consider
     * @return true, if the lines intersect
     */
    private static boolean intersects(LineSegment line1, LineSegment line2, int numSegments) {
        if (line1 == null || line2 == null) return false;

        Vector2D a = line1.getA();
        Vector2D b = line1.getB();
        Vector2D c = line2.getA();
        Vector2D d = line2.getB();

        double ccw1 = cross(a, b, c);
        double ccw2 = cross(a, b, d);
        double ccw3 = cross(c, d, a);
        double ccw4 = cross(c, d, b);

        boolean isNeighbour = areNeighbours(line1, line2, numSegments);
        if (ccw1 == 0 && ccw2 == 0 && ccw3 == 0 && ccw4 == 0) return checkCollinearLines(line1, line2, isNeighbour);

        if (isNeighbour) return ((ccw1 * ccw2 < 0) && (ccw3 * ccw4 < 0));

        return ((ccw1 * ccw2 <= 0) && (ccw3 * ccw4 <= 0));
    }

    /**
     * Checks, if two collinear lines on the same straight line are intersecting each other
     * @param line1 the first line
     * @param line2 the second line
     * @param isNeighbour are the 2 lines neighbors?
     * @return true, if the lines intersect each other, false otherwise
     */
    private static boolean checkCollinearLines(LineSegment line1, LineSegment line2, boolean isNeighbour) {
        Vector2D a = line1.getA();
        Vector2D b = line1.getB();
        Vector2D c = line2.getA();
        Vector2D d = line2.getB();

        double minX1 = Math.min(a.x(), b.x());
        double minY1 = Math.min(a.y(), b.y());
        double maxX1 = Math.max(a.x(), b.x());
        double maxY1 = Math.max(a.y(), b.y());

        double minX2 = Math.min(c.x(), d.x());
        double minY2 = Math.min(c.y(), d.y());
        double maxX2 = Math.max(c.x(), d.x());
        double maxY2 = Math.max(c.y(), d.y());

        boolean overlapX = maxX1 >= minX2 && maxX2 >= minX1;
        boolean overlapY = maxY1 >= minY2 && maxY2 >= minY1;

        if (overlapX && overlapY) {
            if (isNeighbour) {
                boolean lenientOverlapX = maxX1 > minX2 && maxX2 > minX1;
                boolean lenientOverlapY = maxY1 > minY2 && maxY2 > minY1;
                return lenientOverlapX || lenientOverlapY;
            }
            return true;
        }

        return false;
    }

    /**
     * Checks, if 2 line segments are neighbors
     * @param line1 the first line
     * @param line2 the second line
     * @param numSegments the amount of vertices to consider
     * @return true, if both lines are neighbors, false otherwise
     */
    private static boolean areNeighbours(LineSegment line1, LineSegment line2, int numSegments) {
        int id1 = line1.getId();
        int id2 = line2.getId();

        return (Math.abs(id1 - id2) == 1) ||
               (Math.abs(id1 - id2) == numSegments - 1);    //special case, first and last segment are also neighbors
    }
}
