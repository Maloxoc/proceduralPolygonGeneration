package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.Set;

/**
 * Tileset Entity
 */
@Entity
@Getter
@Setter
public class Tileset {
    @Id
    @GeneratedValue
    private Long id;

    private String name;
    private boolean uniqueField;

    @OneToMany
    private Set<TileEntity> tiles;

    @OneToMany
    private Set<NeighbourEntity> neighbors;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Tileset tileset)) return false;
        return isUniqueField() == tileset.isUniqueField() && Objects.equals(getName(), tileset.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), isUniqueField());
    }
}
