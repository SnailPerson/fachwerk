package com.syl.beams.items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record BeamMaterial(String woodType, boolean log) {
    public static final MapCodec<BeamMaterial> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("woodType").forGetter(BeamMaterial::woodType),
            Codec.BOOL.optionalFieldOf("log", false).forGetter(BeamMaterial::log)
    ).apply(instance, BeamMaterial::new));

    public static final StreamCodec<ByteBuf, BeamMaterial> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, BeamMaterial::woodType,
            ByteBufCodecs.BOOL, BeamMaterial::log,
            BeamMaterial::new
    );

    public float width() {
        return log ? 8f / 16f : 4f / 16f;
    }
}
