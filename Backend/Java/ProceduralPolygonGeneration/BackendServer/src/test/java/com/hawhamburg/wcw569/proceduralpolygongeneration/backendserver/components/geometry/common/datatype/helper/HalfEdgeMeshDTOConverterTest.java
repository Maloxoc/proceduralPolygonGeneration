package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Tests for {@link HalfEdgeMeshDTOConverter}
 */
class HalfEdgeMeshDTOConverterTest {

    @Test
    void testHalfEdgeMeshDTOConverterRoundtripIsEqual() {
        HalfEdgeMesh mesh = new HalfEdgeMesh();

        HalfEdgeVertex a = mesh.addVertex(new Vector2D(0, 0));
        HalfEdgeVertex b = mesh.addVertex(new Vector2D(0, 1));
        HalfEdgeVertex c = mesh.addVertex(new Vector2D(1, 1));

        HalfEdge ab = mesh.addEdge(a, b);
        HalfEdge bc = mesh.addEdge(b, c);
        HalfEdge ca = mesh.addEdge(c, a);

        HalfEdge ba = ab.getOppositeEdge();
        HalfEdge ac = ca.getOppositeEdge();

        ab.setNext(bc);
        bc.setNext(ca);
        ca.setNext(ab);

        HalfEdgeMeshDTO dto = HalfEdgeMeshDTOConverter.dtoFromMesh(mesh);
        HalfEdgeMesh decoded = HalfEdgeMeshDTOConverter.meshFromDTO(dto);

        assertEquals(mesh, decoded);

        ba.setNext(ac);
        assertNotEquals(mesh, decoded);
        ba.setNext(null);
        assertEquals(mesh, decoded);

        Vector2D translation = new Vector2D(100, 100);
        mesh.translate(translation);
        decoded.translate(translation);
        assertEquals(mesh, decoded);

        HalfEdgeVertex d = mesh.addVertex(new Vector2D(0, 0));
        assertNotEquals(mesh, decoded);

        decoded.addVertex(d.getVector());

        assertEquals(mesh, decoded);

        assertEquals(mesh, HalfEdgeMeshDTOConverter.meshFromDTO(HalfEdgeMeshDTOConverter.dtoFromMesh(decoded)));
    }
}
