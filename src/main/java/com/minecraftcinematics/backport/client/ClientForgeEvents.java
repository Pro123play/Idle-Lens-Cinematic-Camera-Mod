package com.minecraftcinematics.backport.client;

import com.minecraftcinematics.backport.MinecraftCinematicsMod;
import com.minecraftcinematics.backport.config.CinemaConfig;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MinecraftCinematicsMod.MOD_ID, value = Dist.CLIENT)
public class ClientForgeEvents {

    private static float letterboxProgress = 0.0F;
    private static long lastRenderTimeNanos = 0L;

    public static final KeyMapping KEY_TOGGLE_CINEMA = new KeyMapping(
            "key.minecraftcinematics.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "category.minecraftcinematics"
    );

    public static final KeyMapping KEY_NEXT_SHOT = new KeyMapping(
            "key.minecraftcinematics.next_shot",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "category.minecraftcinematics"
    );

    public static final KeyMapping KEY_CYCLE_MODE = new KeyMapping(
            "key.minecraftcinematics.cycle_mode",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "category.minecraftcinematics"
    );

    public static final KeyMapping KEY_LOCK_MOUSE = new KeyMapping(
            "key.minecraftcinematics.lock_mouse",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_N,
            "category.minecraftcinematics"
    );

    @Mod.EventBusSubscriber(modid = MinecraftCinematicsMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(KEY_TOGGLE_CINEMA);
            event.register(KEY_NEXT_SHOT);
            event.register(KEY_CYCLE_MODE);
            event.register(KEY_LOCK_MOUSE);
        }

        @SubscribeEvent
        public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("letterbox_bars", (gui, graphics, partialTick, screenWidth, screenHeight) -> {
                renderLetterboxBars(graphics, screenWidth, screenHeight);
            });
        }
    }
    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof PauseScreen && CinemaConfig.PAUSE_MOTION_EASTER_EGG.get()) {
            event.addListener(Button.builder(
                    Component.translatable("button.minecraftcinematics.hide_pause_ui"),
                    btn -> Minecraft.getInstance().setScreen(new CleanPauseScreen())
            ).bounds(8, 8, 120, 20).build());
        }
    }

    @SubscribeEvent
    public static void onRenderOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (!SceneDirector.isActive()) return;
        for (VanillaGuiOverlay vanilla : VanillaGuiOverlay.values()) {
            if (event.getOverlay() == vanilla.type()) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (SceneDirector.isActive()) {
            event.setCanceled(true);
        }
    }

    public static void renderLetterboxBars(GuiGraphics graphics, int screenWidth, int screenHeight) {
        if (!CinemaConfig.ENABLE_LETTERBOX.get()) return;

        long now = System.nanoTime();
        if (lastRenderTimeNanos == 0L) {
            lastRenderTimeNanos = now;
        }
        float deltaSeconds = Math.min((now - lastRenderTimeNanos) / 1_000_000_000.0F, 0.1F);
        lastRenderTimeNanos = now;

        float durationSeconds = Math.max(0.05F, CinemaConfig.LETTERBOX_FADE_SECONDS.get().floatValue());
        float step = deltaSeconds / durationSeconds;

        if (SceneDirector.isActive()) {
            letterboxProgress = Math.min(1.0F, letterboxProgress + step);
        } else {
            letterboxProgress = Math.max(0.0F, letterboxProgress - step);
        }

        if (letterboxProgress <= 0.01F) return;

        float eased = letterboxProgress * letterboxProgress * (3.0F - 2.0F * letterboxProgress);
        double barRatio = CinemaConfig.LETTERBOX_HEIGHT_PERCENT.get();
        int barHeight = Math.round((float) (screenHeight * barRatio * eased));
        int alpha = Math.round(255.0F * eased);

        if (barHeight > 0 && alpha >= 4) {
            int argbColor = (alpha << 24);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.fill(0, 0, screenWidth, barHeight, argbColor);
            graphics.fill(0, screenHeight - barHeight, screenWidth, screenHeight, argbColor);
            RenderSystem.disableBlend();
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();

        while (KEY_TOGGLE_CINEMA.consumeClick()) {
            SceneDirector.handleToggleKey(mc);
        }
        while (KEY_NEXT_SHOT.consumeClick()) {
            SceneDirector.handleNextShotKey(mc);
        }
        while (KEY_CYCLE_MODE.consumeClick()) {
            SceneDirector.cycleTargetMode(mc);
        }
        while (KEY_LOCK_MOUSE.consumeClick()) {
            ActivityMonitor.toggleMouseLock(mc);
        }

        ActivityMonitor.tick(mc);
        SceneDirector.tick(mc);
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) return;

        int key = event.getKey();
        if (key == KEY_TOGGLE_CINEMA.getKey().getValue()
                || key == KEY_NEXT_SHOT.getKey().getValue()
                || key == KEY_CYCLE_MODE.getKey().getValue()
                || key == KEY_LOCK_MOUSE.getKey().getValue()) {
            return;
        }

        if (event.getAction() == GLFW.GLFW_PRESS) {
            ActivityMonitor.onKeyboardMovement(mc);
        }
    }

    @SubscribeEvent
    public static void onMouseClick(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null && event.getAction() == GLFW.GLFW_PRESS) {
            ActivityMonitor.onMouseActivity(mc);
        }
    }
}
