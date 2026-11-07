package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.backtracking;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.direction.DirectionOrientedTile;

import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Tiles that must not be chosen again for (tile, direction) decision
 */
public record Rejections(Set<DirectionOrientedTile> instances,
                  Set<DirectionOrientedTile> prototypes){

    /**
     * Empty Rejections
     */
    public static Rejections none() {
        return new Rejections(Collections.newSetFromMap(new IdentityHashMap<>()), new HashSet<>());
    }

    /**
     * Adds a new banned tile
     * @param other the tile to ban
     * @param created is it a newly created tile?
     * @return the new ban-list
     */
    public Rejections with(DirectionOrientedTile other, boolean created) {
        Set<DirectionOrientedTile> inst = Collections.newSetFromMap(new IdentityHashMap<>());
        inst.addAll(instances);
        Set<DirectionOrientedTile> prot = new HashSet<>(prototypes);
        if (created) prot.add(other);
        else inst.add(other);
        return new Rejections(inst, prot);
    }
}