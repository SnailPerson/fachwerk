package com.syl.fachwerk.platform;

import com.syl.fachwerk.recipe.BeamCarvingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Supplier;

public final class BeamRecipes {
    public static final Supplier<RecipeSerializer<BeamCarvingRecipe>> CARVING =
            PortRegistries.register(BuiltInRegistries.RECIPE_SERIALIZER, "carving", BeamCarvingRecipe.Serializer::new);

    private BeamRecipes() {}

    public static void register() {}

    public static Player craftingPlayer() {
        return PortCraftingContext.player();
    }
}
