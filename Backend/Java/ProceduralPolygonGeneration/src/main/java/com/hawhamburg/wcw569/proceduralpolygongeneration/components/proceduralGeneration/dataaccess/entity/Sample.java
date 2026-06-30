package com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.logic.wfc.model.Model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Sample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    private Model.Available modelType;
    private Heuristic heuristic;
}
