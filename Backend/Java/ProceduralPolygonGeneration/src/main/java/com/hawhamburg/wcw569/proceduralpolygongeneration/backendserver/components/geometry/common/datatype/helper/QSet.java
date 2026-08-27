package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper;

import org.jspecify.annotations.NonNull;

import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntFunction;

/**
 * Queryable Hashset, can retrieve Instances.
 * @param <T> the Type of the Elements in the Set
 */
public class QSet <T> implements Set<T>, Serializable {
    private final Map<T, T> queryableMap;

    public QSet() {
        this.queryableMap = new HashMap<>();
    }

    /**
     * Returns the instance of an Object that was inserted into the map
     * @param query an instance of the same type that is equal to the searched instance
     * @return the instance that was inserted into the set or null, if no are available
     */
    public T get(T query){
        return this.queryableMap.get(query);
    }

    /**
     * Adds a new instance to the set or returns an already present instance
     * @param query the object to add
     * @return the instance or an instance already present in the set
     */
    public T addOrGet(T query){
        this.add(query);
        return this.get(query);
    }

    @Override
    public int size() {
        return this.queryableMap.size();
    }

    @Override
    public boolean isEmpty() {
        return this.queryableMap.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        // Method is handled by the Map itself, no suspicious calling here
        //noinspection SuspiciousMethodCalls
        return this.queryableMap.containsKey(o);
    }

    @Override
    @NonNull
    public Iterator<T> iterator() {
        return this.queryableMap.keySet().iterator();
    }

    @Override
    public Object @NonNull [] toArray() {
        return this.queryableMap.keySet().toArray();
    }

    @Override
    public <T1> T1 @NonNull [] toArray(T1 @NonNull [] a) {
        return this.queryableMap.keySet().toArray(a);
    }

    @Override
    public void forEach(Consumer<? super T> action) {
        this.queryableMap.keySet().forEach(action);
    }

    @Override
    public <T1> T1[] toArray(@NonNull IntFunction<T1[]> generator) {
        return this.queryableMap.keySet().toArray(generator);
    }

    @Override
    public boolean add(T t) {
        return this.queryableMap.putIfAbsent(t, t) == null;
    }

    @Override
    public boolean remove(Object o) {
        return this.queryableMap.remove(o) != null;
    }

    @Override
    public boolean containsAll(@NonNull Collection<?> c) {
        return this.queryableMap.keySet().containsAll(c);
    }

    @Override
    public boolean addAll(Collection<? extends T> c) {
        boolean modified = false;
        for (T t : c){
            if(add(t)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean retainAll(@NonNull Collection<?> c) {
        return this.queryableMap.keySet().retainAll(c);
    }

    @Override
    public boolean removeAll(@NonNull Collection<?> c) {
        return this.queryableMap.keySet().removeAll(c);
    }

    @Override
    public void clear() {
        this.queryableMap.clear();
    }
}
