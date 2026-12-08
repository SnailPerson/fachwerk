package com.syl.fachwerk.network.beam;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.items.BeamItem;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BeamCancelPayload() implements CustomPacketPayload {

    public static final Type<BeamCancelPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(FachwerkMod.MOD_ID, "beam_cancel"));

    public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, BeamCancelPayload> STREAM_CODEC =
            StreamCodec.unit(new BeamCancelPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BeamCancelPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) {
                BeamItem.cancelPending(sp);
            }
        });
    }
}