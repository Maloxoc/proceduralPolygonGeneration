package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.explicit.Tile;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Persisted Tile Entity. Closely related to {@link Tile}.
 * Normal inheritance not possible due to limitations of JPA.
 */
@Entity
@Getter
@Setter
public class TileEntity extends Tile {
    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private long id;

    /*
        ==========================================
        ======= Fields redefined from Tile =======
        ==========================================
    */
    private String tileName;
    private Symmetry symmetry;
    private boolean uniqueField;
    private double weight;

    /**
     * Used to determine the name of a tileset this tile belongs to.
     * Multiple Tilesets can have tiles with the same name, but their
     * own name differs
     */
    private String parentName;
}
