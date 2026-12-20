package com.minecraftcinematics.backport.client;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class CameraController {
    private static boolean active = false;
    private static Vec3 prevPos = Vec3.ZERO;
    private static Vec3 currentPos = Vec3.ZERO;
    private static float prevYaw = 0.0F;
    private static float currentYaw = 0.0F;
    private static float prevPitch = 0.0F;
    private static float currentPitch = 0.0F;

    public static boolean isActive() {
        return active;
    }

    public static void activate(Vec3 pos, float yaw, float pitch) {
        active = true;
        cutTo(pos, yaw, pitch);
    }

    public static void deactivate() {
        active = false;
    }

    public static void cutTo(Vec3 pos, float yaw, float pitch) {
        prevPos = pos;
        currentPos = pos;
        prevYaw = yaw;
        currentYaw = yaw;
        prevPitch = pitch;
        currentPitch = pitch;
    }

    public static void update(Vec3 pos, float yaw, float pitch) {
        prevPos = currentPos;
        currentPos = pos;
        prevYaw = currentYaw;
        currentYaw = yaw;
        prevPitch = currentPitch;
        currentPitch = pitch;
    }

    public static Vec3 getInterpolatedPos(float partialTick) {
        return prevPos.lerp(currentPos, partialTick);
    }

    public static float getInterpolatedYaw(float partialTick) {
        return Mth.rotLerp(partialTick, prevYaw, currentYaw);
    }

    public static float getInterpolatedPitch(float partialTick) {
        return Mth.lerp(partialTick, prevPitch, currentPitch);
    }
}
