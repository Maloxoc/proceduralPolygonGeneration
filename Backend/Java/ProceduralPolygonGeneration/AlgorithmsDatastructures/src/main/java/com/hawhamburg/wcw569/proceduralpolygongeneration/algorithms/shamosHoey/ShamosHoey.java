package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.shamosHoey;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicReference;

import static com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.PolygonHelper.cross;

/**
 * Implementation of the <a href=https://euro.ecom.cmu.edu/people/faculty/mshamos/1976GeometricIntersection.pdf>Shamos-Hoey-Algorithm</a>
 * used to determine if an intersection exists within a given set of line-segments.
 * @apiNote this implementation does not detect intersections, if 2 lines merely share an end-point. This is useful for simplicity checks of polygons
 */
public class ShamosHoey {

    /**
     * Implementation of Algorithm 1 from the Paper
     * @param lineSegments the line segments to check for intersections
     * @return true, if any intersections are detected, false otherwise
     *
     * @implNote Uses {@link TreeSet} as the datastructure T mentioned in the paper
     */
    public static boolean apply(Vector2D[][] lineSegments) {
        //sort step
        List<Event> events = new ArrayList<>();

        for (Vector2D[] lineSegment : lineSegments) {
            if (lineSegment.length != 2) throw new IllegalStateException("Line segments must have exactly 2 elements");
            LineSegment segment = new LineSegment(lineSegment[0],  lineSegment[1]);
            events.add(new Event(segment.getLeftMostX(), Event.EventType.LEFT, segment));
            events.add(new Event(segment.getRightMostX(), Event.EventType.RIGHT, segment));
        }

        Collections.sort(events);

        // create datastructure T
        //Lambdas require effectively final variables
        AtomicReference<Double> sweepX = new AtomicReference<>(0.0);

        TreeSet<LineSegment> treeSpace = new TreeSet<>((s1, s2) -> {
            double y1 = s1.getYAt(sweepX.get());
            double y2 = s2.getYAt(sweepX.get());

            if (y1 != y2) return Double.compare(y1, y2);

            //Identity fallback, Tree-sets compare elements by compare == 0. If 0, the tree thinks the element already exists.
            return Integer.compare(s1.hashCode(), s2.hashCode());
        });

        // Implementation of for loop
        for (Event event : events) {
            sweepX.set(event.getX());
            LineSegment segment = event.getSegment();

            LineSegment a = treeSpace.higher(segment);
            LineSegment b = treeSpace.lower(segment);
            if (event.getType() == Event.EventType.LEFT) {
                treeSpace.add(segment);
                if (intersects(segment, a) || intersects(segment, b)) return true;
            } else {
                if (intersects(a, b)) return true;
                treeSpace.remove(segment);
            }
        }

        return false;
    }

    /**
     * Helper method that checks, if 2 lines intersect
     * @param line1 the first line
     * @param line2 the second line
     * @return true, if the lines intersect
     */
    private static boolean intersects(LineSegment line1, LineSegment line2) {
        if (line1 == null || line2 == null) return false;

        Vector2D a = line1.getA();
        Vector2D b = line1.getB();
        Vector2D c = line2.getA();
        Vector2D d = line2.getB();

        double ccw1 = cross(a, b, c);
        double ccw2 = cross(a, b, d);
        double ccw3 = cross(c, d, a);
        double ccw4 = cross(c, d, b);

        return ((ccw1 * ccw2 < 0) && (ccw3 * ccw4 < 0));
    }
}
