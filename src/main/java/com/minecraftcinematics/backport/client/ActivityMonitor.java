package com.minecraftcinematics.backport.client;

import com.minecraftcinematics.backport.config.CinemaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ActivityMonitor {
    private static int idleTicks = 0;
    private static double lastMouseX = -1;
    private static double lastMouseY = -1;
    private static boolean mouseLocked = false;

    public static boolean isMouseLocked() {
        return mouseLocked;
    }

    public static void toggleMouseLock(Minecraft mc) {
        mouseLocked = !mouseLocked;
        if (mc.player != null) {
            String key = mouseLocked
                    ? "message.minecraftcinematics.mouse_lock_on"
                    : "message.minecraftcinematics.mouse_lock_off";
            mc.player.displayClientMessage(Component.translatable(key), true);
        }
    }

    public static void resetTimer() {
        idleTicks = 0;
    }

    public static void onKeyboardMovement(Minecraft mc) {
        idleTicks = 0;
        if (SceneDirector.isActive()) {
            SceneDirector.ControlMode mode = SceneDirector.getControlMode();
            if (mode == SceneDirector.ControlMode.AUTO || mode == SceneDirector.ControlMode.SEMI_AUTO) {
                SceneDirector.stop(mc);
            }
        }
    }

    public static void onMouseActivity(Minecraft mc) {
        if (SceneDirector.isActive()) {
            if (mouseLocked) {
                return;
            }
            if (SceneDirector.getControlMode() == SceneDirector.ControlMode.AUTO) {
                SceneDirector.stop(mc);
            }
        }
        idleTicks = 0;
    }


    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.isPaused() || mc.screen != null) {
            idleTicks = 0;
            return;
        }

        double mx = mc.mouseHandler.xpos();
        double my = mc.mouseHandler.ypos();
        if (lastMouseX >= 0 && (Math.abs(mx - lastMouseX) > 1.0 || Math.abs(my - lastMouseY) > 1.0)) {
            onMouseActivity(mc);
        }
        lastMouseX = mx;
        lastMouseY = my;

        if (!SceneDirector.isActive()) {
            idleTicks++;
            int thresholdTicks = CinemaConfig.AFK_TIMEOUT_SECONDS.get() * 20;
            if (idleTicks >= thresholdTicks) {
                SceneDirector.startAuto(mc);
            }
        }
    }
}