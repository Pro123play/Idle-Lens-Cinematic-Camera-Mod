package com.minecraftcinematics.backport.client;

import com.minecraftcinematics.backport.config.CinemaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;

public class CameraShotLibrary {

    public static class ShotSetup {
        public Vec3 camOffset;
        public Vec3 focusOffset;
        public Vec3 customRightAxis;
        public Vec3 customUpAxis;
        public boolean isOrbit;
        public double orbitAngle;
        public double orbitRadius;
        public double orbitHeight;
        public double orbitSpeed;
        public double latAmp;
        public double vertAmp;
        public double panSpeed;
        public boolean isEnvironmentShot;
    }

    public static ShotSetup buildEntityShot(Vec3 forward, Vec3 right, boolean indoors) {
        ShotSetup s = new ShotSetup();
        double speedMult = CinemaConfig.CAMERA_SPEED_MULTIPLIER.get();
        double orbitChance = CinemaConfig.ORBIT_CHANCE_PERCENT.get() / 100.0;
        double distScale = indoors ? 0.55 : 1.0;

        s.focusOffset = Vec3.ZERO;
        s.latAmp = 0.08 * speedMult;
        s.vertAmp = 0.04 * speedMult;
        s.panSpeed = 0.045 * speedMult;

        // Выбираем между орбитой и режиссёрскими планами
        if (ThreadLocalRandom.current().nextDouble() < orbitChance) {
            s.isOrbit = true;
            int orbitType = ThreadLocalRandom.current().nextInt(3);
            s.orbitAngle = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
            double dir = ThreadLocalRandom.current().nextBoolean() ? 1.0 : -1.0;

            switch (orbitType) {
                case 0 -> { // Близкая орбита
                    s.orbitRadius = ThreadLocalRandom.current().nextDouble(3.2, 4.8) * distScale;
                    s.orbitHeight = ThreadLocalRandom.current().nextDouble(-0.1, 0.7);
                    s.orbitSpeed = dir * ThreadLocalRandom.current().nextDouble(0.005, 0.009) * speedMult;
                }
                case 1 -> { // Широкая кинематографичная орбита
                    s.orbitRadius = ThreadLocalRandom.current().nextDouble(7.5, 12.5) * distScale;
                    s.orbitHeight = ThreadLocalRandom.current().nextDouble(1.0, 2.6);
                    s.orbitSpeed = dir * ThreadLocalRandom.current().nextDouble(0.004, 0.007) * speedMult;
                }
                default -> { // Высокая геройская орбита сверху
                    s.orbitRadius = ThreadLocalRandom.current().nextDouble(5.2, 8.5) * distScale;
                    s.orbitHeight = ThreadLocalRandom.current().nextDouble(2.6, 4.8) * distScale;
                    s.orbitSpeed = dir * ThreadLocalRandom.current().nextDouble(0.004, 0.0075) * speedMult;
                }
            }
            s.camOffset = new Vec3(Math.cos(s.orbitAngle) * s.orbitRadius, s.orbitHeight, Math.sin(s.orbitAngle) * s.orbitRadius);
            return s;
        }

        s.isOrbit = false;
        double side = ThreadLocalRandom.current().nextBoolean() ? 1.0 : -1.0;
        int preset = ThreadLocalRandom.current().nextInt(14);

        switch (preset) {
            case 0 -> { // Геройский фронтальный план
                s.camOffset = forward.scale(ThreadLocalRandom.current().nextDouble(3.4, 5.2) * distScale).add(0, 0.5, 0);
                s.latAmp = 0.14 * speedMult;
            }
            case 1 -> { // Взгляд из-за плеча (Over-the-Shoulder)
                s.focusOffset = forward.scale(2.2);
                s.camOffset = forward.scale(-2.6 * distScale).add(right.scale(1.15 * side)).add(0, 0.45, 0);
                s.latAmp = 0.09 * speedMult;
            }
            case 2 -> { // Боковой профиль
                s.camOffset = right.scale(4.2 * side * distScale).add(0, 0.45, 0);
                s.latAmp = 0.16 * speedMult;
            }
            case 3 -> { // Низкий драматичный ракурс (Low Angle)
                s.camOffset = forward.scale(3.2 * distScale).add(right.scale(1.8 * side)).add(0, -0.65, 0);
                s.focusOffset = new Vec3(0, 0.25, 0);
            }
            case 4 -> { // Силуэт со спины
                s.camOffset = forward.scale(-4.2 * distScale).add(0, 0.65, 0);
                s.latAmp = 0.15 * speedMult;
            }
            case 5 -> { // Крупный портрет сбоку-спереди
                s.camOffset = forward.scale(2.7 * distScale).add(right.scale(1.5 * side)).add(0, 0.55, 0);
                s.latAmp = 0.07 * speedMult;
            }
            case 6 -> { // Взгляд сверху (Overhead)
                s.camOffset = forward.scale(1.6 * distScale).add(0, 3.4 * distScale, 0);
            }
            case 7 -> { // Голландский угол (диагональный наклон движения)
                s.camOffset = forward.scale(3.8 * distScale).add(right.scale(1.3 * side)).add(0, 0.45, 0);
                s.customRightAxis = new Vec3(0.7, 0.28 * side, 0.65).normalize();
                s.customUpAxis = new Vec3(-0.22 * side, 0.96, 0.12).normalize();
                s.latAmp = 0.14 * speedMult;
            }
            case 8 -> { // Широкий дальний план с пейзажем на фоне
                s.camOffset = forward.scale(11.0 * distScale).add(right.scale(3.2 * side * distScale)).add(0, 2.2 * distScale, 0);
                s.latAmp = 0.22 * speedMult;
            }
            case 9 -> { // Диагональный пролёт сзади-сбоку
                s.camOffset = forward.scale(-3.8 * distScale).add(right.scale(2.4 * side * distScale)).add(0, 0.85, 0);
                s.latAmp = 0.18 * speedMult;
            }
            case 10 -> { // Высокий боковой обзор
                s.camOffset = right.scale(7.5 * side * distScale).add(forward.scale(3.5 * distScale)).add(0, 3.6 * distScale, 0);
                s.latAmp = 0.18 * speedMult;
            }
            case 11 -> { // Длинная фронтальная панорама
                s.camOffset = forward.scale(13.5 * distScale).add(0, 2.6 * distScale, 0);
                s.latAmp = 0.25 * speedMult;
            }
            case 12 -> { // Панорама долины сбоку
                s.camOffset = right.scale(11.5 * side * distScale).add(0, 1.8 * distScale, 0);
                s.latAmp = 0.24 * speedMult;
            }
            default -> { // Встречный ракурс сбоку-спереди
                s.camOffset = forward.scale(5.2 * distScale).add(right.scale(2.8 * side * distScale)).add(0, 1.1, 0);
                s.latAmp = 0.16 * speedMult;
            }
        }

        return s;
    }
    public static ShotSetup buildEnvironmentShot(Player player, Vec3 chest, Vec3 forward, Vec3 right) {
        ShotSetup s = new ShotSetup();
        s.isEnvironmentShot = true;
        s.isOrbit = false;
        double speedMult = CinemaConfig.CAMERA_SPEED_MULTIPLIER.get();
        double side = ThreadLocalRandom.current().nextBoolean() ? 1.0 : -1.0;

        Level level = player.level();
        long dayTime = level.getDayTime() % 24000L;
        boolean isSunrise = dayTime >= 22500L || dayTime <= 1800L;
        boolean isSunset = dayTime >= 10800L && dayTime <= 13800L;
        boolean isNight = dayTime >= 13000L && dayTime <= 23000L;

        Vec3 natureTarget = findNaturePoint(player, 18);
        Vec3 skylineTarget = findSkylinePoint(player);

        // Временные и атмосферные сцены (рассвет, закат, звёздная ночь, огоньки в темноте)
        if ((isSunrise || isSunset) && ThreadLocalRandom.current().nextDouble() < 0.45) {
            Vec3 sunDir = isSunrise ? new Vec3(-1.0, 0.22, 0.14).normalize() : new Vec3(1.0, 0.18, -0.14).normalize();
            s.focusOffset = chest.add(sunDir.scale(15.0)).add(0, 4.5, 0);
            s.camOffset = chest.add(forward.scale(5.5)).add(right.scale(2.5 * side)).add(0, 1.8, 0);
            s.latAmp = 0.18 * speedMult;
            s.vertAmp = 0.06 * speedMult;
            s.panSpeed = 0.04 * speedMult;
            return s;
        }

        if (isNight && ThreadLocalRandom.current().nextDouble() < 0.5) {
            if (ThreadLocalRandom.current().nextBoolean()) {
                // Ночной горизонт: внизу остаются силуэты ландшафта, сверху — звёздное небо
                s.focusOffset = skylineTarget.add(0, -2.5, 0);
                s.camOffset = chest.add(forward.scale(6.8)).add(right.scale(2.8 * side)).add(0, 1.8, 0);
                s.latAmp = 0.16 * speedMult;
                s.vertAmp = 0.04 * speedMult;
                s.panSpeed = 0.035 * speedMult;
            } else {
                // Поиск светящихся блоков в темноте (лава, факелы, светящиеся ягоды/грибы)
                Vec3 glow = findNearestGlowBlock(player, 16, natureTarget);
                Vec3 dir = chest.subtract(glow);
                Vec3 norm = dir.lengthSqr() < 1e-4 ? forward : dir.normalize();
                s.focusOffset = glow;
                s.camOffset = glow.add(norm.scale(5.2)).add(0, 0.8, 0);
                s.latAmp = 0.20 * speedMult;
                s.vertAmp = 0.06 * speedMult;
                s.panSpeed = 0.045 * speedMult;
            }
            return s;
        }

        // Измерения: Незер / Энд / Обычный мир
        if (level.dimension() == Level.NETHER) {
            s.focusOffset = natureTarget;
            s.camOffset = chest.add(right.scale(9.5 * side)).add(forward.scale(4.5)).add(0, 3.2, 0);
            s.latAmp = 0.28 * speedMult;
            s.vertAmp = 0.08 * speedMult;
            s.panSpeed = 0.045 * speedMult;
            return s;
        } else if (level.dimension() == Level.END) {
            s.focusOffset = skylineTarget;
            s.camOffset = chest.add(right.scale(11.0 * side)).add(0, 4.5, 0);
            s.latAmp = 0.25 * speedMult;
            s.vertAmp = 0.07 * speedMult;
            s.panSpeed = 0.04 * speedMult;
            return s;
        }

        // Классические природные сцены (кроны, горизонт, крановый подъём, панорама)
        int envStyle = ThreadLocalRandom.current().nextInt(5);
        switch (envStyle) {
            case 0 -> { // Широкая панорама горизонта
                s.focusOffset = skylineTarget;
                s.camOffset = chest.add(right.scale(6.5 * side)).add(0, 2.2, 0);
                s.latAmp = 0.35 * speedMult;
                s.vertAmp = 0.08 * speedMult;
            }
            case 1 -> { // Крановый подъём над ландшафтом
                s.focusOffset = skylineTarget;
                s.camOffset = chest.add(forward.scale(6.0)).add(0, 6.8, 0);
                s.latAmp = 0.22 * speedMult;
                s.vertAmp = 0.12 * speedMult;
            }
            case 2 -> { // Взгляд сверху на природу вокруг
                s.focusOffset = natureTarget;
                s.camOffset = chest.add(forward.scale(3.5)).add(0, 7.5, 0);
                s.latAmp = 0.20 * speedMult;
                s.vertAmp = 0.06 * speedMult;
            }
            case 3 -> { // Низкий полёт над землёй
                s.focusOffset = natureTarget.add(0, 0.5, 0);
                s.camOffset = natureTarget.add(right.scale(3.5 * side)).add(0, 0.6, 0);
                s.latAmp = 0.25 * speedMult;
                s.vertAmp = 0.05 * speedMult;
            }
            default -> { // Боковая пролётка мимо пейзажа
                s.focusOffset = natureTarget;
                s.camOffset = chest.add(right.scale(10.5 * side)).add(forward.scale(3.0)).add(0, 2.4, 0);
                s.latAmp = 0.32 * speedMult;
                s.vertAmp = 0.07 * speedMult;
            }
        }
        s.panSpeed = 0.045 * speedMult;
        return s;
    }

    private static Vec3 findNaturePoint(Player player, int radius) {
        int x = player.getBlockX() + ThreadLocalRandom.current().nextInt(-radius, radius + 1);
        int z = player.getBlockZ() + ThreadLocalRandom.current().nextInt(-radius, radius + 1);
        int topY = player.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        return new Vec3(x + 0.5, topY + ThreadLocalRandom.current().nextDouble(1.2, 4.8), z + 0.5);
    }

    private static Vec3 findSkylinePoint(Player player) {
        double angle = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
        double dist = ThreadLocalRandom.current().nextDouble(12.0, 22.0);
        double x = player.getX() + Math.cos(angle) * dist;
        double z = player.getZ() + Math.sin(angle) * dist;
        int topY = player.level().getHeight(Heightmap.Types.MOTION_BLOCKING, (int) x, (int) z);
        return new Vec3(x, topY + ThreadLocalRandom.current().nextDouble(2.0, 5.5), z);
    }

    private static Vec3 findNearestGlowBlock(Player player, int radius, Vec3 fallback) {
        Vec3 best = fallback;
        int bestLight = 0;
        BlockPos origin = player.blockPosition();
        for (int i = 0; i < 30; i++) {
            BlockPos pos = origin.offset(
                    ThreadLocalRandom.current().nextInt(-radius, radius + 1),
                    ThreadLocalRandom.current().nextInt(-6, 9),
                    ThreadLocalRandom.current().nextInt(-radius, radius + 1)
            );
            int light = player.level().getBlockState(pos).getLightEmission(player.level(), pos);
            if (light > bestLight) {
                bestLight = light;
                best = Vec3.atCenterOf(pos);
            }
        }
        return best;
    }
}
