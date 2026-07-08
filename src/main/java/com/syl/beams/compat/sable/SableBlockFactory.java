package com.syl.beams.compat.sable;

import com.syl.beams.blocks.beam.BeamAnchorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class SableBlockFactory {

    private SableBlockFactory() {}

    static BeamAnchorBlock createAnchorBlock(BlockBehaviour.Properties properties) {
        return new SableCompatBeamAnchorBlock(properties);
    }
}