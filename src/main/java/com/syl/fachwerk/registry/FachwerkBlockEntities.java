package com.syl.fachwerk.registry;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.blockentities.BeamBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FachwerkBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, FachwerkMod.CONTENT_NAMESPACE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeamBlockEntity>> BEAM_ANCHOR =
            BLOCK_ENTITIES.register("beam_anchor", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new BeamBlockEntity(FachwerkBlockEntities.BEAM_ANCHOR.get(), pos, state),
                    FachwerkBlocks.BEAM_ANCHOR.get()
            ).build(null));

    private FachwerkBlockEntities() {}
}