package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.polygonal;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
import java.util.List;

/**
 * Implementation of PolygonRepresentation for testing.
 */
@TypeHierarchy("test")
@PublicClass
public class TestRepresentation extends PolygonRepresentation{
    private final HalfEdgeMesh otherMesh = new HalfEdgeMesh();

    @PublicConstructor
    public TestRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected void encode(HalfEdgeMesh mesh) {
        this.otherMesh.getEdges().addAll(mesh.getEdges());
        this.otherMesh.getPolygons().addAll(mesh.getPolygons());

        this.otherMesh.getVertices().addAll(
                mesh.getVertices().stream().
                        map((vertex) -> {
                            Vector2D pos = vertex.getVector();
                            HalfEdgeVertex v = otherMesh.addVertex(new Vector2D(pos.y(), pos.x()));
                            v.informAboutEdge(vertex.getRepresentative());
                                return v;
                            }
                        ).toList());
    }

    @Override
    public HalfEdgeMesh decode(List<List<Long>> representation) {
        return this.otherMesh;
    }

    @Override
    public HalfEdgeMesh generate(Sample sample, Path path) {
        this.encode(this.getMesh());
        return this.otherMesh;
    }
}
