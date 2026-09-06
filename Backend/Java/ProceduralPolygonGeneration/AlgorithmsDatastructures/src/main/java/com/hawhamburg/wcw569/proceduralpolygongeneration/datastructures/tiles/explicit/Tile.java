package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.explicit;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.annotations.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.annotations.PublicMethodGetter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.annotations.PublicMethodSetter;

import java.util.Objects;

/**
 * Represents an explicit Tile defined by sample data
 */
@PublicClass
public class Tile {

    private String tileName;
    private Symmetry symmetry;
    private boolean uniqueField;
    private double weight;

    /**
     * Used to determine the name of a tileset this tile belongs to.
     * Multiple Tilesets can have tiles with the same name, but their
     * own name differs
     */
    private String parentName;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Tile that)) return false;
        return isUniqueField() == that.isUniqueField() &&
                Double.compare(getWeight(), that.getWeight()) == 0 &&
                Objects.equals(getTileName(), that.getTileName()) &&
                getSymmetry() == that.getSymmetry() &&
                Objects.equals(getParentName(), that.getParentName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                getTileName(),
                getSymmetry(),
                isUniqueField(),
                getWeight(),
                getParentName());
    }

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@ GETTER + SETTER @@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    @PublicMethodGetter
    public String getTileName() {
        return tileName;
    }

    @PublicMethodSetter
    public void setTileName(String tileName) {
        this.tileName = tileName;
    }

    @PublicMethodGetter
    public Symmetry getSymmetry() {
        return symmetry;
    }

    @PublicMethodSetter
    public void setSymmetry(Symmetry symmetry) {
        this.symmetry = symmetry;
    }

    @PublicMethodGetter
    public boolean isUniqueField() {
        return uniqueField;
    }

    @PublicMethodSetter
    public void setUniqueField(boolean uniqueField) {
        this.uniqueField = uniqueField;
    }

    @PublicMethodGetter
    public double getWeight() {
        return weight;
    }

    @PublicMethodSetter
    public void setWeight(double weight) {
        this.weight = weight;
    }

    @PublicMethodGetter
    public String getParentName() {
        return parentName;
    }

    @PublicMethodSetter
    public void setParentName(String parentName) {
        this.parentName = parentName;
    }
}
