package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Model;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * Sample Entity
 */
@Entity
@Getter
@Setter
public class Sample {

    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue
    private Long id;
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
    private boolean deletable;

    private Model.Available modelType;
    private Heuristic heuristic;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Sample sample)) return false;
        return getN() == sample.getN() &&
                getSize() == sample.getSize() &&
                getWidth() == sample.getWidth() &&
                getHeight() == sample.getHeight() &&
                getSymmetry() == sample.getSymmetry() &&
                getSeed() == sample.getSeed() &&
                getSampleLimit() == sample.getSampleLimit() &&
                isPeriodic() == sample.isPeriodic() &&
                isPeriodicInput() == sample.isPeriodicInput() &&
                isGround() == sample.isGround() &&
                isBlackBackground() == sample.isBlackBackground() &&
                Objects.equals(getName(), sample.getName()) &&
                Objects.equals(getSampleName(), sample.getSampleName()) &&
                getModelType() == sample.getModelType() &&
                getHeuristic() == sample.getHeuristic();
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                getName(),
                getSampleName(),
                getN(),
                getSize(),
                getWidth(),
                getHeight(),
                getSymmetry(),
                getSeed(),
                getSampleLimit(),
                isPeriodic(),
                isPeriodicInput(),
                isGround(),
                isBlackBackground(),
                getModelType(),
                getHeuristic());
    }
}
