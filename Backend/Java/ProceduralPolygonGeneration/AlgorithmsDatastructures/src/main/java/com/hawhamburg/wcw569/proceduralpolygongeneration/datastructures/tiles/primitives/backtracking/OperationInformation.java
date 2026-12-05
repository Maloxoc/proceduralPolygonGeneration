package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.primitives.backtracking;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.primitives.Primitive;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.primitives.PrimitiveManager;

/**
 * Represents an operation performed by {@link PrimitiveManager}
 * @param tile the tile that was observed
 * @param direction the direction in which the tile was observed
 * @param tileIndex position in openReference[direction], for exact restore
 * @param other the tile discovered as neighbor of {@link #tile}
 * @param oppositeDirection the direction in which {@link #other} was connected
 * @param otherIndex see {@link #tileIndex}. -1 if other was newly created
 * @param otherCreated was {@link #other} newly created?
 * @param rejections bans that were active when this choice was made
 */
public record OperationInformation(
        Primitive tile,
        double direction,
        int tileIndex,
        Primitive other,
        double oppositeDirection,
        int otherIndex,
        boolean otherCreated,
        Rejections rejections
) {}
