package io.github.thebusybiscuit.mobcapturer.utils;

import java.lang.reflect.InvocationTargetException;

import javax.annotation.Nullable;

import lombok.experimental.UtilityClass;

/**
 * Reflection utilities used for backward compatibility.
 * Other plugins should not use this class.
 */
@UtilityClass
@SuppressWarnings("unchecked")
public final class ReflectionUtils {

    @Nullable
    public static Object invoke(Object instance, String methodName, Object... args) {
        // Match by name and assignability. Looking up the exact runtime class of the arguments
        // fails on 1.21+, where Cat.Type / Frog.Variant / Villager.Profession are interfaces and
        // the constants are instances of CraftBukkit implementation classes.
        for (java.lang.reflect.Method method : instance.getClass().getMethods()) {
            if (!method.getName().equals(methodName) || method.getParameterCount() != args.length) {
                continue;
            }

            Class<?>[] paramTypes = method.getParameterTypes();
            boolean matches = true;
            for (int i = 0; i < args.length; i++) {
                if (args[i] == null ? paramTypes[i].isPrimitive() : !paramTypes[i].isInstance(args[i])) {
                    matches = false;
                    break;
                }
            }

            if (matches) {
                try {
                    method.setAccessible(true);
                    return method.invoke(instance, args);
                } catch (IllegalAccessException | InvocationTargetException | RuntimeException ex) {
                    return null;
                }
            }
        }
        return null;
    }

    @Nullable
    public static Object valueOf(Class<?> clazz, String fieldName) {
        // Registry backed types may stringify as a namespaced key (e.g. "minecraft:tabby")
        String name = fieldName.substring(fieldName.indexOf(':') + 1).toUpperCase(java.util.Locale.ROOT);
        try {
            if (clazz.isEnum()) {
                return Enum.valueOf(clazz.asSubclass(Enum.class), name);
            } else {
                return clazz.getField(name).get(null);
            }
        } catch (Exception x) {
            return null;
        }
    }
}
