package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.explicit.Tile;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Persisted Tile Entity
 */
@Entity
public class TileEntity extends Tile {
    @Id
    @Getter
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private long id;
}
