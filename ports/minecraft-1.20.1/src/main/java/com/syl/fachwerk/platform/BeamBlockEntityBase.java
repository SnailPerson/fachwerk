package com.syl.fachwerk.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public abstract class BeamBlockEntityBase extends BlockEntity {
    protected BeamBlockEntityBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract void saveBeams(CompoundTag tag);
    protected abstract void loadBeams(CompoundTag tag);
    public abstract AABB getCachedRenderBounds();

    @Override
    protected final void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveBeams(tag);
    }

    @Override
    public final void load(CompoundTag tag) {
        super.load(tag);
        loadBeams(tag);
    }

    @Override
    public final CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public final ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public AABB getRenderBoundingBox() {
        return getCachedRenderBounds();
    }
}
