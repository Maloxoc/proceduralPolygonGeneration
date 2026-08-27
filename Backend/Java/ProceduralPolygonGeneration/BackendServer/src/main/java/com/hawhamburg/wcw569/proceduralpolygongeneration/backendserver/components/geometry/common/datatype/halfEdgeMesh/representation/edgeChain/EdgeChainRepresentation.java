package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.edgeChain;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.helper.EdgeChainBuilder;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMeshTransformer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * Base class used to represent Edge chains for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 */
@Slf4j
@Getter
@TypeHierarchy("edgeChain")
public abstract class EdgeChainRepresentation extends HalfEdgeMeshTransformer<Long> {
    private final List<HalfEdge> longestChain;

    protected EdgeChainRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
        this.longestChain = mesh.getStartOfLongestChain().collectChain();
        HalfEdgeVertex first = this.getLongestChain().getFirst().getStartVertex();
        this.startingPoint = first.getPosition();
    }

    /**
     * Calculates the next direction to take. Has to destructively remove entries from the input
     * @param representation the representation to extract the next direction from
     * @return the next direction
     */
    protected abstract Vector2D nextDirection(List<Long> representation);

    /**
     * Checks and if necessary alters the given input-list
     * @param representation the representation to check
     * @return false, if no alteration, true otherwise
     */
    protected abstract boolean preBuildCheckup(List<Long> representation);

    @Override
    protected abstract void encode(HalfEdgeMesh mesh);

    @Override
    public HalfEdgeMesh decode(List<Long> representation){
        representation = new ArrayList<>(representation);

        EdgeChainBuilder builder = new EdgeChainBuilder(this.startingPoint);
        if (this.preBuildCheckup(representation)){
            log.info("Pre build checkup failed, trying to adjust input");
        }

        while (!representation.isEmpty()){
            Vector2D nextDirection = nextDirection(representation);
            builder.addEdge(nextDirection);
        }

        return builder.finish();
    }

    /**
     * Checks, whether the representation represents a loop
     * @return true, if a loop is represented, false otherwise
     */
    public boolean representsLoop(){
        return this.longestChain.getFirst().isLoop();
    }
}
