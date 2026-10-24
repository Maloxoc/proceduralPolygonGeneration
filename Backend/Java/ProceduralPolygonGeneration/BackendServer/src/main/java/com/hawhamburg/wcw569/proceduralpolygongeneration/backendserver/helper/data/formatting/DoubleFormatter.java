package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.formatting;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Used to round doubles and floats
 */
public class DoubleFormatter implements FieldFormatter{
    private final static DecimalFormat f = new DecimalFormat("#.##", new DecimalFormatSymbols(Locale.GERMAN));

    static {
        f.setRoundingMode(RoundingMode.HALF_UP);
    }

    @Override
    public String format(Object value) {
        if (value instanceof Number n){
            return f.format(n);
        } else throw new IllegalArgumentException("value is not a number");
    }
}
