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

package com.saicone.gama.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * A random table that allows you to store objects with a chance of being selected, where the chance is
 * a double value between 1/scale and 1.0, where scale is the maximum number of slots in the table.<br>
 * This "rubish" method is focused to get fast random values with O(1) time complexity, but it uses
 * more memory to get that performance, so use it wisely.<br>
 * <br>
 * For example, a scale of {@code 10000} allows chances with 3 maximum decimal values represented as
 * a double value, like {@code 35.425% = 0.35435}, and to get a precise distribution the sum of all
 * chances must be 1.0 or less if a default value is provided or simply null values are expected.
 *
 * @author Rubenicos
 *
 * @param <T> the type of objects that this table may store
 */
public class RandomTable<T> implements Supplier<T> {

    /**
     * Default scale used in this class.
     */
    public static final int DEFAULT_SCALE = 10000;

    private final int scale;
    private final Map<T, Double> map;
    private Supplier<T> defaultValue;

    private volatile Object[] table;

    /**
     * Constructs a new RandomTable with default values.
     */
    public RandomTable() {
        this(DEFAULT_SCALE, new HashMap<>());
    }

    /**
     * Constructs a new RandomTable with the specified parameters.
     *
     * @param scale the scale of the table
     */
    public RandomTable(int scale) {
        this(scale, new HashMap<>());
    }

    /**
     * Constructs a new RandomTable with the specified parameters.
     *
     * @param map the map of objects and their corresponding chances
     */
    public RandomTable(@NotNull Map<T, Double> map) {
        this(DEFAULT_SCALE, map);
    }

    /**
     * Constructs a new RandomTable with the specified parameters.
     *
     * @param scale the scale of the table
     * @param map   the map of objects and their corresponding chances
     */
    public RandomTable(int scale, @NotNull Map<T, Double> map) {
        if (scale <= 0) {
            throw new IllegalArgumentException("scale must be greater than 0");
        }
        Objects.requireNonNull(map, "map cannot be null");

        this.scale = scale;
        this.map = new HashMap<>(map);

        for (Map.Entry<T, Double> entry : map.entrySet()) {
            validateChance(entry.getValue());
        }
    }

    /**
     * Validates the chance value to ensure it is a finite non-negative number and within the valid range of 1/scale to 1.0.
     *
     * @param chance the chance value to validate
     */
    protected void validateChance(double chance) {
        if (!Double.isFinite(chance) || chance < 0.0d) {
            throw new IllegalArgumentException("The chance must be a finite non-negative number");
        }
        if (chance > 1.0 || chance < 1.0 / this.scale) {
            throw new IllegalArgumentException("The chance must be between 1/" + this.scale + " and 1.0");
        }
    }

    /**
     * Sets the default value supplier for this RandomTable.
     *
     * @param defaultValue the supplier of the default value
     * @return             this instance
     */
    @NotNull
    public synchronized RandomTable<T> withDefault(@Nullable Supplier<T> defaultValue) {
        this.defaultValue = defaultValue;
        this.table = null;
        return this;
    }

    /**
     * Gets the current table of objects and their corresponding chances, computing it if necessary.
     *
     * @return the current table of objects
     */
    @NotNull
    protected Object[] table() {
        Object[] current = this.table;
        if (current == null) {
            synchronized (this) {
                current = this.table;
                if (current == null) {
                    current = computeTable();
                    this.table = current;
                }
            }
        }
        return current;
    }

    /**
     * Computes the table of objects based on their chances and the scale.
     *
     * @return the computed table of objects
     */
    @NotNull
    protected Object[] computeTable() {
        final Object[] table = new Object[this.scale];
        final List<Slot<T>> slots = new ArrayList<>(this.map.size() + 1);

        double total = 0.0d;
        for (Map.Entry<T, Double> entry : this.map.entrySet()) {
            final double chance = entry.getValue();
            total += chance;
            slots.add(new Slot<>(entry.getKey(), chance));
        }

        if (total < 1.0d) {
            final T defaultValue = this.defaultValue == null ? null : this.defaultValue.get();
            slots.add(new Slot<>(defaultValue, 1.0d - total));
            total = 1.0d;
        }

        int index = 0;
        for (Slot<T> slot : slots) {
            slot.amount = slot.chance / total * this.scale;
            slot.count = (int) Math.floor(slot.amount);
            slot.remainder = slot.amount - slot.count;

            for (int i = 0; i < slot.count && index < this.scale; i++) {
                table[index++] = slot.key;
            }
        }

        if (index < this.scale) {
            slots.sort((a, b) -> Double.compare(b.remainder, a.remainder));
            int i = 0;
            while (index < this.scale && !slots.isEmpty()) {
                table[index++] = slots.get(i++ % slots.size()).key;
            }
        }

        return table;
    }

    /**
     * Adds or updates an object with the specified chance in the RandomTable.
     *
     * @param key    the object to add or update
     * @param chance the chance of the object being selected
     * @return       the previous chance associated with the object, or null if it was not present
     */
    @Nullable
    public synchronized Double put(@Nullable T key, double chance) {
        validateChance(chance);

        final Double result = this.map.put(key, chance);
        this.table = null;
        return result;
    }

    /**
     * Removes an object from the RandomTable.
     *
     * @param key the object to remove
     * @return    the chance associated with the removed object, or null if it was not present
     */
    @Nullable
    public synchronized Double remove(@Nullable T key) {
        final Double result = this.map.remove(key);
        this.table = null;
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    @UnknownNullability
    public T get() {
        return (T) table()[ThreadLocalRandom.current().nextInt(this.scale)];
    }

    /**
     * Gets an Optional containing the randomly selected object from the RandomTable.
     *
     * @return an Optional containing the selected object, or an empty Optional if no object is selected
     */
    @NotNull
    public Optional<T> getOptional() {
        return Optional.ofNullable(get());
    }

    private static class Slot<T> {
        private final T key;
        private final double chance;
        private double amount;
        private int count;
        private double remainder;

        private Slot(T key, double chance) {
            this.key = key;
            this.chance = chance;
        }
    }
}
