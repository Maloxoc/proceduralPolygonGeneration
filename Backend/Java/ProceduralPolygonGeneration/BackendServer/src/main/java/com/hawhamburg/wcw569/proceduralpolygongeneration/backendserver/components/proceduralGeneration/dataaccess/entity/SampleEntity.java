package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.data.Sample;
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
public class SampleEntity extends Sample {

    @Id
    @Getter
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private Long id;
}
