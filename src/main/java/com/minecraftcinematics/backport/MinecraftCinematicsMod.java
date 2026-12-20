package com.minecraftcinematics.backport;

import com.minecraftcinematics.backport.client.CinemaConfigScreen;
import com.minecraftcinematics.backport.config.CinemaConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(MinecraftCinematicsMod.MOD_ID)
public class MinecraftCinematicsMod {
    public static final String MOD_ID = "afkcinematics";

    public MinecraftCinematicsMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CinemaConfig.SPEC);

        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> () ->
                ModLoadingContext.get().registerExtensionPoint(
                        ConfigScreenHandler.ConfigScreenFactory.class,
                        () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new CinemaConfigScreen(parent))
                )
        );
    }
}
