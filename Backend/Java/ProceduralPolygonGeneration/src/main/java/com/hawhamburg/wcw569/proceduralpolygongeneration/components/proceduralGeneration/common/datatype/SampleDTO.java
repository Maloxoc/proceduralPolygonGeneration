package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.common.datatype;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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

    public SampleDTO() {
        this.name = "";
        this.sampleName = "";
        this.n = 0;
        this.size = 0;
        this.width = 0;
        this.height = 0;
        this.symmetry = 0;
        this.seed = -1;
        this.limit = 0;
        this.periodic = false;
        this.periodicInput = false;
        this.ground = false;
        this.blackBackground = false;
        this.modelType = "";
        this.heuristic = "";
    }

    public SampleDTO(Sample sample) {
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

        this.modelType = sample.getModelType().name().toLowerCase();
        this.heuristic = sample.getHeuristic().name().toLowerCase();
    }
}
