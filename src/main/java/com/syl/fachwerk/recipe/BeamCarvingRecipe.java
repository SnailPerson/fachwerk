package com.syl.fachwerk.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import com.syl.fachwerk.platform.BeamRecipes;

import java.util.Map;

public final class BeamCarvingRecipe extends ShapedRecipe {
    public static final String RESULT_ITEM_KEY = "id";
    private final Ingredient plank;
    private final ItemStack beams;

    public BeamCarvingRecipe(Ingredient plank, ItemStack beams) {
        super("", CraftingBookCategory.MISC,
                ShapedRecipePattern.of(Map.of('A', Ingredient.of(ItemTags.AXES), 'P', plank), "A", "P"),
                beams);
        this.plank = plank;
        this.beams = beams;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BeamRecipes.CARVING.get();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        // grid gets cropped on a match so slot 0 is the axe
        ItemStack axe = input.getItem(0).copyWithCount(1);
        if (BeamRecipes.craftingPlayer() instanceof ServerPlayer player) {
            axe.hurtAndBreak(1, player.serverLevel(), player, item -> {});
        } else if (axe.isDamageableItem()) {
            axe.setDamageValue(axe.getDamageValue() + 1);
            if (axe.getDamageValue() >= axe.getMaxDamage()) {
                axe = ItemStack.EMPTY;
            }
        }
        remaining.set(0, axe);
        return remaining;
    }

    public static final class Serializer implements RecipeSerializer<BeamCarvingRecipe> {
        private static final MapCodec<BeamCarvingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Ingredient.CODEC_NONEMPTY.fieldOf("plank").forGetter(recipe -> recipe.plank),
                        ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.beams)
                ).apply(instance, BeamCarvingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, BeamCarvingRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.plank,
                        ItemStack.STREAM_CODEC, recipe -> recipe.beams,
                        BeamCarvingRecipe::new);

        @Override
        public MapCodec<BeamCarvingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BeamCarvingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
