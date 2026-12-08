package com.syl.beams.network;

import com.syl.beams.attachment.BeamPlacementData;
import com.syl.beams.items.BeamMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Optional;

public final class PlacementWire {
    private PlacementWire() {}

    public static void write(FriendlyByteBuf buf, Optional<BeamPlacementData> placement) {
        buf.writeBoolean(placement.isPresent());
        placement.ifPresent(data -> {
            buf.writeBlockPos(data.pos());
            buf.writeEnum(data.face());
            buf.writeByte(data.u());
            buf.writeByte(data.v());
            buf.writeByte(data.d());
            buf.writeVarInt(data.linkId());
            buf.writeBlockPos(data.resolvedAnchorPos());
            buf.writeUtf(data.material().woodType());
            buf.writeBoolean(data.material().log());
        });
    }

    public static Optional<BeamPlacementData> read(FriendlyByteBuf buf) {
        if (!buf.readBoolean()) return Optional.empty();
        BlockPos pos = buf.readBlockPos();
        Direction face = buf.readEnum(Direction.class);
        return Optional.of(new BeamPlacementData(pos, face, buf.readUnsignedByte(), buf.readUnsignedByte(),
                buf.readUnsignedByte(), buf.readVarInt(), buf.readBlockPos(),
                new BeamMaterial(buf.readUtf(), buf.readBoolean())));
    }
}
