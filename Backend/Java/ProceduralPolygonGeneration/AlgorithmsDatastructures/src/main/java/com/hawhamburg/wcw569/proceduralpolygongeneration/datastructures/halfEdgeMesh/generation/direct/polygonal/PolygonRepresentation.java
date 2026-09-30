package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.polygonal;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.direct.DirectHalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileExtractor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.conversion.NumberMapConverter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.util.List;
import java.util.Set;

/**
 * Base class used to represent Polygons for use in the simpletiled WFC Model. Transforms a {@link HalfEdgeMesh} into a
 * representation the simpletiled Model can work with.
 * <p>
 * Single Polygons can be considered a row in a 2D Array
 */
@TypeHierarchy("polygon")
abstract class PolygonRepresentation extends DirectHalfEdgeMeshGenerator<List<Long>> {
    PolygonRepresentation(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected Set<IdTile> extractRepresentation(Generation generation){
        IdTileExtractor extractor = new IdTileExtractor(this.getDirectRepresentation(), true);
        return extractor.getIdTiles();
    }

    @Override
    protected abstract void encode(HalfEdgeMesh mesh);

    @Override
    public abstract HalfEdgeMesh decode(List<List<Long>> representation);

    @Override
    protected GenerationResult buildMesh(List<List<Integer>> generatedOutput){
        List<List<Long>> converted = NumberMapConverter.convertToLong(generatedOutput);
        return GenerationResult.success(decode(converted));
    }
}
