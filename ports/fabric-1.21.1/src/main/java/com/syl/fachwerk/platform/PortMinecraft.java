package com.syl.fachwerk.platform;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class PortMinecraft {
    private PortMinecraft() {}

    public static double reach(Player player) {
        return player.blockInteractionRange();
    }

    public static BlockBehaviour.Properties disableTerrainParticles(BlockBehaviour.Properties properties) {
        return properties.noTerrainParticles();
    }
}
