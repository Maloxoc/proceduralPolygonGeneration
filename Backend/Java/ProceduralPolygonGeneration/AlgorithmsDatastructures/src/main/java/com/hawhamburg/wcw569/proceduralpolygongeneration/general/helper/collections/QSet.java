package com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections;

import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.ConcurrentWriteException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.StateChangeAbortedException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.NotNull;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;

/**
 * A set that preserves the original instance of each inserted element
 * and allows retrieval of that instance using an equal query object.
 *
 * <p>The set is not generally thread-safe. Write operations are guarded
 * by a fail-fast write gate: if a write operation is already in progress,
 * a concurrent write attempt throws {@link ConcurrentWriteException}
 * rather than waiting.</p>
 *
 * <p>The first write operation to successfully acquire the gate proceeds
 * normally. The gate is released when the operation completes, including
 * when it throws an exception.</p>
 *
 * <p>Concurrent reads are permitted, but behavior is unspecified if a read overlaps a write.
 * Elements must not be mutated in a way that changes their equals()/hashCode() contract
 * while stored in the set.
 * If such mutation occurs, {@link #rehash()} must be called before querying the set.</p>
 *
 * Does not allow null references to be stored.
 *
 * @param <T> the element type
 */
public class QSet <T> implements Set<T>, Serializable {
    private Map<T, T> queryableMap;         //should it be volatile (keyword)?
    private final AtomicBoolean writable;

    public QSet() {
        this.queryableMap = new HashMap<>();
        this.writable = new AtomicBoolean(true);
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
        Objects.requireNonNull(query);
        return this.safeWrite(() -> this._addOrGet(query));
    }

    private T _addOrGet(T query){
        T existing = this.queryableMap.get(query);
        if(existing != null){
            return existing;
        }

        this.queryableMap.put(query, query);
        return query;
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
    public @NotNull Iterator<T> iterator() {
        Iterator<T> delegate = this.queryableMap.keySet().iterator();

        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return delegate.hasNext();
            }

            @Override
            public T next() {
                return delegate.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Override
    public Object @NotNull [] toArray() {
        return this.queryableMap.keySet().toArray();
    }

    @Override
    public <T1> T1 @NotNull [] toArray(T1 @NotNull [] a) {
        return this.queryableMap.keySet().toArray(a);
    }

    @Override
    public void forEach(Consumer<? super T> action) {
        this.queryableMap.keySet().forEach(action);
    }

    @Override
    public <T1> T1[] toArray(@NotNull IntFunction<T1[]> generator) {
        return this.queryableMap.keySet().toArray(generator);
    }

    @Override
    public boolean add(T e) {
        return this.safeWrite(() -> _add(e));
    }

    /**
     * @see Set#add(Object)
     */
    private boolean _add(T t) {
        Objects.requireNonNull(t);
        return this.queryableMap.putIfAbsent(t, t) == null;
    }

    @Override
    public boolean remove(Object o) {
        return this.safeWrite(() -> _remove(o));
    }

    /**
     * @see Set#remove(Object)
     */
    private boolean _remove(Object o) {
        //noinspection SuspiciousMethodCalls
        return this.queryableMap.remove(o) != null;
    }

    @Override
    public boolean containsAll(@NotNull Collection<?> c) {
        return this.queryableMap.keySet().containsAll(c);
    }

    @Override
    public boolean addAll(@NotNull Collection<? extends T> c) {
        return this.safeWrite(() -> _addAll(c));
    }

    /**
     * @see Set#addAll(Collection)
     */
    private boolean _addAll(Collection<? extends T> c) {
        boolean modified = false;
        for (T t : c){
            if(_add(t)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean retainAll(@NotNull Collection<?> c) {
        return this.safeWrite(() -> this.queryableMap.keySet().retainAll(c));
    }

    @Override
    public boolean removeAll(@NotNull Collection<?> c) {
        return this.safeWrite(() -> this.queryableMap.keySet().removeAll(c));
    }

    @Override
    public void clear() {
        this.safeWrite(this::_clear);
    }

    /**
     * @see Set#clear()
     */
    private void _clear() {
        this.queryableMap.clear();
    }

    /**
     * Rehashes the entire Set
     */
    public void rehash(){
        this.safeWrite(this::_rehash);
    }

    /**
     * @see #rehash()
     */
    private void _rehash() {
        Map<T, T> newQueryableMap = new HashMap<>(this.queryableMap.size());

        for (T t : this.queryableMap.values()){
            newQueryableMap.put(t, t);
        }
        this.queryableMap = newQueryableMap;
    }

    /**
     * Begins a write block
     */
    private void beginWrite(){
        if(!this.writable.compareAndSet(true, false)){
            throw new ConcurrentWriteException("write already in progress");
        }
    }

    /**
     * ends a write block
     */
    private void endWrite(){
        this.writable.set(true);
    }

    /**
     * Encapsulates a method between {@link #beginWrite()} and {@link #endWrite()}, making it detect concurrent access
     * @param method the method to call
     * @return the result of the secured operation
     * @param <E> the expected output format
     */
    private <E> E safeWrite(Supplier<E> method) {
        beginWrite();
        try {
            return method.get();
        }
        catch (Exception e){
            throw new StateChangeAbortedException("An exception occurred while writing:", e);
        }
        finally {
            endWrite();
        }
    }

    private void safeWrite(Runnable action) {
        safeWrite(
                () -> {
                    action.run();
                    return null;
                }
                );
    }
}
