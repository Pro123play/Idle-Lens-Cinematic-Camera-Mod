package com.minecraftcinematics.backport.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class CinemaConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue AFK_TIMEOUT_SECONDS;
    public static final ForgeConfigSpec.IntValue SCAN_RADIUS;
    public static final ForgeConfigSpec.IntValue SHOT_MIN_SECONDS;
    public static final ForgeConfigSpec.IntValue SHOT_MAX_SECONDS;
    public static final ForgeConfigSpec.IntValue ORBIT_CHANCE_PERCENT;
    public static final ForgeConfigSpec.IntValue PLAYER_SHOT_CHANCE_PERCENT;
    public static final ForgeConfigSpec.BooleanValue ENABLE_LETTERBOX;
    public static final ForgeConfigSpec.DoubleValue LETTERBOX_HEIGHT_PERCENT;
    public static final ForgeConfigSpec.DoubleValue LETTERBOX_FADE_SECONDS;
    public static final ForgeConfigSpec.DoubleValue TARGET_FOV;
    public static final ForgeConfigSpec.DoubleValue CAMERA_SPEED_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue PAUSE_MOTION_EASTER_EGG;

    static {
        BUILDER.push("General Settings");

        AFK_TIMEOUT_SECONDS = BUILDER
                .comment("Seconds of inactivity before Auto Cinematic mode starts.")
                .translation("config.minecraftcinematics.afk_timeout")
                .defineInRange("afkTimeoutSeconds", 45, 5, 3600);

        SCAN_RADIUS = BUILDER
                .comment("Radius in blocks to search for mobs, armor stands, item frames, and torches.")
                .translation("config.minecraftcinematics.scan_radius")
                .defineInRange("scanRadius", 48, 8, 128);

        SHOT_MIN_SECONDS = BUILDER
                .comment("Minimum duration of a single camera angle (seconds).")
                .translation("config.minecraftcinematics.shot_min")
                .defineInRange("shotMinSeconds", 5, 2, 60);

        SHOT_MAX_SECONDS = BUILDER
                .comment("Maximum duration of a single camera angle (seconds).")
                .translation("config.minecraftcinematics.shot_max")
                .defineInRange("shotMaxSeconds", 9, 3, 120);

        ORBIT_CHANCE_PERCENT = BUILDER
                .comment("Chance (0-100%) for dynamic camera flyby/orbit instead of static panning shots.")
                .translation("config.minecraftcinematics.orbit_chance")
                .defineInRange("orbitChancePercent", 75, 0, 100);

        PLAYER_SHOT_CHANCE_PERCENT = BUILDER
                .comment("Chance (0-100%) to focus on the player vs. nature/environment in Classic mode.")
                .translation("config.minecraftcinematics.player_chance")
                .defineInRange("playerShotChancePercent", 40, 0, 100);

        ENABLE_LETTERBOX = BUILDER
                .comment("Draw cinematic black bars at the top and bottom of the screen.")
                .translation("config.minecraftcinematics.enable_letterbox")
                .define("enableLetterbox", true);

        LETTERBOX_HEIGHT_PERCENT = BUILDER
                .comment("Height of each black bar as a percentage of screen height.")
                .translation("config.minecraftcinematics.letterbox_height")
                .defineInRange("letterboxHeightPercent", 0.11, 0.04, 0.25);

        LETTERBOX_FADE_SECONDS = BUILDER
                .comment("Duration in seconds for the black bars to slide and fade in/out.")
                .translation("config.minecraftcinematics.letterbox_fade")
                .defineInRange("letterboxFadeSeconds", 1.5, 0.1, 5.0);

        TARGET_FOV = BUILDER
                .comment("Cinematic zoom Field of View (50-55 is balanced, lower = stronger zoom).")
                .translation("config.minecraftcinematics.target_fov")
                .defineInRange("targetFov", 52.0, 25.0, 90.0);

        CAMERA_SPEED_MULTIPLIER = BUILDER
                .comment("Multiplier for camera pan and orbit movement speed.")
                .translation("config.minecraftcinematics.camera_speed")
                .defineInRange("cameraSpeedMultiplier", 1.0, 0.1, 5.0);

        PAUSE_MOTION_EASTER_EGG = BUILDER
                .comment("Easter egg: keep cinematic camera moving while the game is paused.")
                .translation("config.minecraftcinematics.pause_easter_egg")
                .define("pauseMotionEasterEgg", false);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
