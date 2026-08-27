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
@Getter
@Setter
public class TileEntity {
    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private long id;

    private String tileName;
    private Symmetry symmetry;
    private boolean uniqueField;
    private double weight;

    private String parentName;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TileEntity that)) return false;
        return isUniqueField() == that.isUniqueField() &&
                Double.compare(getWeight(), that.getWeight()) == 0 &&
                Objects.equals(getTileName(), that.getTileName()) &&
                getSymmetry() == that.getSymmetry() &&
                Objects.equals(getParentName(), that.getParentName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                getTileName(),
                getSymmetry(),
                isUniqueField(),
                getWeight(),
                getParentName());
    }
}
