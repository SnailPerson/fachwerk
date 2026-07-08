package com.syl.beams.registry;

import com.syl.beams.BeamsMod;
import com.syl.beams.blockentities.BeamBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BeamsBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, BeamsMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeamBlockEntity>> BEAM_ANCHOR =
            BLOCK_ENTITIES.register("beam_anchor", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new BeamBlockEntity(BeamsBlockEntities.BEAM_ANCHOR.get(), pos, state),
                    BeamsBlocks.BEAM_ANCHOR.get()
            ).build(null));

    private BeamsBlockEntities() {}
}