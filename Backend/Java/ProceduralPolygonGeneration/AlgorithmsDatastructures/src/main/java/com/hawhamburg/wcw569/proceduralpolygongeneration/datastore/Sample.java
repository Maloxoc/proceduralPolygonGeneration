package com.hawhamburg.wcw569.proceduralpolygongeneration.datastore;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Model;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodGetter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethodSetter;

import java.util.Objects;

/**
 * Sample Entity
 */
@PublicClass
public class Sample {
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

    /**
     * Fills this instance with the values of another sample
     * effectively creating a copy.
     * Implemented like this due to potential subclasses.
     */
    @PublicMethod
    public void copyValues(Sample other) {
        Sample sample = this;
        sample.setName(other.getName());
        sample.setSampleName(other.getSampleName());

        sample.setN(other.getN());
        sample.setSize(other.getSize());
        sample.setWidth(other.getWidth());
        sample.setHeight(other.getHeight());
        sample.setSymmetry(other.getSymmetry());
        sample.setSeed(other.getSeed());
        sample.setSampleLimit(other.getSampleLimit());

        sample.setPeriodic(other.isPeriodic());
        sample.setPeriodicInput(other.isPeriodicInput());
        sample.setGround(other.isGround());
        sample.setBlackBackground(other.isBlackBackground());
        sample.setDeletable(other.isDeletable());

        sample.setModelType(other.getModelType());
        sample.setHeuristic(other.getHeuristic());
    }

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
                isDeletable() == sample.isDeletable() &&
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

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */


    @PublicMethodGetter
    public String getName() {
        return name;
    }

    @PublicMethodSetter
    public void setName(String name) {
        this.name = name;
    }

    @PublicMethodGetter
    public String getSampleName() {
        return sampleName;
    }

    @PublicMethodSetter
    public void setSampleName(String sampleName) {
        this.sampleName = sampleName;
    }

    @PublicMethodGetter
    public int getN() {
        return n;
    }

    @PublicMethodSetter
    public void setN(int n) {
        this.n = n;
    }

    @PublicMethodGetter
    public int getSize() {
        return size;
    }

    @PublicMethodSetter
    public void setSize(int size) {
        this.size = size;
    }

    @PublicMethodGetter
    public int getWidth() {
        return width;
    }

    @PublicMethodSetter
    public void setWidth(int width) {
        this.width = width;
    }

    @PublicMethodGetter
    public int getHeight() {
        return height;
    }

    @PublicMethodSetter
    public void setHeight(int height) {
        this.height = height;
    }

    @PublicMethodGetter
    public int getSymmetry() {
        return symmetry;
    }

    @PublicMethodSetter
    public void setSymmetry(int symmetry) {
        this.symmetry = symmetry;
    }

    @PublicMethodGetter
    public int getSeed() {
        return seed;
    }

    @PublicMethodSetter
    public void setSeed(int seed) {
        this.seed = seed;
    }

    @PublicMethodGetter
    public int getSampleLimit() {
        return sampleLimit;
    }

    @PublicMethodSetter
    public void setSampleLimit(int sampleLimit) {
        this.sampleLimit = sampleLimit;
    }

    @PublicMethodGetter
    public boolean isPeriodic() {
        return periodic;
    }

    @PublicMethodSetter
    public void setPeriodic(boolean periodic) {
        this.periodic = periodic;
    }

    @PublicMethodGetter
    public boolean isPeriodicInput() {
        return periodicInput;
    }

    @PublicMethodSetter
    public void setPeriodicInput(boolean periodicInput) {
        this.periodicInput = periodicInput;
    }

    @PublicMethodGetter
    public boolean isGround() {
        return ground;
    }

    @PublicMethodSetter
    public void setGround(boolean ground) {
        this.ground = ground;
    }

    @PublicMethodGetter
    public boolean isBlackBackground() {
        return blackBackground;
    }

    @PublicMethodSetter
    public void setBlackBackground(boolean blackBackground) {
        this.blackBackground = blackBackground;
    }

    @PublicMethodGetter
    public boolean isDeletable() {
        return deletable;
    }

    @PublicMethodSetter
    public void setDeletable(boolean deletable) {
        this.deletable = deletable;
    }

    @PublicMethodGetter
    public Model.Available getModelType() {
        return modelType;
    }

    @PublicMethodSetter
    public void setModelType(Model.Available modelType) {
        this.modelType = modelType;
    }

    @PublicMethodGetter
    public Heuristic getHeuristic() {
        return heuristic;
    }

    @PublicMethodSetter
    public void setHeuristic(Heuristic heuristic) {
        this.heuristic = heuristic;
    }
}
