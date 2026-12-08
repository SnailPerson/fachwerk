package com.syl.fachwerk.recipe;

import com.google.gson.JsonObject;
import com.syl.fachwerk.platform.BeamRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

public final class BeamCarvingRecipe extends ShapedRecipe {
    public static final String RESULT_ITEM_KEY = "item";
    private final Ingredient plank;
    private final ItemStack beams;

    public BeamCarvingRecipe(ResourceLocation id, Ingredient plank, ItemStack beams) {
        super(id, "", CraftingBookCategory.MISC, 1, 2,
                NonNullList.of(Ingredient.EMPTY, Ingredient.of(ItemTags.AXES), plank), beams);
        this.plank = plank;
        this.beams = beams;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BeamRecipes.CARVING.get();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        // old crafting grids keep the empty slots so find the axe in the whole grid
        for (int slot = 0; slot < input.getContainerSize(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (!stack.is(ItemTags.AXES)) continue;

            ItemStack axe = stack.copyWithCount(1);
            if (BeamRecipes.craftingPlayer() instanceof ServerPlayer player) {
                if (!player.getAbilities().instabuild && axe.hurt(1, player.getRandom(), player)) {
                    axe = ItemStack.EMPTY;
                }
            } else if (axe.isDamageableItem()) {
                axe.setDamageValue(axe.getDamageValue() + 1);
                if (axe.getDamageValue() >= axe.getMaxDamage()) axe = ItemStack.EMPTY;
            }
            remaining.set(slot, axe);
            break;
        }
        return remaining;
    }

    public static final class Serializer implements RecipeSerializer<BeamCarvingRecipe> {
        @Override
        public BeamCarvingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new BeamCarvingRecipe(id, Ingredient.fromJson(json.get("plank")),
                    ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")));
        }

        @Override
        public BeamCarvingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new BeamCarvingRecipe(id, Ingredient.fromNetwork(buf), buf.readItem());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, BeamCarvingRecipe recipe) {
            recipe.plank.toNetwork(buf);
            buf.writeItem(recipe.beams);
        }
    }
}
