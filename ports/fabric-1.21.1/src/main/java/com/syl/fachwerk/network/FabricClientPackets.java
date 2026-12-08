package com.syl.fachwerk.network;

import com.syl.fachwerk.platform.BeamRuntime;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

@Environment(EnvType.CLIENT)
final class FabricClientPackets {
    private FabricClientPackets() {}

    static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(PortNetwork.Sync.TYPE,
                (packet, context) -> BeamRuntime.applyPending(context.player(), packet.placement()));
    }

    static void requestBreak() {
        if (ClientPlayNetworking.canSend(PortNetwork.Break.TYPE)) ClientPlayNetworking.send(new PortNetwork.Break());
    }

    static void requestCancel() {
        if (ClientPlayNetworking.canSend(PortNetwork.Cancel.TYPE)) ClientPlayNetworking.send(new PortNetwork.Cancel());
    }
}
