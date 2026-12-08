package com.syl.beams.platform;

import com.syl.beams.BeamsMod;
import com.syl.beams.recipe.BeamCarvingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class BeamRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, BeamsMod.MOD_ID);
    public static final Supplier<RecipeSerializer<BeamCarvingRecipe>> CARVING =
            SERIALIZERS.register("carving", BeamCarvingRecipe.Serializer::new);

    private BeamRecipes() {}

    public static Player craftingPlayer() {
        return CommonHooks.getCraftingPlayer();
    }
}
