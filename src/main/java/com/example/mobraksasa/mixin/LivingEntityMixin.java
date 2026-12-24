package com.example.mobraksasa.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void mobraksasa$tick(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide || !(self instanceof Mob) || !self.isAlive()) return;
        AttributeInstance scale = self.getAttribute(Attributes.SCALE);
        if (scale == null) return;

        // UKURAN: angka 0.2F = ukuran paling kecil
        float ratio = self.getHealth() / self.getMaxHealth();
        float full = self.getMaxHealth() <= 8F ? 1F // 4 hati ke bawah: normal saat penuh
                : Math.max(self.getMaxHealth() / 10F, 3F / self.getType().getHeight());
        float target = self instanceof EnderDragon
                ? Mth.clamp(self.getHealth() / 40F, 0.3F, 5F)
                : Mth.clamp(full * ratio, 0.2F, 10F);

        if (Math.abs(target - scale.getBaseValue()) > 0.01) {
            scale.setBaseValue(target);
            self.refreshDimensions();
        }

        // HANCURKAN BLOK: tiap 10 tick, langsung hancur
        if (self.tickCount % 10 != 0 || self.getScale() < 1.5F) return;
        if (!self.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

        // hanya 4 mob ini yang boleh menghancurkan blok
        EntityType<?> type = self.getType();
        if (type != EntityType.WARDEN && type != EntityType.WITHER
                && type != EntityType.IRON_GOLEM && type != EntityType.ELDER_GUARDIAN) return;

        AABB box = self.getBoundingBox().inflate(0.5);
        int broken = 0;
        // mulai sedikit di atas kaki supaya tanah pijakan tidak digali
        for (BlockPos pos : BlockPos.betweenClosed(
                Mth.floor(box.minX), Mth.floor(self.getY() + 1.0), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            if (!mobraksasa$canBreak(self, pos)) continue;
            self.level().destroyBlock(pos, false, self);
            if (++broken >= 40) break;
        }
    }

    // lewati udara, bedrock, obsidian, chest dan blok berisi data lain
    @Unique
    private boolean mobraksasa$canBreak(LivingEntity self, BlockPos pos) {
        BlockState state = self.level().getBlockState(pos);
        float hardness = state.getDestroySpeed(self.level(), pos);
        return !state.isAir() && !state.hasBlockEntity() && hardness >= 0 && hardness < 50;
    }
}
