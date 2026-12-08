package com.syl.beams.network.beam;

import com.syl.beams.BeamsMod;
import com.syl.beams.attachment.BeamPlacementData;
import com.syl.beams.attachment.BeamsAttachments;
import com.syl.beams.items.BeamMaterial;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

public record BeamSyncPayload(Optional<BeamPlacementData> data) implements CustomPacketPayload {

    public static final Type<BeamSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BeamsMod.MOD_ID, "beam_sync"));

    private static final StreamCodec<FriendlyByteBuf, BeamPlacementData> PLACEMENT_CODEC = StreamCodec.of(
            (buf, data) -> {
                buf.writeBlockPos(data.pos());
                buf.writeEnum(data.face());
                buf.writeVarInt((data.u() << 8) | (data.v() << 4) | data.d());
                buf.writeInt(data.linkId());
                buf.writeBlockPos(data.resolvedAnchorPos());
                buf.writeUtf(data.material().woodType());
                buf.writeBoolean(data.material().log());
            },
            buf -> {
                BlockPos pos = buf.readBlockPos();
                Direction face = buf.readEnum(Direction.class);
                int packed = buf.readVarInt();
                return new BeamPlacementData(pos, face, (packed >> 8) & 0xFF, (packed >> 4) & 0xF, packed & 0xF,
                        buf.readInt(), buf.readBlockPos(), new BeamMaterial(buf.readUtf(), buf.readBoolean()));
            }
    );

    public static final StreamCodec<FriendlyByteBuf, BeamSyncPayload> STREAM_CODEC =
            ByteBufCodecs.optional(PLACEMENT_CODEC)
                    .map(BeamSyncPayload::new, BeamSyncPayload::data);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(BeamSyncPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = Minecraft.getInstance().player;
            if (player != null) {
                player.setData(BeamsAttachments.BEAM_PLACEMENT, payload.data());
            }
        });
    }
}
