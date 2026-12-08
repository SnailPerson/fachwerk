package com.syl.fachwerk.items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;

public record BeamMaterial(String woodType, boolean log, boolean stripped) {
    public static final MapCodec<BeamMaterial> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("woodType").forGetter(BeamMaterial::woodType),
            Codec.BOOL.optionalFieldOf("log", false).forGetter(BeamMaterial::log),
            Codec.BOOL.optionalFieldOf("stripped", false).forGetter(BeamMaterial::stripped)
    ).apply(instance, BeamMaterial::new));

    public BeamMaterial(String woodType, boolean log) {
        this(woodType, log, false);
    }

    public BeamMaterial {
        stripped = log && stripped;
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(woodType);
        buffer.writeByte((log ? 1 : 0) | (stripped ? 2 : 0));
    }

    public static BeamMaterial read(FriendlyByteBuf buffer) {
        String wood = buffer.readUtf();
        int flags = buffer.readUnsignedByte();
        return new BeamMaterial(wood, (flags & 1) != 0, (flags & 2) != 0);
    }

    public float width() {
        return log ? 8f / 16f : 4f / 16f;
    }
}
