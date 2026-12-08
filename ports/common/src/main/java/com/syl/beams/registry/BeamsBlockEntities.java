package com.syl.beams.registry;

import com.syl.beams.blockentities.BeamBlockEntity;
import com.syl.beams.platform.PortRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public final class BeamsBlockEntities {
    public static final Supplier<BlockEntityType<BeamBlockEntity>> BEAM_ANCHOR =
            PortRegistries.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "beam_anchor",
                    () -> BlockEntityType.Builder.of(BeamsBlockEntities::createAnchor, BeamsBlocks.BEAM_ANCHOR.get()).build(null));

    private BeamsBlockEntities() {}

    public static void register() {}

    private static BeamBlockEntity createAnchor(BlockPos pos, BlockState state) {
        return new BeamBlockEntity(BEAM_ANCHOR.get(), pos, state);
    }
}
