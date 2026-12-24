package com.example.mobraksasa.mixin;

import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// geser posisi hitbox bagian naga sesuai ukurannya
@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
    @ModifyVariable(method = "tickPart", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private double mobraksasa$x(double v) { return v * ((EnderDragon) (Object) this).getScale(); }

    @ModifyVariable(method = "tickPart", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private double mobraksasa$y(double v) { return v * ((EnderDragon) (Object) this).getScale(); }

    @ModifyVariable(method = "tickPart", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private double mobraksasa$z(double v) { return v * ((EnderDragon) (Object) this).getScale(); }

    // vanilla memaksa skala naga selalu 1, jadi kembalikan ke nilai aslinya
    @Inject(method = "sanitizeScale", at = @At("HEAD"), cancellable = true)
    private void mobraksasa$allowScale(float scale, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(scale);
    }

    @Unique private float mobraksasa$last = 1F;

    // perbarui ukuran hitbox bagian naga saat skalanya berubah
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void mobraksasa$parts(CallbackInfo ci) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (dragon.getScale() != mobraksasa$last) {
            mobraksasa$last = dragon.getScale();
            for (EnderDragonPart part : dragon.getSubEntities()) part.refreshDimensions();
        }
    }
}
