package com.syl.fachwerk.platform;

import net.minecraft.world.entity.player.Player;

public final class PortCraftingContext {
    private static final ThreadLocal<Player> CRAFTER = new ThreadLocal<>();

    private PortCraftingContext() {}

    public static Player player() {
        return CRAFTER.get();
    }

    public static void start(Player player) {
        CRAFTER.set(player);
    }

    public static void finish() {
        CRAFTER.remove();
    }
}
