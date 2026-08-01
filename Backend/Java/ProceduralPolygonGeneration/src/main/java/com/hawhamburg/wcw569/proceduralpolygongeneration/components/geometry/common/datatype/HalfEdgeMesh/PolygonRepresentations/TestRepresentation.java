package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.PolygonRepresentations;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeVertexDTO;

import java.util.List;

/**
 * Implementation of PolygonRepresentation for testing.
 */
public class TestRepresentation extends PolygonRepresentation{
    private final HalfEdgeMeshDTO otherMesh = new HalfEdgeMeshDTO();

    public TestRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);
        encode(mesh);
    }

    @Override
    protected void encode(HalfEdgeMeshDTO mesh) {
        otherMesh.getEdges().addAll(mesh.getEdges());
        otherMesh.getPolygons().addAll(mesh.getPolygons());

        otherMesh.getVertices().addAll(
                mesh.getVertices().stream().
                        map((vertex) -> {
                            HalfEdgeVertexDTO v = new HalfEdgeVertexDTO();
                                v.setX(vertex.getY());
                                v.setY(vertex.getX());
                                v.setRepresentationalEdgeIndex(vertex.getRepresentationalEdgeIndex());
                                return v;
                            }
                        ).toList());
    }

    @Override
    public HalfEdgeMeshDTO decode(List<List<Long>> representation) {
        return otherMesh;
    }
}
