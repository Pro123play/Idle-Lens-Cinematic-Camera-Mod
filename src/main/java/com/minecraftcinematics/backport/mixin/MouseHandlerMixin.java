package com.minecraftcinematics.backport.mixin;

import com.minecraftcinematics.backport.client.ActivityMonitor;
import com.minecraftcinematics.backport.client.SceneDirector;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void onTurnPlayer(CallbackInfo ci) {
        if (SceneDirector.isActive() && ActivityMonitor.isMouseLocked()) {
            ci.cancel();
        }
    }
}
