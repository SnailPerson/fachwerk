package com.syl.fachwerk.platform;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.recipe.BeamCarvingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class BeamRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, FachwerkMod.CONTENT_NAMESPACE);
    public static final Supplier<RecipeSerializer<BeamCarvingRecipe>> CARVING =
            SERIALIZERS.register("carving", BeamCarvingRecipe.Serializer::new);

    private BeamRecipes() {}

    public static Player craftingPlayer() {
        return CommonHooks.getCraftingPlayer();
    }
}
