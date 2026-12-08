package com.syl.fachwerk.client.renderer.beam;

import com.syl.fachwerk.items.BeamMaterial;
import com.syl.fachwerk.registry.FachwerkWoodTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class BeamTextures {

    private BeamTextures() {}

    public record Sprites(TextureAtlasSprite side, TextureAtlasSprite end) {}

    public static Sprites sprites(BeamMaterial material) {
        var textures = FachwerkWoodTypeRegistry.getTextures(material);
        var atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
        var side = atlas.getSprite(textures.side());
        var end = textures.side().equals(textures.end()) ? side : atlas.getSprite(textures.end());
        if (end.contents().name().equals(MissingTextureAtlasSprite.getLocation())) end = side;
        return new Sprites(side, end);
    }
}
