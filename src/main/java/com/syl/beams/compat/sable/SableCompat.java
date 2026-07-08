package com.syl.beams.compat.sable;

import com.syl.beams.blocks.beam.BeamAnchorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.fml.ModList;

public final class SableCompat {

    private SableCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded("sable");
    }

    public static BeamAnchorBlock createAnchorBlock(BlockBehaviour.Properties properties) {
        return SableBlockFactory.createAnchorBlock(properties);
    }
}