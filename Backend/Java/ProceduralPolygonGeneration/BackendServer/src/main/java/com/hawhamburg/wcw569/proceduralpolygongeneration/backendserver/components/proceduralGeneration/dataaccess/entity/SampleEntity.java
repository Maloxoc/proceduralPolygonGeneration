package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Sample Entity
 */
@Entity
@Getter
@Setter
public class SampleEntity extends Sample{

    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private Long id;
}
