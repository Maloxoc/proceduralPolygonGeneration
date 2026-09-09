package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.numberUtils.Rounder;

/**
 * Maintains a Bijective relationship between a Number-Value and an ID
 */
@PublicClass
public class NumberIdDictionary extends IdDictionary<Double>{
    private final Rounder rounder;

    @PublicMethod
    public NumberIdDictionary(IdGenerator generator) {
        this(generator, 4);
    }

    @PublicMethod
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
