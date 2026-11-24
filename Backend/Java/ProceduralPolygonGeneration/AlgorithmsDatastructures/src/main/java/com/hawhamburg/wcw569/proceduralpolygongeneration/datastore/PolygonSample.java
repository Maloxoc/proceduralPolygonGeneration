package com.hawhamburg.wcw569.proceduralpolygongeneration.datastore;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;

/**
 * Samples for generating polygonal shapes
 */
public class PolygonSample {
    private String sampleName;
    private int seed;
    private int sampleLimit;
    private Heuristic heuristic;

    private int width;
    private boolean periodic;

    private int i;
    private int j;
    private double closurePriority;
    private double clusterThreshold;

    public PolygonSample copy(){
        PolygonSample sample = new PolygonSample();
        sample.sampleName = this.getSampleName();
        sample.sampleLimit = this.getSampleLimit();
        sample.width = this.getWidth();
        sample.i = this.getI();
        sample.j = this.getJ();
        sample.closurePriority = this.getClosurePriority();
        sample.heuristic = this.getHeuristic();
        sample.seed = this.getSeed();
        sample.periodic = this.isPeriodic();
        return sample;
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    public String getSampleName() {
        return sampleName;
    }

    public void setSampleName(String sampleName) {
        this.sampleName = sampleName;
    }

    public int getSeed() {
        return seed;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }

    public Heuristic getHeuristic() {
        return heuristic;
    }

    public void setHeuristic(Heuristic heuristic) {
        this.heuristic = heuristic;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getSampleLimit() {
        return sampleLimit;
    }

    public void setSampleLimit(int sampleLimit) {
        this.sampleLimit = sampleLimit;
    }

    public int getI() {
        return i;
    }

    public void setI(int i) {
        this.i = i;
    }

    public int getJ() {
        return j;
    }

    public void setJ(int j) {
        this.j = j;
    }

    public double getClosurePriority() {
        return closurePriority;
    }

    public void setClosurePriority(double closurePriority) {
        this.closurePriority = closurePriority;
    }

    public boolean isPeriodic() {
        return periodic;
    }

    public void setPeriodic(boolean periodic) {
        this.periodic = periodic;
    }
}
