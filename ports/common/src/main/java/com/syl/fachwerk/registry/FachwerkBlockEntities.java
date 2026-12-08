package com.syl.fachwerk.registry;

import com.syl.fachwerk.blockentities.BeamBlockEntity;
import com.syl.fachwerk.platform.PortRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public final class FachwerkBlockEntities {
    public static final Supplier<BlockEntityType<BeamBlockEntity>> BEAM_ANCHOR =
            PortRegistries.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "beam_anchor",
                    () -> BlockEntityType.Builder.of(FachwerkBlockEntities::createAnchor, FachwerkBlocks.BEAM_ANCHOR.get()).build(null));

    private FachwerkBlockEntities() {}

    public static void register() {}

    private static BeamBlockEntity createAnchor(BlockPos pos, BlockState state) {
        return new BeamBlockEntity(BEAM_ANCHOR.get(), pos, state);
    }
}
