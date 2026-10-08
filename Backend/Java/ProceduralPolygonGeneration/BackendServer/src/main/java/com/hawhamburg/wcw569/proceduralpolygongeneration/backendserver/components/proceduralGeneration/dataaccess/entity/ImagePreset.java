package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Image-Preset Entity
 */
@Entity
@Getter
@Setter
public class ImagePreset {
    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private long id;

    @Column(unique = true)
    private String name;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ImagePreset imagePreset)) return false;
        return getName().equals(imagePreset.getName());
    }

    @Override
    public int hashCode() {
        return getName().hashCode();
    }
}
