package com.syl.fachwerk.network.beam;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.event.BeamBreakHandler;
import com.syl.fachwerk.targeting.BeamTargeting;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BeamBreakRequestPayload() implements CustomPacketPayload {

    public static final Type<BeamBreakRequestPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(FachwerkMod.MOD_ID, "beam_break_request"));

    public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, BeamBreakRequestPayload> STREAM_CODEC =
            StreamCodec.unit(new BeamBreakRequestPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BeamBreakRequestPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) return;
            ServerLevel level = sp.serverLevel();

            double reach = sp.blockInteractionRange();
            Vec3 rayOrigin = sp.getEyePosition(1.0F);
            Vec3 rayEnd = rayOrigin.add(sp.getViewVector(1.0F).scale(reach));

            BeamTargeting.findServer(level, rayOrigin, rayEnd)
                    .ifPresent(result -> BeamBreakHandler.breakOneLinkAt(sp, level, result.pos()));
        });
    }
}
