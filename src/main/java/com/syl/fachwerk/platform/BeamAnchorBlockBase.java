package com.syl.fachwerk.platform;

import com.mojang.serialization.MapCodec;
import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import net.minecraft.world.level.block.BaseEntityBlock;

public abstract class BeamAnchorBlockBase extends BaseEntityBlock {
    private static final MapCodec<BeamAnchorBlock> CODEC = simpleCodec(BeamAnchorBlock::new);

    protected BeamAnchorBlockBase(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
