package com.minecraftcinematics.backport.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CleanPauseScreen extends Screen {
    private final long openedAtMillis;

    public CleanPauseScreen() {
        super(Component.empty());
        this.openedAtMillis = System.currentTimeMillis();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ClientForgeEvents.renderLetterboxBars(graphics, this.width, this.height);

        long elapsed = System.currentTimeMillis() - openedAtMillis;
        if (elapsed < 4500L) {
            int alpha = elapsed > 3500L ? (int) (255 * (1.0F - (elapsed - 3500L) / 1000.0F)) : 255;
            if (alpha >= 8) {
                Component hint = Component.translatable("message.minecraftcinematics.restore_pause_ui");
                int color = (alpha << 24) | 0xFFFFFF;
                graphics.drawCenteredString(this.font, hint, this.width / 2, this.height - 45, color);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
