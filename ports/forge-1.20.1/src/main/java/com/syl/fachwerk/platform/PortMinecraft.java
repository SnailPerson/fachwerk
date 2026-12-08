package com.syl.fachwerk.platform;

import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class PortMinecraft {
    private PortMinecraft() {}

    public static BeamAnchorBlock createAnchor(BlockBehaviour.Properties properties) {
        return new BeamAnchorBlock(properties);
    }

    public static double reach(Player player) {
        return player.getBlockReach();
    }

    public static BlockBehaviour.Properties disableTerrainParticles(BlockBehaviour.Properties properties) {
        return properties.noParticlesOnBreak();
    }
}
