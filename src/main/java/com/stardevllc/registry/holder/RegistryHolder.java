package com.stardevllc.registry.holder;

import com.stardevllc.registry.IRegistry;
import com.stardevllc.registry.result.SetResult;
import com.stardevllc.starlib.objects.Holder;
import com.stardevllc.starlib.objects.key.Key;
import com.stardevllc.starlib.tuple.pair.Pair;

import java.util.Objects;

/**
 * Represents a holder of an item in a Registry
 * @param <T> The Object Type
 */
public class RegistryHolder<T> implements Holder<Key, T>, Pair<Key, T> {
    protected final IRegistry<T> registry;
    protected final Key key;
    
    public RegistryHolder(IRegistry<T> registry, Key key) {
        this.registry = registry;
        this.key = key;
    }
    
    @Override
    public T value() {
        return registry.get(key);
    }
    
    @Override
    public boolean isPresent() {
        return registry.containsKey(key) && registry.get(key) != null;
    }
    
    @Override
    public Key getLeft() {
        return key;
    }
    
    @Override
    public T getRight() {
        return value();
    }
    
    @Override
    public T setValue(T value) {
        return switch (registry.set(key, value)) {
            case SetResult.AlreadyRegistered<T> ignored -> value;
            case SetResult.EventCancelled<T> ignored -> throw new UnsupportedOperationException();
            case SetResult.Frozen<T> ignored -> throw new UnsupportedOperationException();
            case SetResult.ReplaceNotAllowed<T> ignored -> throw new UnsupportedOperationException();
            case SetResult.Success<T> v -> v.holder().value();
        };
    }
    
    public IRegistry<T> registry() {
        return registry;
    }
    
    @Override
    public Key key() {
        return key;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (RegistryHolder) obj;
        return Objects.equals(this.registry, that.registry) &&
                Objects.equals(this.key, that.key);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(registry, key);
    }
    
    @Override
    public String toString() {
        return "RegistryHolder[" +
                "registry=" + registry + ", " +
                "key=" + key + ']';
    }
    
}
