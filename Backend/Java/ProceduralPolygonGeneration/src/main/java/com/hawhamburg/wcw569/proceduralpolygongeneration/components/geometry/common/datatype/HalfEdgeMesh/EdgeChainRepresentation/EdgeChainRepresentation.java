package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.EdgeChainRepresentation;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper.EdgeChainBuilder;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.HalfEdgeMeshTransformer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * Base class used to represent Edge chains for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMeshDTO} into a
 * representation the simpletiled Model can work with.
 */
@Slf4j
@Getter
public abstract class EdgeChainRepresentation extends HalfEdgeMeshTransformer<Long> {
    private final List<HalfEdgeDTO> longestChain;

    protected EdgeChainRepresentation(HalfEdgeMeshDTO mesh) {
        super(mesh);
        this.longestChain = getMeshHelper().collectChain(getMeshHelper().getStartOfLongestChain());

        List<HalfEdgeDTO> longestChain = this.getLongestChain();
        HalfEdgeVertexDTO first = this.meshHelper.getStart(longestChain.getFirst());
        this.startingPoint = new Vector2D(first.getX(), first.getY());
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
    protected abstract void encode(HalfEdgeMeshDTO mesh);

    @Override
    public HalfEdgeMeshDTO decode(List<Long> representation){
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
        return this.getMeshHelper().isLoop(this.longestChain.getFirst());
    }
}
