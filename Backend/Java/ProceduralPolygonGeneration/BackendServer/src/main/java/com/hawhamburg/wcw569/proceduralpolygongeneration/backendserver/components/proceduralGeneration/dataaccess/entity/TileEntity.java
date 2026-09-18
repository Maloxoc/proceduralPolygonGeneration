package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Tile;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Persisted Tile Entity. Closely related to {@link Tile}.
 * @implNote
 *  TileEntity intentionally redeclares the fields inherited from Tile because
 *  normal inheritance is not possible due to limitations of JPA. Access to these
 *  logical properties must therefore go through getters/setters rather than direct
 *  field access, so that subclasses can provide their own backing fields.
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
