package com.syl.fachwerk.mixin;

import com.syl.fachwerk.platform.PortCraftingContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
abstract class ResultSlotMixin {
    @Inject(method = "onTake", at = @At("HEAD"))
    private void beams$beforeCraft(Player player, ItemStack stack, CallbackInfo callback) {
        PortCraftingContext.start(player);
    }

    @Inject(method = "onTake", at = @At("RETURN"))
    private void beams$afterCraft(Player player, ItemStack stack, CallbackInfo callback) {
        PortCraftingContext.finish();
    }
}
