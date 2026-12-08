package com.syl.fachwerk.compat.sable;

import com.syl.fachwerk.blockentities.BeamBlockEntity;
import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SableCompatBeamAnchorBlock extends BeamAnchorBlock implements BlockSubLevelAssemblyListener {

    public SableCompatBeamAnchorBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void afterMove(ServerLevel originLevel, ServerLevel resultingLevel, BlockState newState,
                          BlockPos oldPos, BlockPos newPos) {
        BlockEntity be = resultingLevel.getBlockEntity(newPos);
        if (!(be instanceof BeamBlockEntity beam)) return;

        Vec3 vecDelta = Vec3.atLowerCornerOf(newPos).subtract(Vec3.atLowerCornerOf(oldPos));
        BlockPos posDelta = newPos.subtract(oldPos);

        beam.translateLinks(vecDelta, posDelta);
    }
}