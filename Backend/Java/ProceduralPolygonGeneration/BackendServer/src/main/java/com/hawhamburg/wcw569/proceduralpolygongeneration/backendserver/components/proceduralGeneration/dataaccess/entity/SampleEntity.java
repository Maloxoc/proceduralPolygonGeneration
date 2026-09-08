package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * Sample Entity. Closely related to {@link Sample}.
 * @implNote
 *  SampleEntity intentionally redeclares the fields inherited from Sample because
 *  normal inheritance is not possible due to limitations of JPA. Access to these
 *  logical properties must therefore go through getters/setters rather than direct
 *  field access, so that subclasses can provide their own backing fields.
 */
@Entity
@Getter
@Setter
public class SampleEntity extends Sample {

    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private Long id;

    private boolean deletable;

    /*
        ==========================================
        ====== Fields redefined from Sample ======
        ==========================================
    */
    private String name;
    private String sampleName;

    private int n;
    private int size;
    private int width;
    private int height;
    private int symmetry;
    private int seed;
    private int sampleLimit;

    private boolean periodic;
    private boolean periodicInput;
    private boolean ground;
    private boolean blackBackground;

    private Model.Available modelType;
    private Heuristic heuristic;

    /**
     * Creates a copy of this instance
     * @return an equal but not same instance
     */
    public SampleEntity copy(){
        SampleEntity copy = new SampleEntity();
        copy.copyValues(this);
        return copy;
    }
}
