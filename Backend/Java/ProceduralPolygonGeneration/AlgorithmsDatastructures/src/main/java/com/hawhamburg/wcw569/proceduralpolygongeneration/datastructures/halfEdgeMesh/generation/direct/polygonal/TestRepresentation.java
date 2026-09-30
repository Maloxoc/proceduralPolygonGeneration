package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.polygonal;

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
    private HalfEdgeMesh otherMesh = new HalfEdgeMesh();

    @PublicConstructor
    public TestRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected void encode(HalfEdgeMesh mesh) {
        this.otherMesh = mesh.copy();

        for (HalfEdgeVertex vertex : mesh.getVertices()) {
            Vector2D pos = vertex.getVector();
            Vector2D newPos = new Vector2D(pos.y(), pos.x());
            vertex.translate(newPos.sub(pos));
        }
        this.otherMesh.translate(Vector2D.RIGHT);
        this.otherMesh.translate(new Vector2D(-1, 0));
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
