package com.syl.fachwerk.network;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.attachment.BeamPlacementData;
import com.syl.fachwerk.items.BeamItem;
import com.syl.fachwerk.platform.BeamRuntime;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public final class PortNetwork {
    private PortNetwork() {}

    record Sync(Optional<BeamPlacementData> placement) implements CustomPacketPayload {
        static final Type<Sync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(FachwerkMod.MOD_ID, "beam_sync"));
        static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC = StreamCodec.of(
                (buf, message) -> PlacementWire.write(buf, message.placement), buf -> new Sync(PlacementWire.read(buf)));

        @Override public Type<Sync> type() { return TYPE; }
    }

    record Break() implements CustomPacketPayload {
        static final Type<Break> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(FachwerkMod.MOD_ID, "beam_break_request"));

        @Override public Type<Break> type() { return TYPE; }
    }

    record Cancel() implements CustomPacketPayload {
        static final Type<Cancel> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(FachwerkMod.MOD_ID, "beam_cancel"));

        @Override public Type<Cancel> type() { return TYPE; }
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(Sync.TYPE, Sync.CODEC);
        PayloadTypeRegistry.playC2S().register(Break.TYPE, StreamCodec.unit(new Break()));
        PayloadTypeRegistry.playC2S().register(Cancel.TYPE, StreamCodec.unit(new Cancel()));
        ServerPlayNetworking.registerGlobalReceiver(Break.TYPE, (packet, context) -> BeamRuntime.breakTarget(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(Cancel.TYPE, (packet, context) -> BeamItem.cancelPending(context.player()));
    }

    public static void registerClient() {
        FabricClientPackets.registerClient();
    }

    public static void requestBreak() {
        FabricClientPackets.requestBreak();
    }

    public static void requestCancel() {
        FabricClientPackets.requestCancel();
    }

    public static void sync(ServerPlayer player, Optional<BeamPlacementData> placement) {
        if (ServerPlayNetworking.canSend(player, Sync.TYPE)) ServerPlayNetworking.send(player, new Sync(placement));
    }
}
