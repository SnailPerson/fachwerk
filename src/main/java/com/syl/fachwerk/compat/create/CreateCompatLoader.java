package com.syl.fachwerk.compat.create;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import com.syl.fachwerk.blockentities.BeamBlockEntity;
import com.syl.fachwerk.registry.FachwerkBlockEntities;
import com.syl.fachwerk.registry.FachwerkBlocks;

public final class CreateCompatLoader {

    public static void init() {
        MovementBehaviour.REGISTRY.register(FachwerkBlocks.BEAM_ANCHOR.get(), new BeamContraptionMovementBehavior());

        MovedBlockTransformerRegistries.BLOCK_ENTITY_TRANSFORMERS.register(
                FachwerkBlockEntities.BEAM_ANCHOR.get(),
                (be, transform) -> {
                    if (be instanceof BeamBlockEntity beamBlockEntity) {
                        beamBlockEntity.reconcilePositionAfterExternalMove();
                    }
                });
    }

    private CreateCompatLoader() {}
}
