package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.common.datatype.helper;

import java.text.DecimalFormat;

/**
 * Utility class to keep track of timed entries
 */
public class TimeSum {
    private final String description;
    private long timeSum = 0;
    private long entryCount = 0;

    private long minEntry = Long.MAX_VALUE;
    private long maxEntry = Long.MIN_VALUE;

    private static final DecimalFormat TIME_FORMAT = new DecimalFormat("#.####");

    public TimeSum(String description) {
        this.description = description;
    }

    /**
     * adds another time (in ms) to the instance
     * @param time the time to add
     */
    public void addTime(long time) {
        this.timeSum += time;
        this.entryCount++;

        this.minEntry = Math.min(this.minEntry, time);
        this.maxEntry = Math.max(this.maxEntry, time);
    }

    @Override
    public String toString() {
        double avgTime = (double) timeSum / entryCount;
        return String.format("avg. for %s: %sms (%sms - %sms)", this.description, TIME_FORMAT.format(avgTime), TIME_FORMAT.format(minEntry), TIME_FORMAT.format(maxEntry));
    }
}
