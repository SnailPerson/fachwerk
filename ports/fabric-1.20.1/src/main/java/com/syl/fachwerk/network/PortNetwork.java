package com.syl.fachwerk.network;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.attachment.BeamPlacementData;
import com.syl.fachwerk.items.BeamItem;
import com.syl.fachwerk.platform.BeamRuntime;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public final class PortNetwork {
    static final ResourceLocation SYNC = ResourceLocation.tryParse(FachwerkMod.MOD_ID + ":beam_sync");
    static final ResourceLocation BREAK = ResourceLocation.tryParse(FachwerkMod.MOD_ID + ":beam_break_request");
    static final ResourceLocation CANCEL = ResourceLocation.tryParse(FachwerkMod.MOD_ID + ":beam_cancel");

    private PortNetwork() {}

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(BREAK, (server, player, handler, buf, response) ->
                server.execute(() -> BeamRuntime.breakTarget(player)));
        ServerPlayNetworking.registerGlobalReceiver(CANCEL, (server, player, handler, buf, response) ->
                server.execute(() -> BeamItem.cancelPending(player)));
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
        if (!ServerPlayNetworking.canSend(player, SYNC)) return;
        var buf = PacketByteBufs.create();
        PlacementWire.write(buf, placement);
        ServerPlayNetworking.send(player, SYNC, buf);
    }
}
