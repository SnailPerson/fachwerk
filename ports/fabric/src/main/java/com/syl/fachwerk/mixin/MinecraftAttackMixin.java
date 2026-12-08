package com.syl.fachwerk.mixin;

import com.syl.fachwerk.client.PortClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class MinecraftAttackMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void beams$attack(CallbackInfoReturnable<Boolean> callback) {
        if (PortClient.attack()) callback.setReturnValue(true);
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void beams$continueAttack(boolean attacking, CallbackInfo callback) {
        if (attacking && PortClient.isTargetingBeam()) callback.cancel();
    }
}
