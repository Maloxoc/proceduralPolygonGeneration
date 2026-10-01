package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.DirectHalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.helper.EdgeChainBuilder;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileExtractor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion.NumberMapConverter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Base class used to represent Edge chains for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 */
@TypeHierarchy("edgeChain")
@PublicClass
public abstract class EdgeChainRepresentation extends DirectHalfEdgeMeshGenerator {
    private final List<HalfEdge> longestChain;
    private final Vector2D startingPoint;

    EdgeChainRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
        this.longestChain = mesh.getStartOfLongestChain().collectChain();
        HalfEdgeVertex first = this.getLongestChain().getFirst().getStartVertex();
        this.startingPoint = first.getVector();
    }

    @Override
    protected Set<IdTile> extractRepresentation(Generation generation){
        DirectGeneration directGeneration = (DirectGeneration) generation;
        IdTileExtractor extractor = new IdTileExtractor(List.of(directGeneration.getDirectRepresentation()), this.representsLoop());
        return extractor.getIdTiles();
    }

    /**
     * Calculates the next direction to take. Has to destructively remove entries from the input
     * @param representationIterator an iterator of the representation to extract the next direction from
     * @param generation the generation-specific data
     * @return the next direction
     */
    protected abstract Vector2D nextDirection(Iterator<Long> representationIterator, Generation generation);

    /**
     * Checks and if necessary alters the given input-list
     * @param representation the representation to check
     * @return false, if no alteration, true otherwise
     */
    protected boolean preBuildCheckup(List<Long> representation) {
        return false;
    }

    @Override
    protected HalfEdgeMesh decode(List<Long> representation, Generation generation) {
        representation = new ArrayList<>(representation);

        EdgeChainBuilder builder = new EdgeChainBuilder(this.getStartingPoint());
        if (this.preBuildCheckup(representation)){
            System.out.println("Pre build checkup failed, trying to adjust input");
        }

        Iterator<Long> representationIterator = representation.iterator();
        while (!representationIterator.hasNext()){
            Vector2D nextDirection = nextDirection(representationIterator, generation);
            builder.addEdge(nextDirection);
        }

        return builder.finish();
    }

    @Override
    protected GenerationResult buildMesh(List<List<Integer>> generatedOutput, Generation generation) {
        List<List<Long>> converted = NumberMapConverter.convertToLong(generatedOutput);
        return GenerationResult.success(this.decode(converted.getFirst(), generation));
    }

    /**
     * Checks, whether the representation represents a loop
     * @return true, if a loop is represented, false otherwise
     */
    @PublicMethod
    public boolean representsLoop(){
        return this.longestChain.getFirst().isLoop();
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@ GETTER @@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    List<HalfEdge> getLongestChain() {
        return longestChain;
    }

    private Vector2D getStartingPoint() {
        return this.startingPoint;
    }
}
