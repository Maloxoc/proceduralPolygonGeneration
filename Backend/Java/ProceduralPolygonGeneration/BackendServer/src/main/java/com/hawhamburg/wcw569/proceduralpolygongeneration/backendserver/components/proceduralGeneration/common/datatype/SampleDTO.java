package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.datatype;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.common.TypeConverter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.model.Model;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for WFC samples
 */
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
    private boolean deletable;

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
        this.deletable = false;
        this.modelType = "";
        this.heuristic = "";
    }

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
        this.deletable = sample.isDeletable();

        this.modelType = sample.getModelType().tagName().toLowerCase();
        this.heuristic = sample.getHeuristic().name().toLowerCase();
    }

    public SampleEntity toSampleEntity() {
        SampleEntity sampleEntity = new SampleEntity();
        sampleEntity.setName(this.getName());
        sampleEntity.setSampleName(this.getSampleName());
        sampleEntity.setN(this.getN());
        sampleEntity.setSize(this.getSize());
        sampleEntity.setHeight(this.getHeight());
        sampleEntity.setWidth(this.getWidth());
        sampleEntity.setSymmetry(this.getSymmetry());
        sampleEntity.setSeed(this.getSeed());
        sampleEntity.setSampleLimit(this.getLimit());
        sampleEntity.setPeriodic(this.isPeriodic());
        sampleEntity.setPeriodicInput(this.isPeriodicInput());
        sampleEntity.setGround(this.isGround());
        sampleEntity.setBlackBackground(this.isBlackBackground());
        sampleEntity.setDeletable(this.isDeletable());
        sampleEntity.setModelType(TypeConverter.convert(this.getModelType(), Model.Available.SIMPLE));
        sampleEntity.setHeuristic(TypeConverter.convert(this.getHeuristic(), Heuristic.ENTROPY));

        return sampleEntity;
    }
}
