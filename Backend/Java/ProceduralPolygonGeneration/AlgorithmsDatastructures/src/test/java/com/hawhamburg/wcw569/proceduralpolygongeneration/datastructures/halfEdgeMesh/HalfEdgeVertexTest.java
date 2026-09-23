package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMeshTestUtilities.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link HalfEdgeVertex}
 */
class HalfEdgeVertexTest {

    @Test
    void equalsTest(){
        HalfEdgeVertex v1 = new HalfEdgeVertex(Vector2D.ZERO);
        HalfEdgeVertex v2 = new HalfEdgeVertex(0, 0);  // same values, different instances
        HalfEdgeVertex v3 = new HalfEdgeVertex(ONE);

        assertEquals(v1, v2);
        assertNotEquals(v1, v3);
        assertEquals(v1.hashCode(), v2.hashCode());
        v1.translate(ONE);
        assertEquals(v1, v3);
    }

    @Test
    void testCanBeReferencedInSet(){
        HalfEdgeVertex v1 = new HalfEdgeVertex(Vector2D.ZERO);
        HalfEdgeVertex v2 = new HalfEdgeVertex(ONE);
        Set<HalfEdgeVertex> set = new HashSet<>();
        set.add(v1);

        assertTrue(set.contains(v1));

        assertTrue(v1.translate(ONE));

        //Hash is changed, therefore set is inconsistent
        assertFalse(set.contains(v1));
        assertTrue(set.add(v2));
        assertEquals(v1, v2);
        assertEquals(v1.hashCode(), v2.hashCode());
    }

    @Test
    void translateTest(){
        HalfEdgeVertex v1 = new HalfEdgeVertex(Vector2D.ZERO);
        assertTrue(v1.translate(ONE));
        assertFalse(v1.translate(Vector2D.ZERO));

        assertVectorEquals(ONE, v1.getVector());
    }

    @Test
    void getOutgoingEdgesTest(){
        HalfEdgeVertex a = new HalfEdgeVertex(Vector2D.ZERO);
        HalfEdgeVertex b = new HalfEdgeVertex(RANDOM_A);
        HalfEdgeVertex c = new HalfEdgeVertex(RANDOM_B);

        HalfEdge ab = HalfEdge.createEdge(a, b);
        HalfEdge bc = HalfEdge.createEdge(b, c);
        HalfEdge ca = HalfEdge.createEdge(c, a);


        assertTrue(a.getOutgoingEdges().isEmpty());

        // Around vertex 'a', outgoing edges are:
        // 'a' -> 'b', then 'a' -> 'c' via the opposite of ca.
        ab.setNext(bc);
        bc.setNext(ca);
        ca.setNext(ab);

        a.setRepresentative(ab);
        b.setRepresentative(bc);
        c.setRepresentative(ca);

        // may not be wanted, needs investigation
        ab.getOppositeEdge().setNext(ca.getOppositeEdge());
        bc.getOppositeEdge().setNext(ab.getOppositeEdge());
        ca.getOppositeEdge().setNext(bc.getOppositeEdge());

        List<HalfEdge> outgoing = a.getOutgoingEdges();

        assertEquals(2, outgoing.size());
        assertSame(ab, outgoing.getFirst());
    }

    @Test
    void setRepresentativeTest(){
        HalfEdgeVertex v1 = new HalfEdgeVertex(Vector2D.ZERO);
        HalfEdgeVertex v2 = new HalfEdgeVertex(RANDOM_A);
        HalfEdgeVertex v3 = new HalfEdgeVertex(RANDOM_B);
        HalfEdge a = HalfEdge.createEdge(v1, v2);
        HalfEdge b = HalfEdge.createEdge(v1, v3);

        v1.setRepresentative(a);
        assertEquals(a, v1.getRepresentative());
        v1.setRepresentative(b);
        assertEquals(a, v1.getRepresentative());
    }
}
