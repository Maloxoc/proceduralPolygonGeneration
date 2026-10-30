package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.NotNull;

import java.util.Map;
import java.util.TreeMap;

/**
 * A circular {@link TreeMap}. Values can be thought of to be are arranged on the perimeter of a circle. In practice,
 * this means if a treeMap would return null for lower, the biggest value will be returned and vice versa.
 * @param <K> the key type
 * @param <V> the value type
 */
public class CircularTreeMap<K, V> extends TreeMap<K, V> {
    public CircularTreeMap() {
        super();
    }

    @Override
    public K lowerKey(@NotNull K key) {
        if (this.size() == 0) return null;
        K lowerKey = super.lowerKey(key);
        if (lowerKey == null) lowerKey = this.lastKey();
        return lowerKey;
    }

    @Override
    public K floorKey(@NotNull K key) {
        if (this.size() == 0) return null;
        K floorKey = super.floorKey(key);
        if (floorKey == null) floorKey = this.lastKey();
        return floorKey;
    }

    @Override
    public K higherKey(@NotNull K key) {
        if (this.size() == 0) return null;
        K higherKey = super.higherKey(key);
        if (higherKey == null) higherKey = this.firstKey();
        return higherKey;
    }

    @Override
    public K ceilingKey(@NotNull K key) {
        if (this.size() == 0) return null;
        K ceilingKey = super.ceilingKey(key);
        if (ceilingKey == null) ceilingKey = this.firstKey();
        return ceilingKey;
    }

    @Override
    public Map.Entry<K, V> lowerEntry(@NotNull K key) {
        if (this.size() == 0) return null;
        Map.Entry<K, V> lowerEntry = super.lowerEntry(key);
        if (lowerEntry == null) lowerEntry = this.lastEntry();
        return lowerEntry;
    }

    @Override
    public Map.Entry<K, V> floorEntry(@NotNull K key) {
        if (this.size() == 0) return null;
        Map.Entry<K, V> floorEntry = super.floorEntry(key);
        if (floorEntry == null) floorEntry = this.lastEntry();
        return floorEntry;
    }

    @Override
    public Map.Entry<K, V> ceilingEntry(@NotNull K key) {
        if (this.size() == 0) return null;
        Map.Entry<K, V> ceilingEntry = super.ceilingEntry(key);
        if (ceilingEntry == null) ceilingEntry = this.firstEntry();
        return ceilingEntry;
    }

    @Override
    public Map.Entry<K, V> higherEntry(@NotNull K key) {
        if (this.size() == 0) return null;
        Map.Entry<K, V> higherEntry = super.higherEntry(key);
        if (higherEntry == null) higherEntry = this.firstEntry();
        return higherEntry;
    }
}
