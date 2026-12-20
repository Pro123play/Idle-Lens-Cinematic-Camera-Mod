package com.minecraftcinematics.backport.client;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TargetScanner {

    public static class ShotTarget {
        public final Vec3 focusPoint;
        public final float height;
        public final boolean isPropOrBlock;
        public final Entity entity;

        public ShotTarget(Vec3 focusPoint, float height, boolean isPropOrBlock, Entity entity) {
            this.focusPoint = focusPoint;
            this.height = height;
            this.isPropOrBlock = isPropOrBlock;
            this.entity = entity;
        }
    }

    public static ShotTarget findMobTarget(Player player, int radius) {
        Level level = player.level();
        AABB box = player.getBoundingBox().inflate(radius, radius * 0.6, radius);
        List<LivingEntity> mobs = level.getEntitiesOfClass(LivingEntity.class, box, e ->
                e != player && e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand)
        );

        if (mobs.isEmpty()) return null;

        LivingEntity chosen = mobs.get(ThreadLocalRandom.current().nextInt(mobs.size()));
        Vec3 pos = chosen.position().add(0, chosen.getBbHeight() * 0.55, 0);
        return new ShotTarget(pos, chosen.getBbHeight(), false, chosen);
    }

    public static ShotTarget findPropOrLightTarget(Player player, int radius) {
        Level level = player.level();
        AABB box = player.getBoundingBox().inflate(radius, radius * 0.6, radius);
        List<ShotTarget> candidates = new ArrayList<>();

        List<ArmorStand> stands = level.getEntitiesOfClass(ArmorStand.class, box, Entity::isAlive);
        for (ArmorStand stand : stands) {
            candidates.add(new ShotTarget(stand.position().add(0, stand.getBbHeight() * 0.55, 0), stand.getBbHeight(), true, stand));
        }

        List<ItemFrame> frames = level.getEntitiesOfClass(ItemFrame.class, box, frame -> isValuableFrameItem(frame.getItem()));
        for (ItemFrame frame : frames) {
            candidates.add(new ShotTarget(frame.position(), 0.75F, true, frame));
        }

        if (candidates.isEmpty() || ThreadLocalRandom.current().nextDouble() < 0.35) {
            ShotTarget torch = findDarkTorch(player, Math.min(radius, 32));
            if (torch != null) {
                candidates.add(torch);
            }
        }

        if (candidates.isEmpty()) return null;
        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    private static boolean isValuableFrameItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.isEnchanted() || stack.is(Items.CLOCK) || stack.is(Items.ENCHANTED_BOOK)) {
            return true;
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key != null) {
            String path = key.getPath();
            return path.contains("diamond") || path.contains("netherite");
        }
        return false;
    }

    private static ShotTarget findDarkTorch(Player player, int radius) {
        Level level = player.level();
        BlockPos origin = player.blockPosition();
        List<BlockPos> torches = new ArrayList<>();

        for (int i = 0; i < 60; i++) {
            int dx = ThreadLocalRandom.current().nextInt(-radius, radius + 1);
            int dy = ThreadLocalRandom.current().nextInt(-radius / 2, radius / 2 + 1);
            int dz = ThreadLocalRandom.current().nextInt(-radius, radius + 1);
            BlockPos pos = origin.offset(dx, dy, dz);
            BlockState state = level.getBlockState(pos);

            if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH) || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH) || state.is(Blocks.LANTERN)) {
                if (level.getBrightness(LightLayer.SKY, pos) <= 4) {
                    torches.add(pos);
                }
            }
        }

        if (torches.isEmpty()) return null;
        BlockPos chosen = torches.get(ThreadLocalRandom.current().nextInt(torches.size()));
        return new ShotTarget(Vec3.atCenterOf(chosen), 0.6F, true, null);
    }
}
