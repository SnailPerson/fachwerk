package com.syl.fachwerk.network;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.attachment.BeamPlacementData;
import com.syl.fachwerk.forge.FachwerkForgeClient;
import com.syl.fachwerk.items.BeamItem;
import com.syl.fachwerk.platform.BeamRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class PortNetwork {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.tryParse(FachwerkMod.MOD_ID + ":main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private record Sync(Optional<BeamPlacementData> placement) {}
    private record Break() {}
    private record Cancel() {}

    private PortNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(Sync.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> PlacementWire.write(buf, msg.placement))
                .decoder(buf -> new Sync(PlacementWire.read(buf)))
                .consumerMainThread((msg, context) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> FachwerkForgeClient.applyPlacement(msg.placement)))
                .add();
        CHANNEL.messageBuilder(Break.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder((msg, buf) -> {}).decoder(buf -> new Break())
                .consumerMainThread((msg, context) -> {
                    var player = context.get().getSender();
                    if (player != null) BeamRuntime.breakTarget(player);
                }).add();
        CHANNEL.messageBuilder(Cancel.class, 2, NetworkDirection.PLAY_TO_SERVER)
                .encoder((msg, buf) -> {}).decoder(buf -> new Cancel())
                .consumerMainThread((msg, context) -> {
                    var player = context.get().getSender();
                    if (player != null) BeamItem.cancelPending(player);
                }).add();
    }

    public static void requestBreak() {
        CHANNEL.sendToServer(new Break());
    }

    public static void requestCancel() {
        CHANNEL.sendToServer(new Cancel());
    }

    public static void sync(ServerPlayer player, Optional<BeamPlacementData> placement) {
        if (player.connection != null && !player.hasDisconnected()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Sync(placement));
        }
    }
}
