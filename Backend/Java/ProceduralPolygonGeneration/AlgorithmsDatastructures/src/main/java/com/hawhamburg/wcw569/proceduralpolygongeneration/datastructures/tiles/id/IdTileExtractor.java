package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Extracts a set of {@link IdTile}s from a 2D ID-Map
 */
public class IdTileExtractor {
    private final IdTileManager manager = new IdTileManager();
    private final Set<IdTile> idTiles = new HashSet<>();

    public IdTileExtractor(List<List<Long>> ids, boolean periodicInput) {
        extractTiles(ids, periodicInput);
    }

    /**
     * Extracts the tiles from a 2D ID-Map
     * @param ids the 2D Map of IDs
     * @param periodicInput is the input periodic (does it wrap around)?
     */
    private void extractTiles(List<List<Long>> ids, boolean periodicInput) {
        int xSize = ids.getFirst().size();
        int ySize = ids.size();

        for (int y = 0; y < ySize; y++) {
            for (int x = 0; x < xSize; x++) {
                long id = ids.get(y).get(x);
                this.getIdTiles().add(this.getManager().getOrCreateTile(id));


                int leftX = x - 1;
                int rightX = x + 1;
                int topY = y - 1;
                int bottomY = y + 1;

                if (periodicInput) {
                    if (leftX < 0) leftX = leftX + xSize;
                    rightX %= xSize;

                    if (topY < 0) topY = topY + ySize;
                    bottomY %= ySize;
                }

                if (leftX >= 0) this.getManager().addNeighbourTo(id, ids.get(y).get(leftX), IdTileManager.Direction.LEFT);
                if (rightX < xSize) this.getManager().addNeighbourTo(id, ids.get(y).get(rightX), IdTileManager.Direction.RIGHT);
                if (topY >= 0) this.getManager().addNeighbourTo(id, ids.get(topY).get(x), IdTileManager.Direction.UP);
                if (bottomY < ySize) this.getManager().addNeighbourTo(id, ids.get(bottomY).get(x), IdTileManager.Direction.DOWN);
            }
        }
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    @PublicMethodGetter
    public Set<IdTile> getIdTiles() {
        return idTiles;
    }

    @PublicMethodGetter
    public IdTileManager getManager() {
        return manager;
    }
}
