package com.syl.beams.client.renderer.beam;

import com.syl.beams.registry.BeamsWoodTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

public final class BeamTextures {

    private BeamTextures() {}

    public static TextureAtlasSprite plankSprite(String woodType) {
        ResourceLocation loc = BeamsWoodTypeRegistry.getTexture(woodType);
        if (loc == null) {
            loc = ResourceLocation.withDefaultNamespace("block/" + woodType + "_planks");
        }
        return Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(loc);
    }
}