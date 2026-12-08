package com.syl.fachwerk.compat.sable;

import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class SableBlockFactory {

    private SableBlockFactory() {}

    static BeamAnchorBlock createAnchorBlock(BlockBehaviour.Properties properties) {
        return new SableCompatBeamAnchorBlock(properties);
    }
}