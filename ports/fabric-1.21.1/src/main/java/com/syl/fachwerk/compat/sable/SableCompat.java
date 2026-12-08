package com.syl.fachwerk.compat.sable;

import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class SableCompat {
    private SableCompat() {}

    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded("sable");
    }

    public static BeamAnchorBlock createAnchorBlock(BlockBehaviour.Properties properties) {
        return isLoaded() ? SableBlockFactory.createAnchorBlock(properties) : new BeamAnchorBlock(properties);
    }
}
