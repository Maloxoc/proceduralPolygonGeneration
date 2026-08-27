package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * Image Entity
 */
@Entity
@Getter
@Setter
public class Image {
    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private long id;

    @Column(unique = true)
    private String name;
    private String imagePath;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Image image)) return false;
        return Objects.equals(getName(), image.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getName());
    }
}
