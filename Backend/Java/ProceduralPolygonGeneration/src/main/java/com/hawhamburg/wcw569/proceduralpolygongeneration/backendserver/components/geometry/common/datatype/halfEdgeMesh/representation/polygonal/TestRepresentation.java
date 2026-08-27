package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.polygonal;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;

import java.util.List;

/**
 * Implementation of PolygonRepresentation for testing.
 */
@TypeHierarchy("test")
public class TestRepresentation extends PolygonRepresentation{
    private final HalfEdgeMesh otherMesh = new HalfEdgeMesh();

    public TestRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
        encode(mesh);
    }

    @Override
    protected void encode(HalfEdgeMesh mesh) {
        this.otherMesh.getEdges().addAll(mesh.getEdges());
        this.otherMesh.getPolygons().addAll(mesh.getPolygons());

        this.otherMesh.getVertices().addAll(
                mesh.getVertices().stream().
                        map((vertex) -> {
                            Vector2D pos = vertex.getPosition();
                            HalfEdgeVertex v = new HalfEdgeVertex(pos.y(), pos.x());
                            v.setRepresentative(vertex.getRepresentative());
                                return v;
                            }
                        ).toList());
    }

    @Override
    public HalfEdgeMesh decode(List<List<Long>> representation) {
        return this.otherMesh;
    }
}
