package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.dictionary;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.Rounder;

/**
 * Maintains a Bijective relationship between a Number-Value and an ID
 */
public class NumberIdDictionary extends IdDictionary<Double>{
    private final Rounder rounder;

    public NumberIdDictionary(IdGenerator generator) {
        this(generator, 4);
    }

    public NumberIdDictionary(IdGenerator generator, int decimalPrecision) {
        super(generator);
        this.rounder = Rounder.get(decimalPrecision);
    }

    /**
     * gets the ID of a value or generates a new value
     * @param value the value to consider
     * @return the ID of the value
     */
    @Override
    public long getId(Double value) {
       return super.getId(this.rounder.round(value));
    }


}
