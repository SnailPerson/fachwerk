package com.syl.fachwerk.compat.sable;

import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import com.syl.fachwerk.platform.PortMinecraft;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class SableCompat {
    private SableCompat() {}

    public static boolean isLoaded() {
        return false;
    }

    public static BeamAnchorBlock createAnchorBlock(BlockBehaviour.Properties properties) {
        return PortMinecraft.createAnchor(properties);
    }
}
