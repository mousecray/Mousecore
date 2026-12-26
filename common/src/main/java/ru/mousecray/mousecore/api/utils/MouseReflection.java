/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.utils;

import ru.mousecray.mousecore.api.VariableValue;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;
import sun.misc.Unsafe;

import javax.annotation.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class MouseReflection {
    private static final Unsafe UNSAFE;

    static {
        Unsafe unsafe = null;
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            unsafe = (Unsafe) field.get(null);
        } catch (Exception ignored) { }
        UNSAFE = unsafe;
    }

    private final           Class<?>    clazz;
    @Nullable private final MouseLogger logger;

    private MouseReflection(Class<?> clazz, @Nullable MouseLogger logger) {
        this.clazz = clazz;
        this.logger = logger;
    }

    public static MouseReflection prepare(Class<?> clazz, @Nullable MouseLogger logger) { return new MouseReflection(clazz, logger); }
    public static MouseReflection prepare(Class<?> clazz)                               { return prepare(clazz, null); }

    @SuppressWarnings("unchecked")
    public <T> List<T> getPublicStaticFields() {
        List<T> result = new ArrayList<>();
        for (Field field : clazz.getFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                field.trySetAccessible();
                try {
                    result.add((T) field.get(null));
                } catch (IllegalAccessException e) {
                    if (logger != null) logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log("While getting fields an error occurring");
                    throw new RuntimeException(e);
                }
            }
        }
        return result;
    }

    public static <T> VariableValue<T> newInstance(Class<T> clazz, @Nullable MouseLogger logger) {
        try {
            Constructor<T> constructor = clazz.getDeclaredConstructor();
            constructor.trySetAccessible();
            return VariableValue.create(constructor.newInstance());
        } catch (Exception e) {
            if (logger != null) logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log("While creating instance an error occurring");
            return VariableValue.create();
        }
    }

    @SuppressWarnings("unchecked")
    public static <T, R> VariableValue<R> getField(
            Class<? extends T> clazz, Class<R> fieldType,
            String fieldName, @Nullable T instance,
            @Nullable MouseLogger logger
    ) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            if (!fieldType.isAssignableFrom(field.getType())) {
                throw new RuntimeException(
                        "Field '" + fieldName + "' found, but that type incompatible. Actual type '" +
                                field.getType() + "'; Expected type '" + fieldType + "'"
                );
            }

            if (!field.trySetAccessible()) {
                return VariableValue.create((R) getFieldViaUnsafe(field, instance));
            }
            return VariableValue.create((R) field.get(instance));
        } catch (Exception e) {
            if (logger != null) logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log("While getting field occur error");
            return VariableValue.create();
        }
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static <T, D> boolean setField(
            Class<? extends T> clazz, Class<D> fieldType,
            String fieldName, @Nullable T instance, @Nullable D value,
            @Nullable MouseLogger logger
    ) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            if (field.getType() != fieldType) {
                throw new RuntimeException(
                        "Field '" + fieldName + "' found, but that type incompatible. Actual type '" +
                                field.getType() + "'; Expected type '" + fieldType + "'"
                );
            }

            boolean accessible = field.trySetAccessible();

            if (Modifier.isFinal(field.getModifiers()) || !accessible) setFieldViaUnsafe(field, instance, value);
            else field.set(instance, value);
            return true;
        } catch (Exception e) {
            if (logger != null) logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log("While setting field occur error");
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public static <T> T createInterfaceProxy(
            T target, Class<T> primaryInterface,
            BiConsumer<String, Object[]> beforeInvoke,
            @Nullable MouseLogger logger
    ) {
        try {
            Class<?>[] interfaces = collectInterfaces(target.getClass(), primaryInterface);
            return (T) Proxy.newProxyInstance(
                    target.getClass().getClassLoader(),
                    interfaces,
                    (proxyObj, method, args) -> {
                        beforeInvoke.accept(method.getName(), args);
                        try {
                            return method.invoke(target, args);
                        } catch (InvocationTargetException e) {
                            throw e.getCause() != null ? e.getCause() : e;
                        }
                    }
            );
        } catch (Throwable t) {
            if (logger != null) logger.atFatal(t).withPrefix(LogPrefixes.REFLECTION).log("While creating interface proxy error occurring");
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public static <A> List<ConsumerBinding<A>> scanOverriddenConsumers(
            Class<?> targetInterface,
            Object instance,
            Class<A> argBaseType,
            @Nullable Class<?> ignoredDeclaringClass,
            @Nullable MouseLogger logger
    ) {
        List<ConsumerBinding<A>> bindings     = new ArrayList<>();
        Class<?>                 implClass    = instance.getClass();
        MethodHandles.Lookup     publicLookup = MethodHandles.publicLookup();
        MethodType               consumerType = MethodType.methodType(void.class, Object.class);

        for (Method method : targetInterface.getMethods()) {
            if (method.getDeclaringClass() == Object.class) continue;
            if (ignoredDeclaringClass != null && method.getDeclaringClass() == ignoredDeclaringClass) continue;
            if (method.isBridge() || method.isSynthetic() || Modifier.isStatic(method.getModifiers())) continue;
            if (method.getParameterCount() != 1 || method.getReturnType() != void.class) continue;

            Class<?> paramType = method.getParameterTypes()[0];
            if (!argBaseType.isAssignableFrom(paramType)) continue;

            try {
                Method resolved = implClass.getMethod(method.getName(), paramType);
                if (resolved.getDeclaringClass() == method.getDeclaringClass()) continue;

                MethodHandle baseHandle;
                try {
                    baseHandle = publicLookup.unreflect(method);
                } catch (IllegalAccessException e) {
                    MethodHandles.Lookup privateLookup = MethodHandles.privateLookupIn(method.getDeclaringClass(), MethodHandles.lookup());
                    baseHandle = privateLookup.unreflect(method);
                }

                MethodHandle bound = baseHandle.bindTo(instance).asType(consumerType);
                Consumer<A> invoker = arg -> {
                    try {
                        bound.invokeExact(arg);
                    } catch (RuntimeException | Error ex) {
                        throw ex;
                    } catch (Throwable ex) {
                        throw new RuntimeException(ex);
                    }
                };
                bindings.add(new ConsumerBinding<>((Class<? extends A>) paramType, invoker));
            } catch (Exception e) {
                if (logger != null) {
                    logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log(
                            "Failed to bind overridden method '{0}' on '{1}'",
                            method.getName(),
                            implClass.getName()
                    );
                }
            }
        }
        return bindings;
    }

    private static Class<?>[] collectInterfaces(Class<?> clazz, Class<?> primaryInterface) {
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        interfaces.add(primaryInterface);
        Class<?> current = clazz;
        while (current != null) {
            for (Class<?> iface : current.getInterfaces()) {
                collectInterfaceHierarchy(iface, interfaces);
            }
            current = current.getSuperclass();
        }
        return interfaces.toArray(new Class<?>[0]);
    }

    private static void collectInterfaceHierarchy(Class<?> iface, Set<Class<?>> out) {
        if (out.add(iface)) {
            for (Class<?> parent : iface.getInterfaces()) {
                collectInterfaceHierarchy(parent, out);
            }
        }
    }

    private static Object getFieldViaUnsafe(Field field, @Nullable Object instance) throws UnsupportedOperationException {
        if (UNSAFE == null) {
            throw new UnsupportedOperationException("sun.misc.Unsafe is not available to read fields in this environment");
        }

        boolean isStatic = Modifier.isStatic(field.getModifiers());
        Object  base     = isStatic ? UNSAFE.staticFieldBase(field) : instance;
        long    offset   = isStatic ? UNSAFE.staticFieldOffset(field) : UNSAFE.objectFieldOffset(field);

        Class<?> type = field.getType();
        if (!type.isPrimitive()) return UNSAFE.getObject(base, offset);
        else if (type == int.class) return UNSAFE.getInt(base, offset);
        else if (type == boolean.class) return UNSAFE.getBoolean(base, offset);
        else if (type == long.class) return UNSAFE.getLong(base, offset);
        else if (type == float.class) return UNSAFE.getFloat(base, offset);
        else if (type == double.class) return UNSAFE.getDouble(base, offset);
        else if (type == byte.class) return UNSAFE.getByte(base, offset);
        else if (type == short.class) return UNSAFE.getShort(base, offset);
        else if (type == char.class) return UNSAFE.getChar(base, offset);
        return null;
    }

    private static void setFieldViaUnsafe(Field field, @Nullable Object instance, @Nullable Object value) throws UnsupportedOperationException {
        if (UNSAFE == null) {
            throw new UnsupportedOperationException("sun.misc.Unsafe is not available to modify final fields in this environment");
        }

        boolean isStatic = Modifier.isStatic(field.getModifiers());
        Object  base     = isStatic ? UNSAFE.staticFieldBase(field) : instance;
        long    offset   = isStatic ? UNSAFE.staticFieldOffset(field) : UNSAFE.objectFieldOffset(field);

        Class<?> type = field.getType();
        if (!type.isPrimitive()) UNSAFE.putObjectVolatile(base, offset, value);
        else if (type == int.class) UNSAFE.putInt(base, offset, value != null ? (Integer) value : 0);
        else if (type == boolean.class) UNSAFE.putBoolean(base, offset, value != null ? (Boolean) value : false);
        else if (type == long.class) UNSAFE.putLong(base, offset, value != null ? (Long) value : 0L);
        else if (type == float.class) UNSAFE.putFloat(base, offset, value != null ? (Float) value : 0.0F);
        else if (type == double.class) UNSAFE.putDouble(base, offset, value != null ? (Double) value : 0.0);
        else if (type == byte.class) UNSAFE.putByte(base, offset, value != null ? (Byte) value : (byte) 0);
        else if (type == short.class) UNSAFE.putShort(base, offset, value != null ? (Short) value : (short) 0);
        else if (type == char.class) UNSAFE.putChar(base, offset, value != null ? (Character) value : '\0');
    }

    @SuppressWarnings("UnusedReturnValue")
    public static <T> boolean invokeMethod(
            Class<? extends T> clazz,
            String methodName, @Nullable T instance,
            @Nullable MouseLogger logger
    ) {
        try {
            Method method = clazz.getDeclaredMethod(methodName);
            method.trySetAccessible();
            method.invoke(instance);
            return true;
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            if (logger != null) logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log("While invoke method error occurring");
            return false;
        }
    }

    public static <T, D> boolean invokeMethod(
            Class<? extends T> clazz, Class<D> parType,
            String methodName, @Nullable T instance, @Nullable D par,
            @Nullable MouseLogger logger
    ) {
        try {
            Method method = clazz.getDeclaredMethod(methodName, parType);
            method.trySetAccessible();
            method.invoke(instance, par);
            return true;
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            if (logger != null) logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log("While invoke method error occurring");
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public static <T, R> VariableValue<R> invokeMethod(
            Class<? extends T> clazz, Class<R> returnType,
            String methodName, @Nullable T instance,
            @Nullable MouseLogger logger
    ) {
        try {
            Method method = clazz.getDeclaredMethod(methodName);
            if (method.getReturnType() == returnType) {
                method.trySetAccessible();
                return VariableValue.create((R) method.invoke(instance));
            } else {
                throw new RuntimeException("Method '" + methodName + "' found, but that return type incompatible. Actual type '" +
                        method.getReturnType() + "'; Expected type '" + returnType + "'");
            }
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            if (logger != null) logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log("While invoke method error occurring");
            return VariableValue.create();
        }
    }

    @SuppressWarnings("unchecked")
    public static <T, D, R> VariableValue<R> invokeMethod(
            Class<? extends T> clazz, Class<D> parType, Class<R> returnType,
            String methodName, @Nullable T instance, @Nullable D par,
            @Nullable MouseLogger logger
    ) {
        try {
            Method method = clazz.getDeclaredMethod(methodName, parType);
            if (method.getReturnType() == returnType) {
                method.trySetAccessible();
                return VariableValue.create((R) method.invoke(instance, par));
            } else {
                throw new RuntimeException("Method '" + methodName + "' found, but that return type incompatible. Actual type '" +
                        method.getReturnType() + "'; Expected type '" + returnType + "'");
            }
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            if (logger != null) logger.atFatal(e).withPrefix(LogPrefixes.REFLECTION).log("While invoke method error occurring");
            return VariableValue.create();
        }
    }

    public record ConsumerBinding<A>(Class<? extends A> argType, Consumer<A> invoker) { }
}