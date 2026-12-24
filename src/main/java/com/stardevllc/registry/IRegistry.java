package com.stardevllc.registry;

import com.stardevllc.registry.event.*;
import com.stardevllc.registry.event.EventListener;
import com.stardevllc.registry.holder.DeferredHolder;
import com.stardevllc.registry.holder.RegistryHolder;
import com.stardevllc.registry.result.*;
import com.stardevllc.starlib.event.EventDispatcher;
import com.stardevllc.starlib.objects.Nameable;
import com.stardevllc.starlib.objects.key.*;
import com.stardevllc.starlib.objects.key.impl.StringKey;

import java.util.*;
import java.util.function.*;

public interface IRegistry<V> extends Iterable<V>, Nameable, Keyable, Function<Key, V> {
    
    Function<String, String> KEY_NORMALIZER = s -> s.replace(" ", "_").replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
    
    V get(Key key);
    
    default V get(String key) {
        return get(createKey(key));
    }
    
    default List<V> getPartial(String searchTerm) {
        searchTerm = searchTerm.toLowerCase();
        List<V> results = new ArrayList<>();
        
        for (Key key : keySet()) {
            if (key.toString().toLowerCase().contains(searchTerm)) {
                results.add(get(key));
            }
        }
        
        return results;
    }
    
    default EventDispatcher getDispatcher() {
        return EventDispatcher.NOOP;
    }
    
    default <E extends RegistryEvent<V>> void addListener(Class<E> type, EventListener<V, E> listener) {
        getDispatcher().addListener(listener);
    }
    
    RegisterResult<V> register(Key key, V object);
    
    default RegisterResult<V> register(String key, V object) {
        return register(createKey(key, object), object);
    }
    
    RegisterResult<V> register(DeferredHolder<V> holder);
    
    default void addRegisterListener(EventListener<V, RegisterEvent<V>> listener) {
        getDispatcher().addListener(listener);
    }
    
    default void addSetListener(EventListener<V, SetEvent<V>> listener) {
        getDispatcher().addListener(listener);
    }
    
    SetResult<V> set(Key key, V object);
    
    int size();
    
    default Key getFullyQualifiedKey() {
        if (getParent() == null) {
            return getKey();
        }
        
        return Keys.of(getParent().getFullyQualifiedKey(), IRegistry.separator(), getKey());
    }
    
    default boolean isFrozen() {
        return false;
    }
    
    default <CV extends V> IRegistry<CV> createChild(Key key, String name) {
        throw new UnsupportedOperationException();
    }
    
    default <CV extends V> IRegistry<CV> createChild(String name) {
        return createChild(createKey(name), name);
    }
    
    default IRegistry<? super V> getParent() {
        return null;
    }
    
    default FreezeResult<V> freeze() {
        return new FreezeResult.Unsupported<>(this);
    }
    
    default void addFreezeListener(EventListener<V, FreezeEvent<V>> listener) {
        getDispatcher().addListener(listener);
    }
    
    default UnfreezeResult<V> unfreeze() {
        return new UnfreezeResult.Unsupported<>(this);
    }
    
    default void addUnfreezeListener(EventListener<V, UnfreezeEvent<V>> listener) {
        getDispatcher().addListener(listener);
    }
    
    default UnregisterResult<V> unregister(Key key) {
        return new UnregisterResult.Unsupported<>(this, key, get(key));
    }
    
    default UnregisterResult<V> unregister(String key) {
        return unregister(createKey(key));
    }
    
    default void addUnregisterListener(EventListener<V, UnregisterEvent<V>> listener) {
        getDispatcher().addListener(listener);
    }
    
    default boolean isEmpty() {
        return size() == 0;
    }
    
    default boolean isNotEmpty() {
        return size() > 0;
    }
    
    default IRegister<V> createRegister(Key key, String name, RegisterFlag... flags) {
        throw new UnsupportedOperationException();
    }
    
    default IRegister<V> createRegister(Key key, RegisterFlag... flags) {
        return createRegister(key, "", flags);
    }
    
    default IRegister<V> createRegister(String key, String name, RegisterFlag... flags) {
        return createRegister(createKey(key), name, flags);
    }
    
    default IRegister<V> createRegister(String name, RegisterFlag... flags) {
        return createRegister(createKey(name), name, flags);    
    }
    
    default IRegister<V> createRegister(RegisterFlag... flags) {
        return createRegister(Key.EMPTY, "", flags);
    }
    
    default IDeferredRegister<V> createDeferredRegister(Key key, String name, RegisterFlag... flags) {
        throw new UnsupportedOperationException();
    }
    
    default IDeferredRegister<V> createDeferredRegister(Key key, RegisterFlag... flags) {
        return createDeferredRegister(key, "", flags);
    }
    
    default IDeferredRegister<V> createDeferredRegister(String key, String name, RegisterFlag... flags) {
        return createDeferredRegister(createKey(key), name, flags);
    }
    
    default IDeferredRegister<V> createDeferredRegister(String name, RegisterFlag... flags) {
        return createDeferredRegister(createKey(name), name, flags);
    }
    
    default IDeferredRegister<V> createDeferredRegister(RegisterFlag... flags) {
        return createDeferredRegister(Key.EMPTY, "", flags);
    }
    
    Set<Map.Entry<Key, V>> entrySet();
    
    Set<RegistryHolder<V>> holderSet();
    
    Set<RegistryFlag> getFlags();
    
    boolean hasFlag(RegistryFlag flag);
    
    /**
     * Creates a key giving a String input. Used for the String convenience methods, The value is provided if needed
     *
     * @param k     The raw key providedd
     * @param value The value being registered
     * @return The key
     */
    default Key createKey(String k, V value) {
        return new StringKey(KEY_NORMALIZER.apply(k));
    }
    
    /**
     * Creates a key given a String input
     *
     * @param k The raw key
     * @return The key instance
     */
    default Key createKey(String k) {
        return new StringKey(KEY_NORMALIZER.apply(k));
    }
    
    boolean containsKey(Key key);
    
    boolean containsValue(V value);
    
    void forEach(BiConsumer<Key, V> consumer);
    
    void forEachKey(Consumer<Key> consumer);
    
    void forEachValue(Consumer<V> consumer);
    
    void forEachEntry(Consumer<Map.Entry<Key, V>> consumer);
    
    Set<Key> keySet();    
    
    Collection<V> values();
    
    @Override
    default V apply(Key key) {
        return get(key);
    }
    
    @Override
    default String getName() {
        return "";
    }
    
    @Override
    default Key getKey() {
        return StringKey.EMPTY;
    }
    
    static char separator() {
        return '/';
    }
}