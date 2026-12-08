package com.syl.fachwerk.mixin;

import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
abstract class AnchorParticlesMixin {
    @Inject(method = "destroy", at = @At("HEAD"), cancellable = true)
    private void beams$skipAnchorBurst(BlockPos pos, BlockState state, CallbackInfo callback) {
        if (state.getBlock() instanceof BeamAnchorBlock) callback.cancel();
    }
}
