package com.godzilla;

import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;

/**
 * Asks Vivecraft whether a player is currently in VR.
 * Uses reflection so this mod builds without Vivecraft's code, and so a
 * Vivecraft update that renames something only breaks THIS file.
 */
public final class VrCheck {
    public enum Result { VR, NOT_VR, UNKNOWN }

    private VrCheck() {}

    public static Result check(ServerPlayer player) {
        // Attempt 1: Vivecraft's public API  (VivecraftAPI.getInstance().isVRPlayer(player))
        Result r = tryApi(player);
        if (r != Result.UNKNOWN) return r;

        // Attempt 2: Vivecraft's server-side helper  (ServerVRPlayers.isVRPlayer(player))
        return tryStatic("org.vivecraft.server.ServerVRPlayers", player);
    }

    private static Result tryApi(ServerPlayer player) {
        try {
            Class<?> api = Class.forName("org.vivecraft.api.VivecraftAPI");
            Object instance = api.getMethod("getInstance").invoke(null);
            Method m = findMethod(api, "isVRPlayer", player);
            if (m == null) return Result.UNKNOWN;
            return Boolean.TRUE.equals(m.invoke(instance, player)) ? Result.VR : Result.NOT_VR;
        } catch (Throwable t) {
            GodzillaMod.LOGGER.debug("Vivecraft API check failed: {}", t.toString());
            return Result.UNKNOWN;
        }
    }

    private static Result tryStatic(String className, ServerPlayer player) {
        try {
            Class<?> c = Class.forName(className);
            Method m = findMethod(c, "isVRPlayer", player);
            if (m == null) return Result.UNKNOWN;
            return Boolean.TRUE.equals(m.invoke(null, player)) ? Result.VR : Result.NOT_VR;
        } catch (Throwable t) {
            GodzillaMod.LOGGER.debug("Vivecraft fallback check failed: {}", t.toString());
            return Result.UNKNOWN;
        }
    }

    private static Method findMethod(Class<?> c, String name, Object arg) {
        for (Method m : c.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 1
                    && m.getParameterTypes()[0].isInstance(arg)) {
                return m;
            }
        }
        return null;
    }
}
