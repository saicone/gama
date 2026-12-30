/*
 * MIT License.
 *
 * Copyright (c) 2026 Rubenicos
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.saicone.gama.ref;

import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A reference to an object that is identified by a key and resolved on demand.<br>
 * The referenced object is not cached by this class: every call to {@link #get()}
 * delegates to the underlying supplier or function.<br>
 * Equality and hash code are based only on the key, while the natural ordering is
 * based on the referenced objects. Therefore, the natural ordering of this class
 * is inconsistent with {@link #equals(Object)}.<br>
 * References can optionally be pooled by type and key. The pool is not thread-safe,
 * and its entries are never removed.
 *
 * @author Rubenicos
 *
 * @param <T> the type of the referenced object
 */
public abstract class ObjectReference<T> implements Supplier<T>, Comparable<ObjectReference<T>> {

    private static final Object EMPTY_KEY = new Object();
    private static final ObjectReference<?> EMPTY = new ObjectReference<Object>(EMPTY_KEY) {
        @Override
        public Object get() {
            return null;
        }
    };
    private static final Map<Class<?>, Map<Object, Object>> POOL = new ConcurrentHashMap<>();

    /**
     * Returns the shared empty reference, whose {@link #get()} method always returns {@code null}.
     *
     * @return the empty reference
     * @param <T> the type of the referenced object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public static <T> ObjectReference<T> empty() {
        return (ObjectReference<T>) EMPTY;
    }

    /**
     * Returns the pool of references for the given type, creating it if it does not exist.
     *
     * @param type the type of the referenced objects
     * @return     the mutable map of pooled references, indexed by key
     */
    @NotNull
    private static Map<Object, Object> pool(@NotNull Class<?> type) {
        return POOL.computeIfAbsent(type, k -> new ConcurrentHashMap<>());
    }

    /**
     * Returns the pooled reference for the given type and key, creating it
     * from the supplier if it does not exist.<br>
     * If a reference is already pooled for this type and key, it is returned
     * and the given supplier is ignored.
     *
     * @param type     the type of the referenced object, used to select the pool
     * @param key      the key that identifies the reference within the pool
     * @param supplier the supplier invoked on every call to {@link #get()}
     * @return         the pooled reference
     * @param <T> the type of the referenced object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public static <T> ObjectReference<T> of(@NotNull Class<T> type, @NotNull Object key, @NotNull Supplier<T> supplier) {
        Object reference = pool(type).computeIfAbsent(key, k -> new ObjectReference<T>(k) {
            @Override
            public T get() {
                return supplier.get();
            }
        });
        return (ObjectReference<T>) reference;
    }

    /**
     * Returns the pooled reference for the given type and key, creating it
     * from the function if it does not exist.<br>
     * If a reference is already pooled for this type and key, it is returned
     * and the given function is ignored.
     *
     * @param type     the type of the referenced object, used to select the pool
     * @param key      the key that identifies the reference, also passed to the function
     * @param supplier the function applied to the key on every call to {@link #get()}
     * @return         the pooled reference
     * @param <K> the type of the key
     * @param <V> the type of the referenced object
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public static <K, V> ObjectReference<V> of(@NotNull Class<V> type, @NotNull K key, @NotNull Function<K, V> supplier) {
        Object reference = pool(type).computeIfAbsent(key, k -> new ObjectReference<V>(key) {
            @Override
            public V get() {
                return supplier.apply(key);
            }
        });
        return (ObjectReference<V>) reference;
    }

    /**
     * Creates a new, non-pooled reference backed by the given supplier.
     *
     * @param key      the key that identifies the reference
     * @param supplier the supplier invoked on every call to {@link #get()}
     * @return         a new reference
     * @param <T> the type of the referenced object
     */
    @NotNull
    public static <T> ObjectReference<T> of(@NotNull Object key, @NotNull Supplier<T> supplier) {
        return new ObjectReference<T>(key) {
            @Override
            public T get() {
                return supplier.get();
            }
        };
    }

    /**
     * Creates a new, non-pooled reference backed by the given function.
     *
     * @param key      the key that identifies the reference, also passed to the function
     * @param supplier the function applied to the key on every call to {@link #get()}
     * @return         a new reference
     * @param <K> the type of the key
     * @param <V> the type of the referenced object
     */
    @NotNull
    public static <K, V> ObjectReference<V> of(@NotNull K key, @NotNull Function<K, V> supplier) {
        return new ObjectReference<V>(key) {
            @Override
            public V get() {
                return supplier.apply(key);
            }
        };
    }

    private final Object key;

    /**
     * Constructs a reference identified by the given key.
     *
     * @param key the key that identifies the reference
     */
    public ObjectReference(@NotNull Object key) {
        this.key = key;
    }

    /**
     * Returns the key that identifies this reference.
     *
     * @return the key of this reference
     */
    @NotNull
    public Object key() {
        return key;
    }

    @Override
    @SuppressWarnings("all")
    public int compareTo(@NotNull ObjectReference<T> reference) {
        final T x = get();
        if (x instanceof Comparable) {
            final T y = reference.get();
            if (y instanceof Comparable) {
                return ((Comparable<T>) x).compareTo(y);
            }
        }
        return 0;
    }

    @Override
    public String toString() {
        return String.valueOf(key);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof ObjectReference<?>)) return false;
        final ObjectReference<?> that = (ObjectReference<?>) object;

        return key.equals(that.key);
    }

    @Override
    public int hashCode() {
        return key.hashCode();
    }
}
