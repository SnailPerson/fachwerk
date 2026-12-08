package com.syl.beams.compat.create;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.syl.beams.blockentities.BeamBlockEntity;
import com.syl.beams.registry.BeamsBlockEntities;
import com.syl.beams.registry.BeamsBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public final class CreateCompatLoader {

    public static void init() {
        MovementBehaviour.REGISTRY.register(BeamsBlocks.BEAM_ANCHOR.get(), new BeamContraptionMovementBehavior());

        MovedBlockTransformerRegistries.BLOCK_ENTITY_TRANSFORMERS.register(
                BeamsBlockEntities.BEAM_ANCHOR.get(),
                (be, transform) -> {
                    if (be instanceof BeamBlockEntity beamBlockEntity) {
                        beamBlockEntity.reconcilePositionAfterExternalMove();
                    }
                });
    }

    public static Recipe<?> deployingRecipe(ResourceLocation id, Ingredient plank, ItemStack beams) {
        return new ItemApplicationRecipe.Builder<>(
                params -> new ItemApplicationRecipe(AllRecipeTypes.DEPLOYING, params), id)
                .require(plank)
                .require(ItemTags.AXES)
                .output(beams)
                .build();
    }

    private CreateCompatLoader() {}
}
