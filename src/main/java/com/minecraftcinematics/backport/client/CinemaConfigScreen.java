package com.minecraftcinematics.backport.client;

import com.minecraftcinematics.backport.config.CinemaConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

public class CinemaConfigScreen extends Screen {
    private final Screen parent;
    private final List<Runnable> saveActions = new ArrayList<>();
    private final List<LabelEntry> labels = new ArrayList<>();

    private record LabelEntry(Component text, int x, int y) {}

    public CinemaConfigScreen(Screen parent) {
        super(Component.translatable("config.minecraftcinematics.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        saveActions.clear();
        labels.clear();

        int leftCol = this.width / 2 - 190;
        int rightCol = this.width / 2 + 15;
        int y = 32;
        int stepY = 25;

        // Левая колонка: числовые поля
        addIntField(leftCol, y, "config.minecraftcinematics.afk_timeout", null, CinemaConfig.AFK_TIMEOUT_SECONDS, 5, 3600);
        addIntField(leftCol, y + stepY, "config.minecraftcinematics.scan_radius", null, CinemaConfig.SCAN_RADIUS, 8, 128);
        addIntField(leftCol, y + stepY * 2, "config.minecraftcinematics.shot_min", null, CinemaConfig.SHOT_MIN_SECONDS, 2, 60);
        addIntField(leftCol, y + stepY * 3, "config.minecraftcinematics.shot_max", null, CinemaConfig.SHOT_MAX_SECONDS, 3, 120);
        addIntField(leftCol, y + stepY * 4, "config.minecraftcinematics.orbit_chance", null, CinemaConfig.ORBIT_CHANCE_PERCENT, 0, 100);
        addIntField(leftCol, y + stepY * 5, "config.minecraftcinematics.player_chance", "config.minecraftcinematics.player_chance.tooltip", CinemaConfig.PLAYER_SHOT_CHANCE_PERCENT, 0, 100);

        // Правая колонка: переключатели и дробные поля
        addBoolButton(rightCol, y, "config.minecraftcinematics.enable_letterbox", CinemaConfig.ENABLE_LETTERBOX);
        addDoubleField(rightCol, y + stepY, "config.minecraftcinematics.letterbox_fade", CinemaConfig.LETTERBOX_FADE_SECONDS, 0.1, 5.0);
        addDoubleField(rightCol, y + stepY * 2, "config.minecraftcinematics.letterbox_height", CinemaConfig.LETTERBOX_HEIGHT_PERCENT, 0.04, 0.25);
        addDoubleField(rightCol, y + stepY * 3, "config.minecraftcinematics.target_fov", CinemaConfig.TARGET_FOV, 25.0, 90.0);
        addDoubleField(rightCol, y + stepY * 4, "config.minecraftcinematics.camera_speed", CinemaConfig.CAMERA_SPEED_MULTIPLIER, 0.1, 5.0);
        addBoolButton(rightCol, y + stepY * 5, "config.minecraftcinematics.pause_easter_egg", CinemaConfig.PAUSE_MOTION_EASTER_EGG);

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose())
                .bounds(this.width / 2 - 100, this.height - 26, 200, 20)
                .build());
    }
    private void addBoolButton(int x, int y, String key, ForgeConfigSpec.BooleanValue val) {
        this.addRenderableWidget(CycleButton.onOffBuilder(val.get())
                .create(x, y, 175, 20, Component.translatable(key), (btn, newVal) -> {
                    val.set(newVal);
                    CinemaConfig.SPEC.save();
                }));
    }

    private void addIntField(int x, int y, String key, String tooltipKey, ForgeConfigSpec.IntValue val, int min, int max) {
        labels.add(new LabelEntry(Component.translatable(key), x, y + 6));

        EditBox box = new EditBox(this.font, x + 132, y + 1, 44, 18, Component.translatable(key));
        box.setValue(String.valueOf(val.get()));
        box.setFilter(s -> s.matches("\\d*"));

        if (tooltipKey != null) {
            Tooltip tip = Tooltip.create(Component.translatable(tooltipKey));
            box.setTooltip(tip);
            // Невидимая зона поверх самой текстовой надписи, чтобы тот же квадратный тултип работал и при наведении на текст
            AbstractWidget labelHover = new AbstractWidget(x, y, 130, 20, Component.empty()) {
                @Override protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {}
                @Override protected void updateWidgetNarration(NarrationElementOutput out) {}
            };
            labelHover.active = false;
            labelHover.setTooltip(tip);
            this.addRenderableWidget(labelHover);
        }

        this.addRenderableWidget(box);

        saveActions.add(() -> {
            try {
                int parsed = Integer.parseInt(box.getValue());
                val.set(Math.max(min, Math.min(max, parsed)));
            } catch (NumberFormatException ignored) {}
        });
    }

    private void addDoubleField(int x, int y, String key, ForgeConfigSpec.DoubleValue val, double min, double max) {
        labels.add(new LabelEntry(Component.translatable(key), x, y + 6));
        EditBox box = new EditBox(this.font, x + 132, y + 1, 44, 18, Component.translatable(key));
        box.setValue(String.valueOf(val.get()));
        box.setFilter(s -> s.matches("\\d*([.,]\\d*)?"));
        this.addRenderableWidget(box);

        saveActions.add(() -> {
            try {
                String clean = box.getValue().replace(',', '.');
                double parsed = Double.parseDouble(clean);
                val.set(Math.max(min, Math.min(max, parsed)));
            } catch (NumberFormatException ignored) {}
        });
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
        for (LabelEntry label : labels) {
            graphics.drawString(this.font, label.text(), label.x(), label.y(), 0xE0E0E0);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        for (Runnable action : saveActions) {
            action.run();
        }
        CinemaConfig.SPEC.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
