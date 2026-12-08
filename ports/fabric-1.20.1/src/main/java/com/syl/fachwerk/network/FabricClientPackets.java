package com.syl.fachwerk.network;

import com.syl.fachwerk.platform.BeamRuntime;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

@Environment(EnvType.CLIENT)
final class FabricClientPackets {
    private FabricClientPackets() {}

    static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(PortNetwork.SYNC, (client, handler, buf, response) -> {
            var placement = PlacementWire.read(buf);
            client.execute(() -> {
                if (client.player != null) BeamRuntime.applyPending(client.player, placement);
            });
        });
    }

    static void requestBreak() {
        if (ClientPlayNetworking.canSend(PortNetwork.BREAK)) ClientPlayNetworking.send(PortNetwork.BREAK, PacketByteBufs.empty());
    }

    static void requestCancel() {
        if (ClientPlayNetworking.canSend(PortNetwork.CANCEL)) ClientPlayNetworking.send(PortNetwork.CANCEL, PacketByteBufs.empty());
    }
}
