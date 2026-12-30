/*
 *  MIT License.
 *
 *  Copyright (c) 2026 Rubenicos
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 */
package com.saicone.gama.invoke;

import org.intellij.lang.annotations.MagicConstant;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * A central operation class for lazy {@link java.lang.reflect.Member} lookup and invocation.<br>
 * Instead of Java reflection system, this class uses a declarative approach to avoid the computation
 * of whole classes and providing a more flexible way to find the desired member.<br>
 * A proper comparison between reflection strategies would be:
 * <ul>
 * <li><a id="java"><b>Java Reflection</b></a>
 * <p> The typical full-class computation, does not support classes with unknown references
 *     on current runtime, slow invocation and cannot be scalable.</p>
 * </li>
 * <li><a id="methodhandles"><b>MethodHandles</b></a>
 * <p> The updated way to use reflection, compatibility with return type declaration, proper
 *     separation between static members and direct call-like speed.</p>
 * </li>
 * <li><a id="lookup"><b>Lookup</b></a>
 * <p> A {@link MethodHandles} and reflection facade, with full compatibility of every java modifier,
 *     proper separation between types, lazy declaration, member mapper, and lookup of most similar members.
 *     The main advantage is its readability, made specifically to look like the java member declaration</p>
 * </li>
 * </ul>
 *
 * @author Rubenicos
 */
public final class Lookup {

    /**
     * The default runtime instance, using the current class loader as parent.
     */
    public static final Runtime RUNTIME = new Runtime(Lookup.class.getClassLoader());

    Lookup() {
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle) {
        try {
            return (T) handle.invoke();
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1) {
        try {
            return (T) handle.invoke(arg1);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2) {
        try {
            return (T) handle.invoke(arg1, arg2);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @param arg3   the third argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2, @Nullable Object arg3) {
        try {
            return (T) handle.invoke(arg1, arg2, arg3);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @param arg3   the third argument to pass to the method handle
     * @param arg4   the fourth argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2, @Nullable Object arg3, @Nullable Object arg4) {
        try {
            return (T) handle.invoke(arg1, arg2, arg3, arg4);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @param arg3   the third argument to pass to the method handle
     * @param arg4   the fourth argument to pass to the method handle
     * @param arg5   the fifth argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2, @Nullable Object arg3, @Nullable Object arg4, @Nullable Object arg5) {
        try {
            return (T) handle.invoke(arg1, arg2, arg3, arg4, arg5);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @param arg3   the third argument to pass to the method handle
     * @param arg4   the fourth argument to pass to the method handle
     * @param arg5   the fifth argument to pass to the method handle
     * @param arg6   the sixth argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2, @Nullable Object arg3, @Nullable Object arg4, @Nullable Object arg5, @Nullable Object arg6) {
        try {
            return (T) handle.invoke(arg1, arg2, arg3, arg4, arg5, arg6);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @param arg3   the third argument to pass to the method handle
     * @param arg4   the fourth argument to pass to the method handle
     * @param arg5   the fifth argument to pass to the method handle
     * @param arg6   the sixth argument to pass to the method handle
     * @param arg7   the seventh argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2, @Nullable Object arg3, @Nullable Object arg4, @Nullable Object arg5, @Nullable Object arg6, @Nullable Object arg7) {
        try {
            return (T) handle.invoke(arg1, arg2, arg3, arg4, arg5, arg6, arg7);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @param arg3   the third argument to pass to the method handle
     * @param arg4   the fourth argument to pass to the method handle
     * @param arg5   the fifth argument to pass to the method handle
     * @param arg6   the sixth argument to pass to the method handle
     * @param arg7   the seventh argument to pass to the method handle
     * @param arg8   the eighth argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2, @Nullable Object arg3, @Nullable Object arg4, @Nullable Object arg5, @Nullable Object arg6, @Nullable Object arg7, @Nullable Object arg8) {
        try {
            return (T) handle.invoke(arg1, arg2, arg3, arg4, arg5, arg6, arg7, arg8);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @param arg3   the third argument to pass to the method handle
     * @param arg4   the fourth argument to pass to the method handle
     * @param arg5   the fifth argument to pass to the method handle
     * @param arg6   the sixth argument to pass to the method handle
     * @param arg7   the seventh argument to pass to the method handle
     * @param arg8   the eighth argument to pass to the method handle
     * @param arg9   the ninth argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2, @Nullable Object arg3, @Nullable Object arg4, @Nullable Object arg5, @Nullable Object arg6, @Nullable Object arg7, @Nullable Object arg8, @Nullable Object arg9) {
        try {
            return (T) handle.invoke(arg1, arg2, arg3, arg4, arg5, arg6, arg7, arg8, arg9);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /**
     * Unchecked invocation of a {@link MethodHandle}, throwing a {@link RuntimeException} if any exception occurs.
     *
     * @param handle the method handle to invoke
     * @param arg1   the first argument to pass to the method handle
     * @param arg2   the second argument to pass to the method handle
     * @param arg3   the third argument to pass to the method handle
     * @param arg4   the fourth argument to pass to the method handle
     * @param arg5   the fifth argument to pass to the method handle
     * @param arg6   the sixth argument to pass to the method handle
     * @param arg7   the seventh argument to pass to the method handle
     * @param arg8   the eighth argument to pass to the method handle
     * @param arg9   the ninth argument to pass to the method handle
     * @param arg10  the tenth argument to pass to the method handle
     * @return       the result of the invocation
     * @param <T> the expected return type
     */
    @UnknownNullability
    @SuppressWarnings("unchecked")
    public static <T> T invoke(@NotNull MethodHandle handle, @Nullable Object arg1, @Nullable Object arg2, @Nullable Object arg3, @Nullable Object arg4, @Nullable Object arg5, @Nullable Object arg6, @Nullable Object arg7, @Nullable Object arg8, @Nullable Object arg9, @Nullable Object arg10) {
        try {
            return (T) handle.invoke(arg1, arg2, arg3, arg4, arg5, arg6, arg7, arg8, arg9, arg10);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    /**
     * Returns the caller class of the current method.
     *
     * @return the caller class if found, null otherwise
     */
    @UnknownNullability
    public static Class<?> caller() {
        return caller(false);
    }

    /**
     * Returns the caller class of the current method.
     *
     * @param ignoreCurrent whether to ignore the current class in the search for the caller
     * @return the caller class if found, null otherwise
     */
    @UnknownNullability
    public static Class<?> caller(boolean ignoreCurrent) {
        return STACK_WALKER.walk(stream -> {
            final var it = stream.iterator();
            if (!it.hasNext()) {
                return null;
            }

            final Class<?> current = it.next().getDeclaringClass();
            if (!it.hasNext()) {
                return null;
            }

            final Class<?> firstCaller = it.next().getDeclaringClass();
            if (current == firstCaller || ignoreCurrent) {
                while (it.hasNext()) {
                    final Class<?> caller = it.next().getDeclaringClass();
                    if (caller != firstCaller && caller.getDeclaringClass() != firstCaller) {
                        return caller;
                    }
                }
                return null;
            }

            if (it.hasNext()) {
                return it.next().getDeclaringClass();
            }

            return null;
        });
    }

    /**
     * Create an {@link AClass} instance for the given class.
     *
     * @param clazz the class to wrap
     * @return      a newly generated {@link AClass}
     * @param <T> the type of the class
     */
    @NotNull
    public static <T> AClass<T> aClass(@NotNull Class<T> clazz) {
        return RUNTIME.importClass(clazz);
    }

    /**
     * Create a {@link MethodType} instance for the given return type and parameter types.
     *
     * @param returnType the return type of the method
     * @param classes    the parameter types of the method
     * @return           a newly generated {@link MethodType}
     */
    @NotNull
    public static MethodType methodType(@NotNull Class<?> returnType, @NotNull Class<?>... classes) {
        switch (classes.length) {
            case 0:
                return MethodType.methodType(returnType);
            case 1:
                return MethodType.methodType(returnType, classes[0]);
            default:
                return MethodType.methodType(returnType, classes[0], Arrays.copyOfRange(classes, 1, classes.length));
        }
    }

    /**
     * Calculate a score for the similarity between two sets of modifiers,
     * based on their bitwise representation.
     *
     * @param expected the expected modifiers
     * @param actual   the actual modifiers
     * @return         the similarity score, where higher values indicate greater similarity
     */
    public static int score(int[] expected, int actual) {
        int score = 0;
        for (int mod : expected) {
            if ((actual & mod) != 0) {
                score++;
            }
        }
        return score;
    }

    /**
     * Calculate a score for the similarity between two classes,
     * based on their assignability and equality.
     *
     * @param expected the expected class
     * @param actual   the actual class
     * @return         the similarity score, where higher values indicate greater similarity
     */
    public static int score(@NotNull Class<?> expected, @NotNull Class<?> actual) {
        if (expected.equals(actual)) {
            return 30;
        } else if (expected.isAssignableFrom(actual)) {
            return 20;
        } else if (actual.isAssignableFrom(expected)) {
            return 10;
        } else {
            return 0;
        }
    }

    /**
     * Calculate a score for the similarity between two arrays of classes,
     * based on their assignability and equality.
     *
     * @param expected the expected array of classes
     * @param actual   the actual array of classes
     * @return         the similarity score, where higher values indicate greater similarity
     */
    public static int score(@NotNull Class<?>[] expected, @NotNull Class<?>[] actual) {
        if (expected.length != actual.length) {
            return 0;
        }

        int score = 0;
        for (int i = 0; i < expected.length; i++) {
            final Class<?> expectedClass = expected[i];
            final Class<?> actualClass = actual[i];
            if (expectedClass.equals(actualClass)) {
                score += 100;
            } else if (expectedClass.isAssignableFrom(actualClass)) {
                score += 70;
            } else if (actualClass.isAssignableFrom(expectedClass)) {
                score += 40;
            } else {
                return 0;
            }
        }

        return score;
    }

    private static final boolean DEBUG = "true".equals(System.getProperty("saicone.easylookup.debug")) || "true".equals(System.getProperty("lookup.debug"));

    private static void debug(@NotNull Supplier<String> message) {
        if (DEBUG) {
            System.out.println(message.get());
        }
    }

    /**
     * A runtime environment for the {@link Lookup} system, allowing for class loading and member lookup.
     */
    public static class Runtime {

        private final ClassLoader parent;
        private final UnaryOperator<Reference> remapper;

        private final Map<String, AClass<?>> classPath = new HashMap<>();
        private static final Map<String, AClass<?>> staticClassPath = new HashMap<>();
        private static final Set<Class<?>> lockedCallers = new HashSet<>();

        /**
         * Constructs a new Runtime instance with provided parameters.
         *
         * @param parent the parent ClassLoader to use for class loading
         */
        public Runtime(@NotNull ClassLoader parent) {
            this(parent, reference -> null);
        }

        /**
         * Constructs a new Runtime instance with provided parameters.
         *
         * @param parent   the parent ClassLoader to use for class loading
         * @param remapper a function that maps a Reference to another Reference, or null if no mapping is needed
         */
        public Runtime(@NotNull ClassLoader parent, @NotNull UnaryOperator<Reference> remapper) {
            this.parent = parent;
            this.remapper = remapper;
        }

        /**
         * Returns the ClassLoader associated with this Runtime instance.
         *
         * @return the parent ClassLoader
         */
        @NotNull
        public ClassLoader getClassLoader() {
            return parent;
        }

        /**
         * Retrieves an {@link AClass} instance for the given key, searching both the runtime and static class paths.
         *
         * @param key the key representing the class name
         * @return    the corresponding {@link AClass} instance
         * @throws NullPointerException if no class is found for the given key
         * @param <T> the type of the class
         */
        @NotNull
        @SuppressWarnings("unchecked")
        public <T> AClass<T> getAClass(@NotNull String key) throws NullPointerException {
            AClass<?> result = classPath.get(key);

            if (result == null) {
                result = staticClassPath.get(key);
            }

            if (result == null) {
                throw new NullPointerException("Cannot find class for key '" + key + "' on runtime or static classpath");
            }

            return (AClass<T>) result;
        }

        /**
         * Retrieves the {@link Class} corresponding to the given type, which can be an {@link AClass}, {@link Class}, or {@link String}.
         *
         * @param type the type to convert to a {@link Class}
         * @return     the corresponding {@link Class} object
         * @throws IllegalArgumentException if the type cannot be converted to a Class
         */
        @NotNull
        public Class<?> getClass(@NotNull Object type) throws IllegalArgumentException {
            if (type instanceof AClass) {
                return ((AClass<?>) type).get();
            } else if (type instanceof Class) {
                return (Class<?>) type;
            } else if (type instanceof String) {
                return importClass((String) type).get();
            } else {
                throw new IllegalArgumentException("The object type " + type.getClass().getName() + " cannot be converted to Class");
            }
        }

        /**
         * Converts an array of types ({@link AClass}, {@link Class}, or {@link String}) to an array of {@link Class} objects.
         *
         * @param types the array of types to convert
         * @return      an array of corresponding {@link Class} objects
         * @throws IllegalArgumentException if any type cannot be converted to a {@link Class}
         */
        @NotNull
        public Class<?>[] getClasses(@NotNull Object[] types) {
            final Class<?>[] classes = new Class[types.length];
            for (int i = 0; i < types.length; i++) {
                classes[i] = getClass(types[i]);
            }
            return classes;
        }

        /**
         * Checks if the current caller class is locked, preventing further member lookups.
         *
         * @return true if the caller is locked, false otherwise
         */
        public boolean isLocked() {
            return lockedCallers.contains(caller());
        }

        /**
         * Checks if the current caller class is unlocked, allowing member lookups.
         *
         * @return true if the caller is unlocked, false otherwise
         */
        public boolean isUnlocked() {
            return !isLocked();
        }

        /**
         * Locks the current caller class, preventing further member lookups.
         *
         * @param condition the condition to determine if the caller should be locked
         */
        public void require(boolean condition) {
            if (!condition) {
                lockedCallers.add(caller());
            }
        }

        /**
         * Imports a class into the runtime environment, creating an {@link AClass} instance for it.
         *
         * @param clazz the class to import
         * @return      the corresponding {@link AClass} instance
         * @param <T> the type of the class
         */
        @NotNull
        @SuppressWarnings("unchecked")
        public <T> AClass<T> importClass(@NotNull Class<T> clazz) {
            if (classPath.containsKey(clazz.getName())) {
                return (AClass<T>) classPath.get(clazz.getName());
            }

            final AClass<T> result = new AClass<>(this, clazz.getName(), clazz);

            classPath.put(clazz.getName(), result);
            classPath.put(clazz.getSimpleName(), result);
            staticClassPath.put(clazz.getName(), result);
            staticClassPath.put(clazz.getSimpleName(), result);

            return result;
        }

        /**
         * Imports a class into the runtime environment by its name, creating an {@link AClass} instance for it.
         *
         * @param name the fully qualified name of the class to import
         * @return     the corresponding {@link AClass} instance
         * @param <T> the expected type of the class
         */
        @NotNull
        @SuppressWarnings("unchecked")
        public <T> AClass<T> importClass(@NotNull String name) {
            if (classPath.containsKey(name)) {
                return (AClass<T>) classPath.get(name);
            }

            final AClass<T> result = new AClass<>(this, name, null);

            final String key = simpleName(name);
            final String key1 = key.replace('$', '.');

            classPath.put(key, result);
            classPath.put(key1, result);
            classPath.put(name, result);
            staticClassPath.put(key, result);
            staticClassPath.put(key1, result);

            return result;
        }

        /**
         * Maps a {@link Reference} using the remapper function provided during runtime initialization.
         *
         * @param reference the reference to map
         * @return          the mapped reference, or null if no mapping is defined
         */
        @Nullable
        public Reference map(@NotNull Reference reference) {
            return remapper.apply(reference);
        }
    }

    /**
     * Represents a member such as a class. method, field, or constructor.
     */
    public interface AMember {
    }

    /**
     * Represents a class in the runtime environment, providing methods for member lookup and invocation.
     *
     * @param <T> the type of the class
     */
    public static class AClass<T> implements AMember {

        private final Runtime parent;
        private final String name;
        private Class<T> clazz;

        private MethodHandles.Lookup lookup;

        /**
         * Constructs a new AClass instance with the specified parent runtime, class name, and optional class type.
         *
         * @param parent the parent runtime environment
         * @param name   the fully qualified name of the class
         * @param clazz  the Class object representing the class type, or null if not yet loaded
         */
        public AClass(@NotNull Lookup.Runtime parent, @NotNull String name, @Nullable Class<T> clazz) {
            this.parent = parent;
            this.name = name;
            this.clazz = clazz;
        }

        /**
         * Checks if the specified object is an instance of the class represented by this AClass.
         *
         * @param object the object to check
         * @return       true if the object is an instance of the class, false otherwise
         */
        public boolean isInstance(@NotNull Object object) {
            return get().isInstance(object);
        }

        /**
         * Retrieves the Class object represented by this AClass, loading it if necessary.
         *
         * @return the Class object for the class represented by this AClass
         * @throws RuntimeException if the class cannot be found or loaded
         */
        @NotNull
        @SuppressWarnings("unchecked")
        public Class<T> get() {
            if (clazz == null) {
                final Reference reference = parent.map(toReference());
                if (reference != null && reference.isClass()) {
                    Object type = reference.getParent();
                    if (type instanceof Class) {
                        clazz = (Class<T>) type;
                        debug(() -> "\u001B[0;30;46m NEW CLASS \u001B[0m " + clazz.getName());
                        return clazz;
                    }
                    if (type instanceof String) {
                        type = parent.importClass((String) type);
                    }
                    if (type instanceof AClass && type != this) {
                        clazz = (Class<T>) ((AClass<?>) type).get();
                        return clazz;
                    }
                }
                try {
                    clazz = (Class<T>) Class.forName(name, true, parent.getClassLoader());
                    debug(() -> "\u001B[0;30;46m NEW CLASS \u001B[0m " + name);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
            return clazz;
        }

        /**
         * Retrieves the Class object representing an array of the class represented by this AClass.
         *
         * @return the Class object for the array type of the class represented by this AClass
         * @throws RuntimeException if the array type cannot be found or loaded
         */
        @NotNull
        public Class<?> getArray() {
            try {
                return arrayType(get());
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Returns the parent runtime environment associated with this AClass.
         *
         * @return the parent runtime environment
         */
        @NotNull
        public Lookup.Runtime getRuntime() {
            return parent;
        }

        /**
         * Returns the fully qualified name of the class represented by this AClass.
         *
         * @return the fully qualified name of the class
         */
        @NotNull
        public String getName() {
            return name;
        }

        /**
         * Returns a {@link MethodHandles.Lookup} object for the class represented by this AClass, allowing for member lookup and invocation.
         *
         * @return a {@link MethodHandles.Lookup} object for the class
         * @throws RuntimeException if the lookup cannot be created due to access restrictions
         */
        @NotNull
        public MethodHandles.Lookup getLookup() {
            if (lookup == null) {
                try {
                    lookup = MethodHandles.privateLookupIn(get(), MethodHandles.lookup());
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            return lookup;
        }

        /**
         * Retrieves the enum values of the class represented by this AClass, if it is an enum type.
         *
         * @return an array of enum values for the class
         * @throws RuntimeException if the class is not an enum or if the values cannot be retrieved
         */
        @NotNull
        public Object[] getEnumValues() {
            try {
                return (Object[]) get().getDeclaredMethod("values").invoke(null);
            } catch (InvocationTargetException | IllegalAccessException | NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Creates an {@link AConstructor} instance for the class represented by this AClass,
         * allowing for constructor lookup and invocation.
         *
         * @return a new {@link AConstructor} instance for the class
         */
        @NotNull
        public AConstructor<T> constructor() {
            return new AConstructor<>(this);
        }

        /**
         * Creates an {@link AConstructor} instance for the class represented by this AClass,
         * allowing for constructor lookup and invocation with specified parameters.
         *
         * @param parameters the parameters to match for the constructor
         * @return           a new {@link AConstructor} instance for the class with specified parameters
         */
        @NotNull
        public AConstructor<T> constructor(@NotNull Object... parameters) {
            return constructor().params(parameters);
        }

        /**
         * Creates an {@link AMethod} instance for the class represented by this AClass,
         * allowing for method lookup and invocation.
         *
         * @return a new {@link AMethod} instance for the class
         */
        @NotNull
        public AMethod method() {
            return new AMethod(this);
        }

        /**
         * Creates an {@link AMethod} instance for the class represented by this AClass,
         * allowing for method lookup and invocation with specified modifiers, return type, name, and parameters.
         *
         * @param modifiers  the modifiers to match for the method
         * @param type       the return type of the method
         * @param name       the name of the method
         * @param parameters the parameters to match for the method
         * @return           a new {@link AMethod} instance for the class with specified attributes
         */
        @NotNull
        public AMethod method(@MagicConstant(flagsFromClass = Modifier.class) int modifiers, @NotNull Object type, @NotNull String name, @NotNull Object... parameters) {
            return new AMethod(this).mods(modifiers).type(type).name(name).params(parameters);
        }

        /**
         * Creates an {@link AMethod} instance for the class represented by this AClass,
         * allowing for method lookup and invocation with specified return type, name, and parameters.
         *
         * @param type       the return type of the method
         * @param name       the name of the method
         * @param parameters the parameters to match for the method
         * @return           a new {@link AMethod} instance for the class with specified attributes
         */
        @NotNull
        public AMethod method(@NotNull Object type, @NotNull String name, @NotNull Object... parameters) {
            return new AMethod(this).type(type).name(name).params(parameters);
        }

        /**
         * Creates an {@link AField} instance for the class represented by this AClass,
         * allowing for field lookup and access.
         *
         * @return a new {@link AField} instance for the class
         */
        @NotNull
        public AField field() {
            return new AField(this);
        }

        /**
         * Creates an {@link AField} instance for the class represented by this AClass,
         * allowing for field lookup and access with specified modifiers, type, and name.
         *
         * @param modifiers the modifiers to match for the field
         * @param type      the type of the field
         * @param name      the name of the field
         * @return          a new {@link AField} instance for the class with specified attributes
         */
        @NotNull
        public AField field(@MagicConstant(flagsFromClass = Modifier.class) int modifiers, @NotNull Object type, @NotNull String name) {
            return new AField(this).mods(modifiers).type(type).name(name);
        }

        /**
         * Creates an {@link AField} instance for the class represented by this AClass,
         * allowing for field lookup and access with specified type and name.
         *
         * @param type the type of the field
         * @param name the name of the field
         * @return     a new {@link AField} instance for the class with specified attributes
         */
        @NotNull
        public AField field(@NotNull Object type, @NotNull String name) {
            return new AField(this).type(type).name(name);
        }

        @Override
        public String toString() {
            return name;
        }

        /**
         * Converts this AClass instance to a {@link Reference} object,
         * representing the class in a more abstract way.
         *
         * @return a {@link Reference} object representing the class
         */
        @NotNull
        public Reference toReference() {
            return Reference.clazz(name);
        }
    }

    /**
     * Represents a constructor of a class in the runtime environment, providing methods for invocation and member lookup.
     *
     * @param <T> the type of the class
     */
    public static class AConstructor<T> implements AMember {

        private final AClass<T> parent;
        private int[] modifiers = new int[0];
        private Object[] parameters = new Object[0];

        private Constructor<T> constructor;

        /**
         * Constructs a new AConstructor instance with the specified parent class.
         *
         * @param parent the parent AClass representing the class for which this constructor is defined
         */
        public AConstructor(@NotNull AClass<T> parent) {
            this.parent = parent;
        }

        /**
         * Returns the parameters of the constructor represented by this AConstructor.
         *
         * @return an array of types ({@link AClass}, {@link Class}, or {@link String}) representing the parameters of the constructor
         */
        @NotNull
        public Object[] getParameters() {
            return parameters;
        }

        /**
         * Retrieves the {@link Constructor} object represented by this AConstructor, matching the specified parameters and modifiers.
         *
         * @return the {@link Constructor} object for the constructor
         * @throws IllegalStateException if no matching constructor is found
         */
        @UnknownNullability
        @SuppressWarnings("unchecked")
        public Constructor<T> get() {
            if (parent.parent.isLocked()) {
                return null;
            }
            if (constructor == null) {
                Constructor<?> currentConstructor = null;
                int currentScore = 0;

                final Class<?>[] parameters;
                final Reference reference = parent.getRuntime().map(toReference());
                if (reference != null) {
                    parameters = parent.getRuntime().getClasses(reference.getParameters());
                } else {
                    parameters = parent.getRuntime().getClasses(this.parameters);
                }

                for (Constructor<?> constructor : parent.get().getDeclaredConstructors()) {
                    final int score = score(constructor, parameters);
                    if (score > currentScore) {
                        currentConstructor = constructor;
                        currentScore = score;
                    }
                }

                if (currentConstructor == null) {
                    throw new IllegalStateException("Cannot find any constructor matching '" + this + "'");
                }

                try {
                    currentConstructor.setAccessible(true);
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }

                constructor = (Constructor<T>) currentConstructor;
                debug(() -> "\u001B[0;30;42m FOUND  AS \u001B[0m " + Reference.valueOf(constructor));
            }
            return constructor;
        }

        /**
         * Invokes the constructor represented by this AConstructor, creating a new instance of the class.
         *
         * @return a new instance of the class represented by this AConstructor
         * @throws RuntimeException if the constructor cannot be invoked or if an exception occurs during invocation
         */
        @NotNull
        public T invoke() {
            return Lookup.invoke(handle());
        }

        /**
         * Invokes the constructor represented by this AConstructor with the specified instance, creating a new instance of the class.
         *
         * @param instance the instance to pass to the constructor
         * @return         a new instance of the class represented by this AConstructor
         * @throws RuntimeException if the constructor cannot be invoked or if an exception occurs during invocation
         */
        @NotNull
        public T invoke(@Nullable Object instance) {
            return Lookup.invoke(handle(), instance);
        }

        /**
         * Calculates a score for the similarity between a constructor and a set of parameters,
         *
         * @param constructor the constructor to score
         * @param parameters  the parameters to compare against the constructor's parameter types
         * @return            the similarity score, where higher values indicate greater similarity
         */
        protected int score(@NotNull Constructor<?> constructor, @NotNull Class<?>[] parameters) {
            if (constructor.getParameterCount() != parameters.length) {
                return 0;
            } else if (Arrays.equals(constructor.getParameterTypes(), parameters)) {
                return Integer.MAX_VALUE;
            } else {
                int score = Lookup.score(parameters, constructor.getParameterTypes());
                if (score == 0) {
                    return 0;
                }
                score += Lookup.score(modifiers, constructor.getModifiers());
                return score;
            }
        }

        /**
         * Retrieves a {@link MethodHandle} for the constructor represented by this AConstructor,
         * allowing for invocation of the constructor.
         *
         * @return a {@link MethodHandle} for the constructor, or null if the caller class is locked
         * @throws RuntimeException if the method handle cannot be created due to access restrictions or if an exception occurs
         */
        @UnknownNullability
        public MethodHandle handle() {
            if (parent.parent.isLocked()) {
                return null;
            }
            try {
                try {
                    return handle0();
                } catch (IllegalAccessException | NoSuchMethodException e) {
                    debug(() -> {
                        Reference reference = parent.getRuntime().map(toReference());
                        if (reference == null) {
                            reference = this.toReference();
                        }
                        return (e instanceof IllegalAccessException ? "\u001B[0;30;43m NO ACCESS " : "\u001B[0;37;41m NOT FOUND ") + "\u001B[0m " + (modifiers.length == 0 ? "" : format(modifiers) + " ") + reference;
                    });
                    return MethodHandles.lookup().unreflectConstructor(get());
                }
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }

        /**
         * Retrieves a {@link MethodHandle} for the constructor represented by this AConstructor
         * if the specified condition is true and caller class is unlocked.
         *
         * @param condition the condition to check
         * @return          a {@link MethodHandle} for the constructor if the condition is true, null otherwise
         */
        @Nullable
        public MethodHandle handleIf(boolean condition) {
            if (condition) {
                return handle();
            } else {
                return null;
            }
        }

        /**
         * Retrieves a {@link MethodHandle} for the constructor represented by this AConstructor
         * if the caller class is unlocked.<br>
         * This method also tries to find the constructor handle and falls back to unreflecting the constructor if necessary.
         *
         * @return a recursively searched {@link MethodHandle} for the constructor, null otherwise
         */
        @Nullable
        public MethodHandle handleIfExist() {
            if (parent.parent.isLocked()) {
                return null;
            }
            try {
                try {
                    return handle0();
                } catch (IllegalAccessException e) {
                    return MethodHandles.lookup().unreflectConstructor(get());
                } catch (NoSuchMethodException e) {
                    return null;
                }
            } catch (Throwable t) {
                t.printStackTrace();
                return null;
            }
        }

        @NotNull
        @ApiStatus.Internal
        public MethodHandle handle0() throws NoSuchMethodException, IllegalAccessException {
            return parent.getLookup().findConstructor(parent.get(), methodType(void.class, parent.getRuntime().getClasses(parameters)));
        }

        /**
         * Sets the modifiers for the constructor represented by this AConstructor.
         *
         * @param modifiers the modifiers to set for the constructor
         * @return          this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AConstructor<T> mods(@MagicConstant(flagsFromClass = Modifier.class) int modifiers) {
            return mods(decompose(modifiers));
        }

        /**
         * Sets the modifiers for the constructor represented by this AConstructor.
         *
         * @param modifiers the modifiers to set for the constructor
         * @return          this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AConstructor<T> mods(@MagicConstant(valuesFromClass = Modifier.class) int... modifiers) {
            this.modifiers = modifiers;
            return this;
        }

        /**
         * Sets the parameters for the constructor represented by this AConstructor.
         *
         * @param parameters the parameters to set for the constructor
         * @return           this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AConstructor<T> params(@NotNull Object... parameters) {
            this.parameters = parameters;
            return this;
        }

        @Override
        public String toString() {
            return (modifiers.length == 0 ? "" : format(modifiers) + " ") + parent + "(" + format(parameters) + ")";
        }

        /**
         * Converts this AConstructor instance to a {@link Reference} object,
         * representing the constructor in a more abstract way.
         *
         * @return a {@link Reference} object representing the constructor
         */
        @NotNull
        public Reference toReference() {
            return Reference.constructor(parent, parameters);
        }
    }

    /**
     * Represents a method of a class in the runtime environment, providing methods for invocation and member lookup.
     */
    public static class AMethod implements AMember {

        private final AClass<?> parent;
        private int[] modifiers = new int[0];
        private Object type;
        private String name;
        private Object[] parameters = new Object[0];

        private boolean staticMod;
        private Method method;

        /**
         * Constructs a new AMethod instance with the specified parent class.
         *
         * @param parent the parent AClass representing the class for which this method is defined
         */
        public AMethod(@NotNull AClass<?> parent) {
            this.parent = parent;
        }

        /**
         * Checks if the method represented by this AMethod is static.
         *
         * @return true if the method is static, false otherwise
         */
        public boolean isStatic() {
            return staticMod;
        }

        /**
         * Returns the parameters of the method represented by this AMethod.
         *
         * @return an array of types ({@link AClass}, {@link Class}, or {@link String}) representing the parameters of the method
         */
        @NotNull
        public Object[] getParameters() {
            return parameters;
        }

        /**
         * Retrieves the {@link Method} object represented by this AMethod, matching the specified return type, name, parameters, and modifiers.
         *
         * @return the {@link Method} object for the method
         * @throws IllegalStateException if no matching method is found
         */
        @UnknownNullability
        public Method get() throws IllegalStateException {
            if (parent.parent.isLocked()) {
                return null;
            }
            if (method == null) {
                Method currentMethod = null;
                int currentScore = 0;

                final Class<?> type;
                final String name;
                final Class<?>[] parameters;
                final Reference reference = parent.getRuntime().map(toReference());
                if (reference != null) {
                    type = parent.getRuntime().getClass(reference.getType());
                    name = reference.getName();
                    parameters = parent.getRuntime().getClasses(reference.getParameters());
                } else {
                    type = parent.getRuntime().getClass(this.type);
                    name = this.name;
                    parameters = parent.getRuntime().getClasses(this.parameters);
                }

                for (Method method : parent.get().getDeclaredMethods()) {
                    final int score = score(method, type, name, parameters);
                    if (score > currentScore) {
                        currentMethod = method;
                        currentScore = score;
                    }
                }

                if (currentMethod == null) {
                    throw new IllegalStateException("Cannot find any method matching '" + this + "' inside class " + parent);
                }

                try {
                    currentMethod.setAccessible(true);
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }

                method = currentMethod;
                debug(() -> "\u001B[0;30;42m FOUND  AS \u001B[0m " + Reference.valueOf(method));
            }
            return method;
        }

        /**
         * Invokes the method represented by this AMethod.
         *
         * @return the result of invoking the method
         * @param <T> the expected return type of the method
         * @throws RuntimeException if the method cannot be invoked or if an exception occurs during invocation
         */
        @UnknownNullability
        public <T> T invoke() {
            return Lookup.invoke(handle());
        }

        /**
         * Invokes the method represented by this AMethod, using the specified instance if the method is not static.
         *
         * @param instance the instance to invoke the method on, or null if the method is static
         * @return         the result of invoking the method
         * @param <T> the expected return type of the method
         * @throws RuntimeException if the method cannot be invoked or if an exception occurs during invocation
         */
        @UnknownNullability
        public <T> T invoke(@Nullable Object instance) {
            return Lookup.invoke(handle(), instance);
        }

        /**
         * Calculates a score for the similarity between a method and a set of attributes (return type, name, parameters, and modifiers),
         *
         * @param method     the method to score
         * @param type       the return type to compare against the method's return type
         * @param name       the name to compare against the method's name
         * @param parameters the parameters to compare against the method's parameter types
         * @return           the similarity score, where higher values indicate greater similarity
         */
        protected int score(@NotNull Method method, @NotNull Class<?> type, @NotNull String name, @NotNull Class<?>[] parameters) {
            if (Modifier.isStatic(method.getModifiers()) != staticMod || method.getParameterCount() != parameters.length) {
                return 0;
            } else if (method.getName().equals(name)) {
                if (Arrays.equals(method.getParameterTypes(), parameters)) {
                    return Integer.MAX_VALUE;
                }
                final int score = Lookup.score(parameters, method.getParameterTypes());
                if (score > 0) {
                    return Integer.MAX_VALUE / 2 + score;
                } else {
                    return 0;
                }
            } else {
                int score = Lookup.score(parameters, method.getParameterTypes());
                if (score == 0) {
                    return 0;
                }
                score += Lookup.score(type, method.getReturnType());
                score += Lookup.score(modifiers, method.getModifiers());
                return score;
            }
        }

        /**
         * Retrieves a {@link MethodHandle} for the method represented by this AMethod,
         * allowing for invocation of the method.
         *
         * @return a {@link MethodHandle} for the method, or null if the caller class is locked
         * @throws RuntimeException if the method handle cannot be created due to access restrictions or if an exception occurs
         */
        @UnknownNullability
        public MethodHandle handle() {
            if (parent.parent.isLocked()) {
                return null;
            }
            final Reference reference = parent.getRuntime().map(toReference());
            final String name;
            if (reference != null) {
                name = reference.getName();
            } else {
                name = this.name;
            }
            try {
                try {
                    if (staticMod) {
                        return parent.getLookup().findStatic(parent.get(), name, methodType(parent.getRuntime().getClass(type), parent.getRuntime().getClasses(parameters)));
                    } else {
                        return parent.getLookup().findVirtual(parent.get(), name, methodType(parent.getRuntime().getClass(type), parent.getRuntime().getClasses(parameters)));
                    }
                } catch (IllegalAccessException | NoSuchMethodException e) {
                    debug(() -> (e instanceof IllegalAccessException ? "\u001B[0;30;43m NO ACCESS " : "\u001B[0;37;41m NOT FOUND ") + "\u001B[0m " + (modifiers.length == 0 ? "" : format(modifiers) + " ") + (reference != null ? reference : this.toReference()));
                    return MethodHandles.lookup().unreflect(get());
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }

        /**
         * Sets the modifiers for the method represented by this AMethod.
         *
         * @param modifiers the modifiers to set for the method
         * @return          this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AMethod mods(@MagicConstant(flagsFromClass = Modifier.class) int modifiers) {
            return mods(decompose(modifiers));
        }

        /**
         * Sets the modifiers for the method represented by this AMethod.
         *
         * @param modifiers the modifiers to set for the method
         * @return          this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AMethod mods(@MagicConstant(valuesFromClass = Modifier.class) int... modifiers) {
            this.modifiers = modifiers;
            this.staticMod = false;
            for (int mod : modifiers) {
                if (mod == Modifier.STATIC) {
                    this.staticMod = true;
                    break;
                }
            }
            return this;
        }

        /**
         * Sets the return type for the method represented by this AMethod.
         *
         * @param type the return type to set for the method
         * @return     this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AMethod type(@NotNull Object type) {
            this.type = type;
            return this;
        }

        /**
         * Sets the name for the method represented by this AMethod.
         *
         * @param name the name to set for the method
         * @return     this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AMethod name(@NotNull String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the parameters for the method represented by this AMethod.
         *
         * @param parameters the parameters to set for the method
         * @return           this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AMethod params(@NotNull Object... parameters) {
            this.parameters = parameters;
            return this;
        }

        @Override
        public String toString() {
            return (modifiers.length == 0 ? "" : format(modifiers) + " ") + format(type) + " " + name + "(" + format(parameters) + ")";
        }

        /**
         * Converts this AMethod instance to a {@link Reference} object,
         * representing the method in a more abstract way.
         *
         * @return a {@link Reference} object representing the method
         */
        @NotNull
        public Reference toReference() {
            return Reference.method(parent, type, name, parameters);
        }
    }

    /**
     * Represents a field of a class in the runtime environment, providing methods for access and member lookup.
     */
    public static class AField implements AMember {

        private final AClass<?> parent;
        private int[] modifiers = new int[0];
        private Object type;
        private String name;

        private boolean staticMod;
        private Field field;

        /**
         * Constructs a new AField instance with the specified parent class.
         *
         * @param parent the parent AClass representing the class for which this field is defined
         */
        public AField(@NotNull AClass<?> parent) {
            this.parent = parent;
        }

        /**
         * Checks if the field represented by this AField is static.
         *
         * @return true if the field is static, false otherwise
         */
        public boolean isStatic() {
            return staticMod;
        }

        /**
         * Retrieves the {@link Field} object represented by this AField, matching the specified type, name, and modifiers.
         *
         * @return the {@link Field} object for the field
         * @throws IllegalStateException if no matching field is found
         */
        @UnknownNullability
        public Field get() throws IllegalStateException {
            if (parent.parent.isLocked()) {
                return null;
            }
            if (field == null) {
                Field currentField = null;
                int currentScore = 0;

                final Class<?> type;
                final String name;
                final Reference reference = parent.getRuntime().map(toReference());
                if (reference != null) {
                    type = parent.getRuntime().getClass(reference.getType());
                    name = reference.getName();
                } else {
                    type = parent.getRuntime().getClass(this.type);
                    name = this.name;
                }

                for (Field field : parent.get().getDeclaredFields()) {
                    final int score = score(field, type, name);
                    if (score > currentScore) {
                        currentField = field;
                        currentScore = score;
                    }
                }

                if (currentField == null) {
                    throw new IllegalStateException("Cannot find any field matching '" + this + "' inside class " + parent);
                }

                try {
                    currentField.setAccessible(true);
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }

                field = currentField;
                debug(() -> "\u001B[0;30;42m FOUND  AS \u001B[0m " + Reference.valueOf(field));
            }
            return field;
        }

        /**
         * Retrieves the value of the field represented by this AField.
         *
         * @return the value of the field
         * @param <T> the expected type of the field value
         * @throws RuntimeException if the field cannot be accessed or if an exception occurs during access
         */
        @UnknownNullability
        public <T> T getValue() {
            return Lookup.invoke(getter());
        }

        /**
         * Retrieves the value of the field represented by this AField from the specified instance.
         *
         * @param instance the instance from which to retrieve the field value
         * @return         the value of the field
         * @param <T> the expected type of the field value
         * @throws RuntimeException if the field cannot be accessed or if an exception occurs during access
         */
        @UnknownNullability
        public <T> T getValue(@Nullable Object instance) {
            return Lookup.invoke(getter(), instance);
        }

        /**
         * Sets the value of the field represented by this AField.
         *
         * @param value the value to set for the field
         * @throws RuntimeException if the field cannot be accessed or if an exception occurs during access
         */
        public void setValue(@Nullable Object value) {
            Lookup.invoke(setter(), null, value);
        }

        /**
         * Sets the value of the field represented by this AField for the specified instance.
         *
         * @param instance the instance for which to set the field value
         * @param value    the value to set for the field
         * @throws RuntimeException if the field cannot be accessed or if an exception occurs during access
         */
        public void setValue(@Nullable Object instance, @Nullable Object value) {
            Lookup.invoke(setter(), instance, value);
        }

        /**
         * Calculates a score for the similarity between a field and a set of attributes (type, name, and modifiers),
         *
         * @param field the field to score
         * @param type  the type to compare against the field's type
         * @param name  the name to compare against the field's name
         * @return      the similarity score, where higher values indicate greater similarity
         */
        protected int score(@NotNull Field field, @NotNull Class<?> type, @NotNull String name) {
            if (Modifier.isStatic(field.getModifiers()) != staticMod) {
                return 0;
            } else if (field.getName().equals(name)) {
                if (field.getType().equals(type)) {
                    return Integer.MAX_VALUE;
                }
                final int score = Lookup.score(type, field.getType());
                if (score > 0) {
                    return Integer.MAX_VALUE / 2 + score;
                } else {
                    return 0;
                }
            } else {
                int score = Lookup.score(type, field.getType());
                if (score == 0) {
                    return 0;
                }
                score += Lookup.score(modifiers, field.getModifiers());
                return score;
            }
        }

        /**
         * Retrieves a {@link MethodHandle} for the getter of the field represented by this AField,
         * allowing for access to the field's value.
         *
         * @return a {@link MethodHandle} for the getter of the field, or null if the caller class is locked
         * @throws RuntimeException if the method handle cannot be created due to access restrictions or if an exception occurs
         */
        @UnknownNullability
        public MethodHandle getter() {
            if (parent.parent.isLocked()) {
                return null;
            }
            final Reference reference = parent.getRuntime().map(toReference());
            final String name;
            if (reference != null) {
                name = reference.getName();
            } else {
                name = this.name;
            }
            try {
                try {
                    if (staticMod) {
                        return parent.getLookup().findStaticGetter(parent.get(), name, parent.getRuntime().getClass(type));
                    } else {
                        return parent.getLookup().findGetter(parent.get(), name, parent.getRuntime().getClass(type));
                    }
                } catch (IllegalAccessException | NoSuchFieldException e) {
                    debug(() -> (e instanceof IllegalAccessException ? "\u001B[0;30;43m NO ACCESS " : "\u001B[0;37;41m NOT FOUND ") + "\u001B[0m " + (modifiers.length == 0 ? "" : format(modifiers) + " ") + (reference != null ? reference : this.toReference()));
                    return MethodHandles.lookup().unreflectGetter(get());
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }

        /**
         * Retrieves the value of the field represented by this AField.<br>
         * Using the getter method handle to access the field value.
         *
         * @return the value of the field
         * @param <T> the expected type of the field value
         * @throws RuntimeException if the field cannot be accessed or if an exception occurs during access
         */
        @UnknownNullability
        public <T> T getterValue() {
            final MethodHandle getter = getter();
            if (getter == null) {
                return null;
            }
            return Lookup.invoke(getter);
        }

        /**
         * Retrieves the value of the field represented by this AField from the specified instance.<br>
         * Using the getter method handle to access the field value.
         *
         * @param instance the instance from which to retrieve the field value
         * @return         the value of the field
         * @param <T> the expected type of the field value
         * @throws RuntimeException if the field cannot be accessed or if an exception occurs during access
         */
        @UnknownNullability
        public <T> T getterValue(@Nullable Object instance) {
            final MethodHandle getter = getter();
            if (getter == null) {
                return null;
            }
            return Lookup.invoke(getter, instance);
        }

        /**
         * Retrieves a {@link MethodHandle} for the setter of the field represented by this AField,
         * allowing for modification of the field's value.
         *
         * @return a {@link MethodHandle} for the setter of the field, or null if the caller class is locked
         * @throws RuntimeException if the method handle cannot be created due to access restrictions or if an exception occurs
         */
        @UnknownNullability
        public MethodHandle setter() {
            if (parent.parent.isLocked()) {
                return null;
            }
            final Reference reference = parent.getRuntime().map(toReference());
            final String name;
            if (reference != null) {
                name = reference.getName();
            } else {
                name = this.name;
            }
            try {
                try {
                    if (staticMod) {
                        return parent.getLookup().findStaticSetter(parent.get(), name, parent.getRuntime().getClass(type));
                    } else {
                        return parent.getLookup().findSetter(parent.get(), name, parent.getRuntime().getClass(type));
                    }
                } catch (IllegalAccessException | NoSuchFieldException e) {
                    debug(() -> (e instanceof IllegalAccessException ? "\u001B[0;30;43m NO ACCESS " : "\u001B[0;37;41m NOT FOUND ") + "\u001B[0m " + (modifiers.length == 0 ? "" : format(modifiers) + " ") + (reference != null ? reference : this.toReference()));
                    return MethodHandles.lookup().unreflectSetter(get());
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }

        /**
         * Sets the value of the field represented by this AField.<br>
         * Using the setter method handle to modify the field value.
         *
         * @param value the value to set for the field
         * @throws RuntimeException if the field cannot be accessed or if an exception occurs during access
         */
        public void setterValue(@Nullable Object value) {
            final MethodHandle setter = setter();
            if (setter == null) {
                return;
            }
            Lookup.invoke(setter, null, value);
        }

        /**
         * Sets the value of the field represented by this AField for the specified instance.<br>
         * Using the setter method handle to modify the field value.
         *
         * @param instance the instance for which to set the field value
         * @param value    the value to set for the field
         * @throws RuntimeException if the field cannot be accessed or if an exception occurs during access
         */
        public void setterValue(@Nullable Object instance, @Nullable Object value) {
            final MethodHandle setter = setter();
            if (setter == null) {
                return;
            }
            Lookup.invoke(setter, instance, value);
        }

        /**
         * Sets the modifiers for the field represented by this AField.
         *
         * @param modifiers the modifiers to set for the field
         * @return          this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AField mods(@MagicConstant(flagsFromClass = Modifier.class) int modifiers) {
            return mods(decompose(modifiers));
        }

        /**
         * Sets the modifiers for the field represented by this AField.
         *
         * @param modifiers the modifiers to set for the field
         * @return          this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AField mods(@MagicConstant(valuesFromClass = Modifier.class) int... modifiers) {
            this.modifiers = modifiers;
            this.staticMod = false;
            for (int mod : modifiers) {
                if (mod == Modifier.STATIC) {
                    this.staticMod = true;
                    break;
                }
            }
            return this;
        }

        /**
         * Sets the type for the field represented by this AField.
         *
         * @param type the type to set for the field
         * @return     this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AField type(@NotNull Object type) {
            this.type = type;
            return this;
        }

        /**
         * Sets the name for the field represented by this AField.
         *
         * @param name the name to set for the field
         * @return     this instance
         */
        @NotNull
        @Contract("_ -> this")
        public AField name(@NotNull String name) {
            this.name = name;
            return this;
        }

        @Override
        public String toString() {
            return (modifiers.length == 0 ? "" : format(modifiers) + " ") + format(type) + " " + name;
        }

        /**
         * Converts this AField instance to a {@link Reference} object,
         * representing the field in a more abstract way.
         *
         * @return a {@link Reference} object representing the field
         */
        @NotNull
        public Reference toReference() {
            return Reference.field(parent, type, name);
        }
    }

    @NotNull
    private static String simpleName(@NotNull String name) {
        if (name.contains(".")) {
            return name.substring(name.lastIndexOf('.') + 1);
        } else {
            return name;
        }
    }

    // Method taken from saicone/types, licensed under MIT License
    @NotNull
    private static Class<?> arrayType(@NotNull Class<?> componentType) throws ClassNotFoundException {
        // This can be simplified by using Class#descriptorString().replace('/', '.') from Java +12
        if (componentType.isArray()) {
            return Class.forName("[" + componentType.getName());
        } else if (componentType.isPrimitive()) {
            // This can be simplified by using Wrapper#forPrimitiveType() from sun API
            if (componentType == long.class) {
                return Class.forName("[J");
            } else if (componentType == boolean.class) {
                return Class.forName("[Z");
            } else {
                return Class.forName("[" + Character.toUpperCase(componentType.getSimpleName().charAt(0)));
            }
        } else {
            return Class.forName("[L" + componentType.getName() + ";");
        }
    }

    private static int[] decompose(int modifiers) {
        final List<Integer> list = new ArrayList<>();
        while (modifiers != 0) {
            int bit = modifiers & -modifiers;
            list.add(bit);
            modifiers ^= bit;
        }
        final int[] array = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i);
        }
        return array;
    }

    @NotNull
    private static String format(@NotNull Object type) {
        if (type instanceof Class) {
            return ((Class<?>) type).getName();
        } else {
            return String.valueOf(type);
        }
    }

    @NotNull
    private static String format(@NotNull Object[] types) {
        final StringJoiner joiner = new StringJoiner(", ");
        for (Object type : types) {
            if (type instanceof Class) {
                joiner.add(((Class<?>) type).getName());
            } else {
                joiner.add(String.valueOf(type));
            }
        }
        return joiner.toString();
    }

    @NotNull
    private static String format(int[] modifiers) {
        final StringJoiner joiner = new StringJoiner(" ");
        for (int modifier : modifiers) {
            joiner.add(format(modifier));
        }
        return joiner.toString();
    }

    @NotNull
    private static String format(int modifier) {
        switch (modifier) {
            case Modifier.PUBLIC:
                return "public";
            case Modifier.PRIVATE:
                return "private";
            case Modifier.PROTECTED:
                return "protected";
            case Modifier.STATIC:
                return "static";
            case Modifier.FINAL:
                return "final";
            case Modifier.SYNCHRONIZED:
                return "synchronized";
            case Modifier.VOLATILE:
                return "volatile";
            case Modifier.TRANSIENT:
                return "transient";
            case Modifier.NATIVE:
                return "native";
            case Modifier.INTERFACE:
                return "interface";
            case Modifier.ABSTRACT:
                return "abstract";
            case Modifier.STRICT:
                return "strictfp";
            default:
                return "";
        }
    }
}
