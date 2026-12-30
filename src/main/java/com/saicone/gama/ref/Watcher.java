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

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A {@link Supplier} that holds a value which can be updated and propagated
 * to other watchers derived from it.<br>
 * Derived watchers are weakly referenced by their source, so the caller must keep
 * a strong reference to them for as long as they should receive updates.
 *
 * @author Rubenicos
 *
 * @param <T> the type of the held value
 */
public interface Watcher<T> extends Supplier<T> {

    /**
     * Creates a watcher without parent that holds the provided values as they are,
     * using an unchecked cast.
     *
     * @return a newly generated watcher
     * @param <T> the type of the held value
     */
    @NotNull
    @SuppressWarnings("unchecked")
    static <T> Watcher<T> of() {
        return of(null, value -> (T) value);
    }

    /**
     * Creates a watcher without parent that transforms the provided values.
     *
     * @param mapper the function applied to every non-null value that is set
     * @return       a newly generated watcher
     * @param <T> the type of the held value
     */
    @NotNull
    static <T> Watcher<T> of(@NotNull Function<?, T> mapper) {
        return of(null, mapper);
    }

    /**
     * Creates a watcher with an optional parent and no default value.<br>
     * This method does not register the new watcher as a child of the parent.
     *
     * @param parent the watcher this one derives from, or null
     * @param mapper the function applied to every non-null value that is set
     * @return       a newly generated watcher
     * @param <T> the type of the held value
     */
    @NotNull
    @SuppressWarnings("unchecked")
    static <T> Watcher<T> of(@Nullable Watcher<?> parent, @NotNull Function<?, T> mapper) {
        return new Impl<>((Watcher<Object>) parent, (Function<Object, T>) mapper, () -> null);
    }

    /**
     * Creates a watcher with an optional parent and a default value.<br>
     * This method does not register the new watcher as a child of the parent.
     * The default value is applied when {@code null} is set, not on creation.
     *
     * @param parent       the watcher this one derives from, or null
     * @param mapper       the function applied to every non-null value that is set
     * @param defaultValue the supplier used when a null value is set
     * @return             a newly generated watcher
     * @param <T> the type of the held value
     */
    @NotNull
    @SuppressWarnings("unchecked")
    static <T> Watcher<T> of(@Nullable Watcher<?> parent, @NotNull Function<?, T> mapper, @NotNull Supplier<T> defaultValue) {
        return new Impl<>((Watcher<Object>) parent, (Function<Object, T>) mapper, defaultValue);
    }

    /**
     * Checks whether this watcher currently holds a value.
     *
     * @return true if the value is not null
     */
    default boolean isPresent() {
        return get() != null;
    }

    /**
     * Sets a new value on this watcher.
     *
     * @param value the source value, or null
     */
    @ApiStatus.Internal
    void set(@Nullable Object value);

    /**
     * Passes the current value of this watcher to {@link #set(Object)}.<br>
     * Implementations that transform values will apply the transformation
     * again over the already transformed value.
     */
    default void update() {
        set(get());
    }

    /**
     * Creates a derived watcher that transforms the value of this one.
     *
     * @param mapper the function applied to the value of this watcher
     * @return       the derived watcher
     * @param <R> the type of the derived value
     * @throws IllegalStateException if this watcher does not support chaining
     */
    @NotNull
    default <R> Watcher<R> andThen(@NotNull Function<T, R> mapper) {
        return andThenOrElseGet(mapper, () -> null);
    }

    /**
     * Creates a derived watcher with a fixed default value.
     *
     * @param mapper       the function applied to the value of this watcher
     * @param defaultValue the value used when the value of this watcher is null
     * @return             the derived watcher
     * @param <R> the type of the derived value
     * @throws IllegalStateException if this watcher does not support chaining
     */
    @NotNull
    default <R> Watcher<R> andThenOrElse(@NotNull Function<T, R> mapper, @NotNull R defaultValue) {
        return andThenOrElseGet(mapper, () -> defaultValue);
    }

    /**
     * Creates a derived watcher with a supplied default value.
     *
     * @param mapper       the function applied to the value of this watcher
     * @param defaultValue the supplier used when the value of this watcher is null
     * @return             the derived watcher
     * @param <R> the type of the derived value
     * @throws IllegalStateException if this watcher does not support chaining
     */
    @NotNull
    default <R> Watcher<R> andThenOrElseGet(@NotNull Function<T, R> mapper, @NotNull Supplier<R> defaultValue) {
        throw new IllegalStateException(this.getClass().getName() + " does not support chaining");
    }

    /**
     * Sets the listener to run after a value is set on this watcher.
     *
     * @param runnable the listener to run
     * @return         this watcher
     * @throws IllegalStateException if this watcher does not support listeners
     */
    @NotNull
    default Watcher<T> andRun(@NotNull Runnable runnable) {
        throw new IllegalStateException(this.getClass().getName() + " does not support listener");
    }

    /**
     * Creates a derived watcher that falls back to a fixed value.
     *
     * @param defaultValue the value used when the value of this watcher is null
     * @return             the derived watcher
     * @throws IllegalStateException if this watcher does not support chaining
     */
    @NotNull
    default Watcher<T> orElse(@NotNull T defaultValue) {
        return orElseGet(() -> defaultValue);
    }

    /**
     * Creates a derived watcher that falls back to a supplied value.
     *
     * @param defaultValue the supplier used when the value of this watcher is null
     * @return             the derived watcher
     * @throws IllegalStateException if this watcher does not support chaining
     */
    @NotNull
    default Watcher<T> orElseGet(@NotNull Supplier<T> defaultValue) {
        return andThenOrElseGet(object -> object, defaultValue);
    }

    /**
     * Default {@link Watcher} implementation with support for chaining and listeners.<br>
     * The value is volatile, but the list of children is not synchronized.
     *
     * @param <T> the type of the held value
     */
    class Impl<T> implements Watcher<T> {

        private final Watcher<Object> parent;
        private final Function<Object, T> mapper;
        private final Supplier<T> defaultValue;
        private Runnable runnable;

        private volatile T value;

        private final List<WeakReference<Watcher<Object>>> children = new ArrayList<>();

        /**
         * Constructs a watcher with no value.
         *
         * @param parent       the watcher this one derives from, or null
         * @param mapper       the function applied to every non-null value that is set
         * @param defaultValue the supplier used when a null value is set
         */
        public Impl(@Nullable Watcher<Object> parent, @NotNull Function<Object, T> mapper, @NotNull Supplier<T> defaultValue) {
            this.parent = parent;
            this.mapper = mapper;
            this.defaultValue = defaultValue;
        }

        /**
         * Gets the watcher this one derives from.
         *
         * @return the parent watcher, or null if there is none
         */
        @Nullable
        public Watcher<Object> parent() {
            return parent;
        }

        /**
         * Gets the function applied to non-null values.
         *
         * @return the mapper function
         */
        @NotNull
        public Function<Object, T> mapper() {
            return mapper;
        }

        /**
         * Gets the supplier used when a null value is set.
         *
         * @return the default value supplier
         */
        @NotNull
        public Supplier<T> defaultValue() {
            return defaultValue;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean isPresent() {
            return value != null;
        }

        /**
         * Checks whether this watcher has registered children. References to
         * collected children are counted until the next call to {@link #set(Object)}.
         *
         * @return true if there is at least one child reference
         */
        public boolean isPropagated() {
            return !children.isEmpty();
        }

        /**
         * Gets the current value.
         *
         * @return the current value, which can be null
         */
        @Override
        public T get() {
            return value;
        }

        /**
         * Sets a new value, propagates it to the children and then runs the listener.<br>
         * A non-null value is transformed by the mapper, while a null value is replaced
         * by the default one. References to collected children are removed.
         *
         * @param value the source value, or null
         */
        @Override
        @ApiStatus.Internal
        public void set(@Nullable Object value) {
            this.value = value == null ? this.defaultValue.get() : this.mapper.apply(value);

            this.children.removeIf(reference -> {
                final Watcher<Object> child = reference.get();
                if (child != null) {
                    child.set(this.value);
                    return false;
                } else {
                    return true;
                }
            });

            if (this.runnable != null) {
                this.runnable.run();
            }
        }

        /**
         * {@inheritDoc}
         * <p>
         * The child is initialized with the current value and weakly referenced.
         */
        @Override
        @SuppressWarnings("unchecked")
        public @NotNull <R> Watcher<R> andThenOrElseGet(@NotNull Function<T, R> mapper, @NotNull Supplier<R> defaultValue) {
            final Watcher<R> child = Watcher.of(this, mapper, defaultValue);

            child.set(this.value);

            this.children.add(new WeakReference<>((Watcher<Object>) child));
            return child;
        }

        /**
         * {@inheritDoc}
         * <p>
         * Only one listener is kept, so this replaces any previous one.
         */
        @Override
        public @NotNull Watcher<T> andRun(@NotNull Runnable runnable) {
            this.runnable = runnable;
            return this;
        }
    }
}
