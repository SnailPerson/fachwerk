package com.syl.beams.items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record BeamMaterial(String woodType, boolean log) {
    public static final MapCodec<BeamMaterial> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("woodType").forGetter(BeamMaterial::woodType),
            Codec.BOOL.optionalFieldOf("log", false).forGetter(BeamMaterial::log)
    ).apply(instance, BeamMaterial::new));

    public float width() {
        return log ? 8f / 16f : 4f / 16f;
    }
}
