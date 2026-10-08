package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for WFC samples
 */
@Getter
@Setter
@NoArgsConstructor      //needed for Spring
public class SampleDTO {
    private String name;
    private String sampleName;

    private int n;
    private int size;
    private int width;
    private int height;
    private int symmetry;
    private int seed;
    private int limit;

    private boolean periodic;
    private boolean periodicInput;
    private boolean ground;
    private boolean blackBackground;

    private String modelType;
    private String heuristic;

    public SampleDTO(SampleEntity sample) {
        this.name = sample.getName();
        this.sampleName = sample.getSampleName();
        this.n = sample.getN();
        this.size = sample.getSize();
        this.width = sample.getWidth();
        this.height = sample.getHeight();
        this.symmetry = sample.getSymmetry();
        this.seed = sample.getSeed();
        this.limit = sample.getSampleLimit();
        this.periodic = sample.isPeriodic();
        this.periodicInput = sample.isPeriodicInput();
        this.ground = sample.isGround();
        this.blackBackground = sample.isBlackBackground();

        this.modelType = sample.getModelType().tagName().toLowerCase();
        this.heuristic = sample.getHeuristic().name().toLowerCase();
    }
}
