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

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;

/**
 * An extension of {@link Comparable} interface using an integer priority number.<br>
 * This interface is a quick way to implement a non-override comparison between objects
 * using natural number order.
 *
 * @author Rubenicos
 *
 * @param <T> the type of objects that this object may be compared to
 */
public interface PriorityComparable<T extends PriorityComparable<T>> extends Comparable<T> {

    /**
     * Default priority used in this interface.
     */
    @ApiStatus.Internal
    int DEFAULT_PRIORITY = 100;
    /**
     * Default comparator used for this interface.
     */
    @ApiStatus.Internal
    Comparator<PriorityComparable<?>> COMPARATOR = Comparator.<PriorityComparable<?>>comparingInt(PriorityComparable::priority)
            .thenComparingInt(System::identityHashCode);

    /**
     * Get a natural-order comparator for every object that implement this interface.
     *
     * @return a comparator that accept the required priority comparable
     * @param <T> the type of objects that the comparator may compare
     */
    @NotNull
    @SuppressWarnings("unchecked")
    static <T extends PriorityComparable<T>> Comparator<T> comparator() {
        return (Comparator<T>) COMPARATOR;
    }

    /**
     * Get the priority defined in this object.
     *
     * @return a number priority
     */
    default int priority() {
        return DEFAULT_PRIORITY;
    }

    @Override
    default int compareTo(@NotNull T o) {
        return Integer.compare(this.priority(), o.priority());
    }
}
