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

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * An object that represents a reference to {@link java.lang.reflect.Member}.
 *
 * @author Rubenicos
 */
public class Reference {

    private static final Map<String, Class<?>> PRIMITIVE = Map.of(
            boolean.class.getName(), boolean.class,
            byte.class.getName(), byte.class,
            short.class.getName(), short.class,
            int.class.getName(), int.class,
            long.class.getName(), long.class,
            char.class.getName(), char.class,
            float.class.getName(), float.class,
            double.class.getName(), double.class,
            void.class.getName(), void.class
    );
    private static final Map<String, Reference> CACHE = new HashMap<>();

    /**
     * Creates a new reference from a string declaration.<br>
     * The string representation of the reference must be in the following format:
     * <pre>
     *     className[#memberName][(parameterType1,parameterType2,...)][:returnType]
     * </pre>
     *
     * @param s the string representation of the reference.
     * @return  a newly generated reference from the string.
     */
    @NotNull
    public static Reference valueOf(@NotNull String s) {
        Reference reference = CACHE.get(s);
        if (reference != null) {
            return reference;
        }

        Object clazz;
        Object type = null;
        String name = null;
        Object[] parameters = null;
        if (s.contains(":")) {
            final int index = s.indexOf(':');
            type = fromString(s.substring(index + 1));
            s = s.substring(0, index);
        }
        if (s.contains("(")) {
            final int index = s.indexOf('(');
            parameters = arrayFromString(s.substring(index + 1));
            s = s.substring(0, index);
        }
        if (s.contains("#")) {
            final int index = s.indexOf('#');
            name = s.substring(index + 1);
            s = s.substring(0, index);
        }
        clazz = fromString(s);

        reference = new Reference(clazz, type, name, parameters);
        CACHE.put(s, reference);
        return reference;
    }

    /**
     * Creates a new reference to an existing class.
     *
     * @param clazz the class object.
     * @return      a newly generated reference to the class.
     */
    @NotNull
    public static Reference valueOf(@NotNull Class<?> clazz) {
        return new Reference(clazz, null, null, null);
    }

    /**
     * Creates a new reference to an existing constructor.
     *
     * @param constructor the constructor object.
     * @return            a newly generated reference to the constructor.
     */
    @NotNull
    public static Reference valueOf(@NotNull Constructor<?> constructor) {
        return new Reference(constructor.getDeclaringClass(), null, null, constructor.getParameterTypes());
    }

    /**
     * Creates a new reference to an existing method.
     *
     * @param method the method object.
     * @return       a newly generated reference to the method.
     */
    @NotNull
    public static Reference valueOf(@NotNull Method method) {
        return new Reference(method.getDeclaringClass(), method.getReturnType(), method.getName(), method.getParameterTypes());
    }

    /**
     * Creates a new reference to an existing field.
     *
     * @param field the field object.
     * @return      a newly generated reference to the field.
     */
    @NotNull
    public static Reference valueOf(@NotNull Field field) {
        return new Reference(field.getDeclaringClass(), field.getType(), field.getName(), null);
    }

    /**
     * Creates a new reference to a class.
     *
     * @param clazz the class object, can be a {@link Class} or a {@link String} with the class name.
     * @return      a newly generated reference to the class.
     */
    @NotNull
    public static Reference clazz(@NotNull Object clazz) {
        return new Reference(clazz, null, null, null);
    }

    /**
     * Creates a new reference to a constructor.
     *
     * @param clazz      the class object, can be a {@link Class} or a {@link String} with the class name.
     * @param parameters the parameters of the constructor, can be {@link Class} or {@link String} with the class name.
     * @return           a newly generated reference to the constructor.
     */
    @NotNull
    public static Reference constructor(@NotNull Object clazz, @NotNull Object... parameters) {
        return new Reference(clazz, null, null, parameters);
    }

    /**
     * Creates a new reference to a method.
     *
     * @param clazz      the class object, can be a {@link Class} or a {@link String} with the class name.
     * @param type       the return type of the method, can be a {@link Class} or a {@link String} with the class name.
     * @param name       the name of the method.
     * @param parameters the parameters of the method, can be {@link Class} or {@link String} with the class name.
     * @return           a newly generated reference to the method.
     */
    @NotNull
    public static Reference method(@NotNull Object clazz, @NotNull Object type, @NotNull String name, @NotNull Object... parameters) {
        return new Reference(clazz, type, name, parameters);
    }

    /**
     * Creates a new reference to a field.
     *
     * @param clazz the class object, can be a {@link Class} or a {@link String} with the class name.
     * @param type  the type of the field, can be a {@link Class} or a {@link String} with the class name.
     * @param name  the name of the field.
     * @return      a newly generated reference to the field.
     */
    @NotNull
    public static Reference field(@NotNull Object clazz, @NotNull Object type, @NotNull String name) {
        return new Reference(clazz, type, name, null);
    }

    private final Object parent;
    private final Object type;
    private final String name;
    private final Object[] parameters;

    private String str;

    /**
     * Constructs a new reference.
     *
     * @param parent     the parent object.
     * @param type       the type of the reference.
     * @param name       the name of the reference.
     * @param parameters the parameters of the reference.
     */
    protected Reference(@NotNull Object parent, @Nullable Object type, @Nullable String name, @Nullable Object[] parameters) {
        this.parent = parent;
        this.type = type;
        this.name = name;
        this.parameters = parameters;
    }

    /**
     * Checks if this instance is a class reference.
     *
     * @return true if this reference is a class reference.
     */
    public boolean isClass() {
        return type == null && name == null && parameters == null;
    }

    /**
     * Checks if this instance is a constructor reference.
     *
     * @return true if this reference is a constructor reference.
     */
    public boolean isConstructor() {
        return type == null && name == null && parameters != null;
    }

    /**
     * Checks if this instance is a method reference.
     *
     * @return true if this reference is a method reference.
     */
    public boolean isMethod() {
        return type != null && name != null && parameters != null;
    }

    /**
     * Checks if this instance is a field reference.
     *
     * @return true if this reference is a field reference.
     */
    public boolean isField() {
        return type != null && name != null && parameters == null;
    }

    /**
     * Gets the parent object of this reference.
     *
     * @return the parent object.
     */
    @NotNull
    public Object getParent() {
        return parent;
    }

    /**
     * Gets the type of this reference.
     *
     * @return the type of this reference.
     */
    @UnknownNullability
    public Object getType() {
        return type;
    }

    /**
     * Gets the name of this reference.
     *
     * @return the name of this reference.
     */
    @UnknownNullability
    public String getName() {
        return name;
    }

    /**
     * Gets the parameters of this reference.
     *
     * @return the parameters of this reference.
     */
    @UnknownNullability
    public Object[] getParameters() {
        return parameters;
    }

    @Override
    public final boolean equals(Object object) {
        if (!(object instanceof Reference)) return false;

        Reference reference = (Reference) object;
        return toString().equals(reference.toString());
    }

    @Override
    public int hashCode() {
        return toString().hashCode();
    }

    @Override
    public String toString() {
        if (str == null) {
            final StringBuilder builder = new StringBuilder();
            builder.append(toString(parent));
            if (name != null) {
                builder.append("#").append(name);
            }
            if (parameters != null) {
                builder.append(toString(parameters));
            }
            if (type != null) {
                builder.append(":").append(toString(type));
            }
            str = builder.toString();
        }
        return str;
    }

    @NotNull
    private static String toString(@NotNull Object type) {
        if (type instanceof Class) {
            return ((Class<?>) type).getName();
        } else {
            return String.valueOf(type);
        }
    }

    @NotNull
    private static String toString(@NotNull Object[] types) {
        final StringJoiner joiner = new StringJoiner(",", "(", ")");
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
    private static Object fromString(@NotNull String s) {
        final Class<?> primitive = PRIMITIVE.get(s);
        if (primitive != null) {
            return primitive;
        }
        try {
            return Class.forName(s);
        } catch (Throwable t) {
            return s;
        }
    }

    @NotNull
    private static Object[] arrayFromString(@NotNull String s) {
        if (s.length() < 3) {
            return new Object[0];
        }
        s = s.substring(1, s.length() - 1);
        final String[] split = s.split(",");
        final Object[] array = new Object[split.length];
        for (int i = 0; i < split.length; i++) {
            array[i] = fromString(split[i]);
        }
        return array;
    }
}
