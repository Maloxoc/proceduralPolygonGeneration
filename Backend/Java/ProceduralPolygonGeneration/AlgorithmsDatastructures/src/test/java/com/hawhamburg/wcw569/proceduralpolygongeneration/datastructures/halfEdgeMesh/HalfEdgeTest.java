package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMeshTestUtilities.*;
import static org.junit.jupiter.api.Assertions.*;

class HalfEdgeTest {

    @Test
    void createEdgeTest() {
        HalfEdgeVertex a = new HalfEdgeVertex(Vector2D.ZERO);
        HalfEdgeVertex b = new HalfEdgeVertex(ONE);

        HalfEdge edge = HalfEdge.createEdge(a, b);
        HalfEdge opposite = edge.getOppositeEdge();

        // Uses the same vertex instances?
        assertSame(a, edge.getStartVertex());
        assertSame(b, edge.getEndVertex());
        assertSame(b, opposite.getStartVertex());
        assertSame(a, opposite.getEndVertex());

        // opposites are same?
        assertSame(edge, opposite.getOppositeEdge());
        assertSame(opposite, edge.getOppositeEdge());

        //next is null?
        assertNull(edge.getNext());
        assertNull(opposite.getNext());

        // does not represent loop?
        assertFalse(edge.isLoop());
        assertFalse(opposite.isLoop());
    }

    @Test
    void getVectorTest() {
        HalfEdgeVertex a = new HalfEdgeVertex(RANDOM_A);
        HalfEdgeVertex b = new HalfEdgeVertex(RANDOM_B);

        HalfEdge edge = HalfEdge.createEdge(a, b);
        assertVectorEquals(RANDOM_B.sub(RANDOM_A), edge.getVector());
        assertVectorEquals(RANDOM_A.sub(RANDOM_B), edge.getOppositeEdge().getVector());
    }

    @Test
    void setNextTest() {
        HalfEdge edge = randomEdge();
        HalfEdge opposite = edge.getOppositeEdge();

        edge.setNext(edge);
        assertSame(edge, edge.getNext());
        assertTrue(edge.isLoop());
        assertEquals(List.of(edge), edge.getPolygon());
        assertEquals(List.of(edge), edge.collectChain());

        edge.setNext(opposite);
        opposite.setNext(edge);
        assertSame(opposite, edge.getNext());
        assertTrue(edge.isLoop());
        assertEquals(List.of(edge, opposite), edge.getPolygon());
        assertEquals(List.of(edge, opposite), edge.collectChain());
    }

    @Test
    void collectChainTest() {
        // this pattern does not ensure correct edge positions,
        // but this is irrelevant here
        HalfEdge a = randomEdge();
        HalfEdge b = randomEdge();
        HalfEdge c = randomEdge();

        a.setNext(b);
        b.setNext(c);

        assertEquals(List.of(a, b, c), a.collectChain());
        assertEquals(List.of(b, c), b.collectChain());
        assertEquals(List.of(c), c.collectChain());

        c.setNext(b);
        assertEquals(List.of(a, b, c), a.collectChain());
        assertEquals(List.of(b, c), b.collectChain());
        assertEquals(List.of(c, b), c.collectChain());
    }

    @Test
    void isPolygonTest(){
        HalfEdge a = randomEdge();

        a.setNext(a.getOppositeEdge());

        assertTrue(a.getPolygon().isEmpty());
        assertFalse(a.isLoop());
    }

    @Test
    void getPolygonTest(){
        HalfEdge a = randomEdge();
        HalfEdge b = randomEdge();
        HalfEdge opposite = a.getOppositeEdge();

        assertFalse(a.isLoop());
        assertTrue(a.getPolygon().isEmpty());

        a.setNext(b);
        b.setNext(a);
        opposite.setNext(b.getOppositeEdge());

        assertTrue(a.isLoop());
        assertEquals(List.of(a, b), a.getPolygon());
        assertEquals(List.of(b, a), b.getPolygon());
        assertEquals(a.getPolygon(), a.collectChain());

        assertFalse(opposite.isLoop());
    }

    @Test
    void canBeReferencedInSetTest(){
        HalfEdgeVertex a = new HalfEdgeVertex(TEN);
        HalfEdgeVertex b = new HalfEdgeVertex(ONE);
        HalfEdgeVertex c = new HalfEdgeVertex(RANDOM_A);

        HalfEdge first = HalfEdge.createEdge(a, b);
        HalfEdge second = HalfEdge.createEdge(b, c);
        HalfEdge third = HalfEdge.createEdge(c, a);
        Set<HalfEdge> set = new HashSet<>();

        set.add(first);
        set.add(second);
        set.add(third);

        assertTrue(set.contains(first));
        assertTrue(set.contains(second));
        assertTrue(set.contains(third));

        a.translate(ONE);

        // Hash of Edge 'first' and 'third' changes (adjacent to Vertex 'a'),
        // therefore set becomes inconsistent
        assertFalse(set.contains(first));
        assertTrue(set.contains(second));
        assertFalse(set.contains(third));
    }

    @Test
    void equalsTest(){
        HalfEdgeVertex a = new HalfEdgeVertex(RANDOM_A);
        HalfEdgeVertex b = new HalfEdgeVertex(RANDOM_B);

        HalfEdge first = HalfEdge.createEdge(a, b);
        HalfEdge second = HalfEdge.createEdge(a, b);

        assertEquals(first, second);

        first.setNext(second);
        assertEquals(first, second);
    }

    @Test
    void toStringTest(){
        HalfEdge a = randomEdge();
        assertDoesNotThrow(a::toString);

        a.setNext(a.getOppositeEdge());
        assertDoesNotThrow(a::toString);
    }

    /**
     * creates a random edge
     * @return a random edge
     */
    private static HalfEdge randomEdge(){
        HalfEdgeVertex a = new HalfEdgeVertex(randomVector(NEG_TEN, TEN));
        HalfEdgeVertex b = new HalfEdgeVertex(randomVector(NEG_TEN, TEN));

        return HalfEdge.createEdge(a, b);
    }


}
