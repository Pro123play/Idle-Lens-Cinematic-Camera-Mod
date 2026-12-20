package com.minecraftcinematics.backport.client;

import com.minecraftcinematics.backport.config.CinemaConfig;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;

public class SceneDirector {

    public enum TargetMode {
        CLASSIC_CINEMA("mode.minecraftcinematics.target.classic_cinema"),
        PLAYER_ONLY("mode.minecraftcinematics.target.player_only"),
        PLAYER_AND_MOBS("mode.minecraftcinematics.target.player_and_mobs"),
        PLAYER_AND_PROPS("mode.minecraftcinematics.target.player_and_props"),
        MOBS_AND_PROPS_ONLY("mode.minecraftcinematics.target.mobs_and_props_only"),
        MOBS_ONLY("mode.minecraftcinematics.target.mobs_only");

        public final String langKey;
        TargetMode(String langKey) { this.langKey = langKey; }

        public TargetMode next() {
            TargetMode[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    public enum ControlMode {
        AUTO("mode.minecraftcinematics.control.auto"),
        SEMI_AUTO("mode.minecraftcinematics.control.semi_auto"),
        MANUAL("mode.minecraftcinematics.control.manual");

        public final String langKey;
        ControlMode(String langKey) { this.langKey = langKey; }
    }

    private static TargetMode targetMode = TargetMode.CLASSIC_CINEMA;
    private static ControlMode controlMode = ControlMode.AUTO;

    private static boolean active = false;
    private static int ticksRemaining = 0;
    private static int elapsedTicks = 0;
    private static float motionPhase = 0.0F;

    private static int consecutivePlayerShots = 0;
    private static int consecutiveEnvShots = 0;

    private static Entity trackedEntity = null;
    private static double focusHeightRatio = 0.55;
    private static Vec3 targetRelativeOffset = Vec3.ZERO;

    private static Vec3 baseCamPos = Vec3.ZERO;
    private static Vec3 baseFocusPos = Vec3.ZERO;
    private static Vec3 currentCamPos = Vec3.ZERO;
    private static Vec3 currentFocusPos = Vec3.ZERO;
    private static Vec3 rightAxis = new Vec3(1, 0, 0);
    private static Vec3 upAxis = new Vec3(0, 1, 0);

    private static boolean isOrbitShot = false;
    private static double orbitAngle = 0.0;
    private static double orbitRadius = 4.5;
    private static double orbitSpeed = 0.008;
    private static double orbitHeight = 0.6;

    private static double latAmp = 0.15;
    private static double vertAmp = 0.06;
    private static double panSpeed = 0.04;

    private static float camYaw = 0.0F;
    private static float camPitch = 0.0F;

    private static int savedFov = 70;
    private static boolean savedHideGui = false;
    private static CameraType savedCameraType = CameraType.FIRST_PERSON;

    public static boolean isActive() { return active; }
    public static TargetMode getTargetMode() { return targetMode; }
    public static ControlMode getControlMode() { return controlMode; }
    public static void cycleTargetMode(Minecraft mc) {
        targetMode = targetMode.next();
        sendStatus(mc, Component.translatable("message.minecraftcinematics.target_changed", Component.translatable(targetMode.langKey)));
        if (active) {
            pickNextShot(mc);
        }
    }

    public static void handleToggleKey(Minecraft mc) {
        if (!active) {
            controlMode = ControlMode.SEMI_AUTO;
            start(mc);
            sendStatus(mc, Component.translatable("message.minecraftcinematics.started", Component.translatable(controlMode.langKey)));
        } else {
            stop(mc);
            controlMode = ControlMode.AUTO;
            sendStatus(mc, Component.translatable("message.minecraftcinematics.stopped"));
        }
    }

    public static void handleNextShotKey(Minecraft mc) {
        if (!active) {
            controlMode = ControlMode.MANUAL;
            start(mc);
            sendStatus(mc, Component.translatable("message.minecraftcinematics.started", Component.translatable(controlMode.langKey)));
        } else {
            if (controlMode != ControlMode.MANUAL) {
                controlMode = ControlMode.MANUAL;
                sendStatus(mc, Component.translatable("message.minecraftcinematics.control_changed", Component.translatable(controlMode.langKey)));
            }
            pickNextShot(mc);
        }
    }

    public static void startAuto(Minecraft mc) {
        if (!active) {
            controlMode = ControlMode.AUTO;
            start(mc);
        }
    }

    public static void start(Minecraft mc) {
        if (active || mc.player == null) return;
        savedFov = mc.options.fov().get();
        savedHideGui = mc.options.hideGui;
        savedCameraType = mc.options.getCameraType();

        active = true;
        motionPhase = 0.0F;
        consecutivePlayerShots = 0;
        consecutiveEnvShots = 0;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);

        Vec3 chest = mc.player.position().add(0, mc.player.getEyeHeight() * 0.72, 0);
        currentCamPos = chest.add(0, 0.8, -4.5);
        currentFocusPos = chest;
        camYaw = mc.player.getYRot();
        camPitch = mc.player.getXRot();

        CameraController.activate(currentCamPos, camYaw, camPitch);
        pickNextShot(mc);
    }

    public static void stop(Minecraft mc) {
        if (!active) return;
        active = false;
        ticksRemaining = 0;
        trackedEntity = null;
        mc.options.fov().set(savedFov);
        mc.options.hideGui = savedHideGui;
        mc.options.setCameraType(savedCameraType);
        CameraController.deactivate();
        ActivityMonitor.resetTimer();
    }

    public static void tick(Minecraft mc) {
        if (!active || mc.player == null || mc.level == null) return;

        boolean gamePaused = mc.isPaused() || (mc.screen != null && mc.screen.isPauseScreen());
        if (gamePaused && !CinemaConfig.PAUSE_MOTION_EASTER_EGG.get()) {
            CameraController.cutTo(currentCamPos, camYaw, camPitch);
            return;
        }

        motionPhase += 0.03F;
        float targetFov = CinemaConfig.TARGET_FOV.get().floatValue();
        int curFov = mc.options.fov().get();
        mc.options.fov().set(Math.round(Mth.lerp(0.06F, curFov, targetFov)));

        if (ticksRemaining <= 0) {
            pickNextShot(mc);
        }

        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        updateCameraFrame(mc);

        elapsedTicks++;
        ticksRemaining--;
    }
    public static void pickNextShot(Minecraft mc) {
        Player player = mc.player;
        if (player == null) return;

        int radius = CinemaConfig.SCAN_RADIUS.get();
        Vec3 chest = player.position().add(0, player.getEyeHeight() * 0.72, 0);
        double yawRad = Math.toRadians(player.getYRot());
        Vec3 forward = new Vec3(-Math.sin(yawRad), 0, Math.cos(yawRad));
        Vec3 right = new Vec3(-forward.z, 0, forward.x);

        // Режим "Классика: игрок и природа" — чередует героя и атмосферные пейзажи как в оригинале
        if (targetMode == TargetMode.CLASSIC_CINEMA) {
            int chance = CinemaConfig.PLAYER_SHOT_CHANCE_PERCENT.get();
            boolean choosePlayer = ThreadLocalRandom.current().nextInt(100) < chance;
            if (chance > 0 && chance < 100) {
                if (consecutivePlayerShots >= 2) choosePlayer = false;
                if (consecutiveEnvShots >= 3) choosePlayer = true;
            }

            if (choosePlayer) {
                consecutivePlayerShots++;
                consecutiveEnvShots = 0;
                trackedEntity = player;
                focusHeightRatio = 0.72;
                applyShotSetup(player, chest, forward, right, false);
            } else {
                consecutiveEnvShots++;
                consecutivePlayerShots = 0;
                trackedEntity = null;
                applyShotSetup(player, chest, forward, right, true);
            }
        } else {
            TargetScanner.ShotTarget chosenTarget = null;
            switch (targetMode) {
                case PLAYER_ONLY -> chosenTarget = getPlayerTarget(player);
                case PLAYER_AND_MOBS -> {
                    if (ThreadLocalRandom.current().nextDouble() < 0.55) {
                        chosenTarget = TargetScanner.findMobTarget(player, radius);
                    }
                    if (chosenTarget == null) chosenTarget = getPlayerTarget(player);
                }
                case PLAYER_AND_PROPS -> {
                    if (ThreadLocalRandom.current().nextDouble() < 0.6) {
                        chosenTarget = TargetScanner.findPropOrLightTarget(player, radius);
                    }
                    if (chosenTarget == null) chosenTarget = getPlayerTarget(player);
                }
                case MOBS_AND_PROPS_ONLY -> {
                    if (ThreadLocalRandom.current().nextBoolean()) {
                        chosenTarget = TargetScanner.findMobTarget(player, radius);
                        if (chosenTarget == null) chosenTarget = TargetScanner.findPropOrLightTarget(player, radius);
                    } else {
                        chosenTarget = TargetScanner.findPropOrLightTarget(player, radius);
                        if (chosenTarget == null) chosenTarget = TargetScanner.findMobTarget(player, radius);
                    }
                    if (chosenTarget == null) chosenTarget = getPlayerTarget(player);
                }
                case MOBS_ONLY -> {
                    chosenTarget = TargetScanner.findMobTarget(player, radius);
                    if (chosenTarget == null) chosenTarget = getPlayerTarget(player);
                }
            }

            trackedEntity = chosenTarget.entity;
            focusHeightRatio = (trackedEntity instanceof Player) ? 0.72 : 0.55;
            applyShotSetup(player, chosenTarget.focusPoint, forward, right, false);
        }

        int minTicks = CinemaConfig.SHOT_MIN_SECONDS.get() * 20;
        int maxTicks = Math.max(minTicks + 20, CinemaConfig.SHOT_MAX_SECONDS.get() * 20);
        ticksRemaining = ThreadLocalRandom.current().nextInt(minTicks, maxTicks + 1);
        elapsedTicks = 0;

        Vec3 look = currentFocusPos.subtract(currentCamPos);
        double horiz = Math.sqrt(look.x * look.x + look.z * look.z);
        camYaw = (float) Math.toDegrees(Math.atan2(look.z, look.x)) - 90.0F;
        camPitch = (float) -Math.toDegrees(Math.atan2(look.y, horiz));

        CameraController.cutTo(currentCamPos, camYaw, camPitch);
    }

    private static void applyShotSetup(Player player, Vec3 targetPoint, Vec3 forward, Vec3 right, boolean envMode) {
        boolean indoors = !player.level().canSeeSky(BlockPos.containing(targetPoint));
        CameraShotLibrary.ShotSetup setup = envMode
                ? CameraShotLibrary.buildEnvironmentShot(player, targetPoint, forward, right)
                : CameraShotLibrary.buildEntityShot(forward, right, indoors);

        baseFocusPos = envMode ? setup.focusOffset : targetPoint.add(setup.focusOffset);
        targetRelativeOffset = setup.camOffset;
        Vec3 rawCamPos = envMode ? setup.camOffset : baseFocusPos.add(targetRelativeOffset);
        baseCamPos = resolveCollisions(player.level(), player, rawCamPos, baseFocusPos);

        // Если камера упёрлась слишком близко в стену (меньше 2.4 блока) — ставим запасной свободный ракурс
        if (!envMode && baseCamPos.distanceTo(baseFocusPos) < 2.4) {
            double angle = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
            targetRelativeOffset = new Vec3(Math.cos(angle) * 3.8, 0.9, Math.sin(angle) * 3.8);
            baseCamPos = resolveCollisions(player.level(), player, baseFocusPos.add(targetRelativeOffset), baseFocusPos);
        }

        currentCamPos = baseCamPos;
        currentFocusPos = baseFocusPos;

        isOrbitShot = setup.isOrbit;
        orbitAngle = setup.orbitAngle;
        orbitRadius = setup.orbitRadius;
        orbitHeight = setup.orbitHeight;
        orbitSpeed = setup.orbitSpeed;
        latAmp = setup.latAmp;
        vertAmp = setup.vertAmp;
        panSpeed = setup.panSpeed;

        if (setup.customRightAxis != null && setup.customUpAxis != null) {
            rightAxis = setup.customRightAxis;
            upAxis = setup.customUpAxis;
        } else {
            Vec3 look = baseFocusPos.subtract(baseCamPos).normalize();
            Vec3 r = new Vec3(-look.z, 0, look.x);
            rightAxis = r.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : r.normalize();
            upAxis = rightAxis.cross(look).normalize();
        }
    }

    private static TargetScanner.ShotTarget getPlayerTarget(Player player) {
        return new TargetScanner.ShotTarget(
                player.position().add(0, player.getEyeHeight() * 0.72, 0),
                player.getBbHeight(),
                false,
                player
        );
    }

    private static void updateCameraFrame(Minecraft mc) {
        Player player = mc.player;
        if (player == null) return;

        if (trackedEntity != null) {
            if (!trackedEntity.isAlive() || trackedEntity.isRemoved()) {
                ticksRemaining = 0;
                return;
            }
            double verticalOffset = (trackedEntity instanceof Player p)
                    ? p.getEyeHeight() * focusHeightRatio
                    : trackedEntity.getBbHeight() * focusHeightRatio;
            baseFocusPos = trackedEntity.position().add(0, verticalOffset, 0);

            if (!isOrbitShot) {
                baseCamPos = baseFocusPos.add(targetRelativeOffset);
            }
        }

        Vec3 desiredCam;
        Vec3 desiredFocus = baseFocusPos;

        if (isOrbitShot) {
            orbitAngle += orbitSpeed;
            desiredCam = baseFocusPos.add(Math.cos(orbitAngle) * orbitRadius, orbitHeight, Math.sin(orbitAngle) * orbitRadius);
        } else {
            double phase = elapsedTicks * panSpeed;
            Vec3 drift = rightAxis.scale(Math.sin(phase) * latAmp).add(upAxis.scale(Math.sin(phase * 0.8 + 1.2) * vertAmp));
            desiredCam = baseCamPos.add(drift);
        }

        Vec3 handShake = new Vec3(
                Math.sin(motionPhase * 1.1) * 0.01,
                Math.sin(motionPhase * 1.4 + 0.8) * 0.007,
                Math.cos(motionPhase * 1.1) * 0.01
        );
        desiredCam = resolveCollisions(player.level(), player, desiredCam.add(handShake), desiredFocus);

        if (trackedEntity != null && desiredCam.distanceTo(desiredFocus) < 2.2) {
            ticksRemaining = 0;
            return;
        }

        currentCamPos = currentCamPos.lerp(desiredCam, 0.07);
        currentFocusPos = currentFocusPos.lerp(desiredFocus, 0.09);

        Vec3 look = currentFocusPos.subtract(currentCamPos);
        double horiz = Math.sqrt(look.x * look.x + look.z * look.z);
        float targetYaw = (float) Math.toDegrees(Math.atan2(look.z, look.x)) - 90.0F;
        float targetPitch = Mth.clamp((float) -Math.toDegrees(Math.atan2(look.y, horiz)), -85.0F, 85.0F);

        camYaw = Mth.rotLerp(0.09F, camYaw, targetYaw);
        camPitch = Mth.lerp(0.09F, camPitch, targetPitch);

        CameraController.update(currentCamPos, camYaw, camPitch);
    }

    private static Vec3 resolveCollisions(Level level, Player player, Vec3 camPos, Vec3 focusPos) {
        ClipContext ctx = new ClipContext(focusPos, camPos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player);
        BlockHitResult hit = level.clip(ctx);
        if (hit.getType() != HitResult.Type.MISS) {
            Vec3 dir = camPos.subtract(focusPos);
            if (dir.lengthSqr() > 1e-4) {
                return hit.getLocation().subtract(dir.normalize().scale(0.45));
            }
        }
        return camPos;
    }

    private static void sendStatus(Minecraft mc, Component msg) {
        if (mc.player != null) {
            mc.player.displayClientMessage(msg, true);
        }
    }
}
