package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Neighbour Entity
 */
@Entity
@Getter
@Setter
public class NeighbourEntity {
    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private long id;

    private String name = "";
    private String parentName;

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<NeighbourEntity> neighbours = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof NeighbourEntity that)) return false;
        return Objects.equals(getName(), that.getName()) && Objects.equals(getParentName(), that.getParentName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getParentName());
    }
}
