package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * Persisted Tile Entity
 */
@Entity
public class TileEntity {
    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private long id;
}
