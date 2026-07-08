package com.syl.beams.network.beam;

import com.syl.beams.BeamsMod;
import com.syl.beams.attachment.BeamPlacementData;
import com.syl.beams.attachment.BeamsAttachments;
import net.minecraft.client.Minecraft;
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

    public static final StreamCodec<FriendlyByteBuf, BeamSyncPayload> STREAM_CODEC =
            ByteBufCodecs.optional(BeamPlacementData.STREAM_CODEC)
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
