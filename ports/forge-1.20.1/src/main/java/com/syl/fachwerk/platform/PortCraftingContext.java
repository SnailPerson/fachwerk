package com.syl.fachwerk.platform;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeHooks;

public final class PortCraftingContext {
    private PortCraftingContext() {}

    public static Player player() {
        return ForgeHooks.getCraftingPlayer();
    }
}
